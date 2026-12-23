package com.example.appointmentbookingapp.presentation.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentbookingapp.domain.model.ChatListItem
import com.example.appointmentbookingapp.domain.repository.ChatRepository
import com.example.appointmentbookingapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _chatList = MutableStateFlow<Resource<List<ChatListItem>>>(Resource.Loading)
    val chatList: StateFlow<Resource<List<ChatListItem>>> = _chatList.asStateFlow()

    private var currentList: MutableList<ChatListItem> = mutableListOf()

    fun getChatList(role: String) = viewModelScope.launch {
        // If we already have data, don't show the full Loading screen to avoid flicker,
        // just update in the background.
        if (_chatList.value !is Resource.Success) {
            _chatList.value = Resource.Loading
        }

        when (val result = chatRepository.getChatList(role)) {
            is Resource.Success -> {
                // Sort by unread count or timestamp if needed
                val sortedList = result.data.sortedByDescending { it.timestamp }
                currentList = sortedList.toMutableList()
                _chatList.value = Resource.Success(currentList)
            }
            is Resource.Error -> {
                _chatList.value = Resource.Error(result.message)
            }
            else -> {}
        }
    }

    fun deleteConversation(otherUserId: String, role: String) = viewModelScope.launch {
        chatRepository.deleteConversation(otherUserId, role)

        currentList = currentList.filterNot {
            it.doctor?.id == otherUserId
        }.toMutableList()

        _chatList.value = Resource.Success(currentList)


    }
    fun markAllChatsAsRead(role: String) = viewModelScope.launch {
        if (_chatList.value is Resource.Success) {
            val chats = (_chatList.value as Resource.Success).data
            chats.forEach { chat ->
                // generateChatId logic is already in your repo
                chatRepository.markMessagesAsRead(chat.id, chatRepository.getCurrentUserId())
            }
        }
    }

}