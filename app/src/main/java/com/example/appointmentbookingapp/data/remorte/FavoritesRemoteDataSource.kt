package com.example.appointmentbookingapp.data.remorte

import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FavoritesRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    private fun getCurrentUserId(): String {
        return firebaseAuth.currentUser?.uid.toString()
    }

    suspend fun addToFavorites(doctorItem: DoctorItem) {
        val userId = firebaseAuth.currentUser?.uid ?: return

        // Ensure we save the ENTIRE object, which now includes the Base64 image string
        firestore.collection("users")
            .document(userId)
            .collection("favorites")
            .document(doctorItem.id)
            .set(doctorItem)
            .await()
    }


    suspend fun removeFromFavorites(doctorItem: DoctorItem) {
        firestore.collection("users")
            .document(getCurrentUserId())
            .collection("favorites")
            .document(doctorItem.id)
            .delete().await()

    }

    suspend fun getFavorites(): List<DoctorItem> {
        val userId = getCurrentUserId()
        val favoritesSnapshot = firestore.collection("users")
            .document(userId)
            .collection("favorites").get().await()

        // Get the IDs of all favorited doctors
        val favoriteIds = favoritesSnapshot.documents.map { it.id }

        // Fetch FRESH data for each ID from the main 'doctors' collection
        return favoriteIds.mapNotNull { docId ->
            try {
                val freshDoc = firestore.collection("doctors").document(docId).get().await()
                freshDoc.toObject(DoctorItem::class.java)?.copy(id = freshDoc.id)
            } catch (e: Exception) {
                null
            }
        }
    }


    suspend fun isDoctorFavorite(doctorId: String): Boolean {
        val ref = firestore.collection("users")
            .document(getCurrentUserId())
            .collection("favorites")
            .document(doctorId).get().await()
        return ref.exists()
    }


}