package com.example.appointmentbookingapp.data.repository

import android.util.Log
import com.example.appointmentbookingapp.data.remorte.AppointmentRemoteDataSource
import com.example.appointmentbookingapp.data.remorte.ChatRemoteDataSource
import com.example.appointmentbookingapp.domain.model.ChatListItem
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.model.Message
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.domain.repository.ChatRepository
import com.example.appointmentbookingapp.util.DateUtils
import com.example.appointmentbookingapp.util.Resource
import com.example.appointmentbookingapp.util.UserRole
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import com.example.appointmentbookingapp.util.ChatUtils.generateChatId
class ChatRepositoryImpl(
    private val chatRemoteDataSource: ChatRemoteDataSource,
    private val appointmentRemoteDataSource: AppointmentRemoteDataSource,
    private val firestore: FirebaseFirestore // 1. Inject Firestore here
) : ChatRepository {

    override fun getCurrentUserId(): String = chatRemoteDataSource.getCurrentUserId()

    override suspend fun sendMessage(message: Message) = chatRemoteDataSource.sendMessage(message)

    override fun listenToMessages(chatId: String, onMessagesChanged: (List<Message>) -> Unit): ListenerRegistration {
        return chatRemoteDataSource.listenToMessages(chatId, onMessagesChanged)
    }

    // 2. MARK MESSAGES AS READ implementation
    override suspend fun markMessagesAsRead(chatId: String, currentUserId: String) {
        try {
            // Use the passed chatId directly (it should already be generated correctly)
            val unreadMessages = firestore.collection("messages")
                .whereEqualTo("chatId", chatId)
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("read", false)
                .get().await()
            for (doc in unreadMessages.documents) {
                doc.reference.update("read", true).await()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override suspend fun getChatList(role: String): Resource<List<ChatListItem>> {
        try {
            val currentUserId = getCurrentUserId()
            val conversations = chatRemoteDataSource.getConversations(role)

            val deferredChatItems = coroutineScope {
                conversations.map { conversation ->
                    async {

                        val otherUserId = if (role == UserRole.DOCTOR) conversation.patientId else conversation.doctorId
                        if (otherUserId == null) return@async null

                        // FIX: Use ChatUtils to generate the EXACT same ID used when sending
                        val chatId = generateChatId(currentUserId, otherUserId)

                        val unreadCount = firestore.collection("messages")
                            .whereEqualTo("chatId", chatId)
                            .whereEqualTo("receiverId", currentUserId)
                            .whereEqualTo("read", false)
                            .get().await().size()
                        Log.d("ChatRepoDebug", "Checking ChatId: $chatId")
                        Log.d("ChatRepoDebug", "Current UserId (Receiver): $currentUserId")
                        Log.d("ChatRepoDebug", "Found Unread Count: $unreadCount")
                        val otherUser = when (role) {
                            UserRole.DOCTOR -> appointmentRemoteDataSource.getPatientById(otherUserId)
                            else -> appointmentRemoteDataSource.getDoctorById(otherUserId)
                        } ?: return@async null

                        ChatListItem(
                            id = otherUserId,
                            doctor = if (role != UserRole.DOCTOR) otherUser as? DoctorItem else null,
                            patient = if (role == UserRole.DOCTOR) otherUser as? User else null,
                            lastMessage = conversation.lastMessage,
                            timestamp = DateUtils.formatTimestamp(conversation.timestamp),
                            unreadCount = unreadCount
                        )
                    }
                }
            }
            val chatList = deferredChatItems.awaitAll().filterNotNull()
            return Resource.Success(chatList)
        } catch (e: Exception) {
            return Resource.Error(e.message.toString())
        }
    }

    override suspend fun deleteConversation(otherUserId: String, role: String) = chatRemoteDataSource.deleteConversation(otherUserId, role)
    override suspend fun deleteMessage(message: Message): Resource<Unit> = chatRemoteDataSource.deleteMessage(message)
}
