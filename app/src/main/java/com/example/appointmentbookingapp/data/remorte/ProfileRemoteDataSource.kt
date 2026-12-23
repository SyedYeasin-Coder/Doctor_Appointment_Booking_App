package com.example.appointmentbookingapp.data.remorte


import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.util.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import javax.inject.Inject


class ProfileRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {
    private val logTag = "ProfileRemoteDataSource"
    fun getCurrentUserId(): String? {
        Log.d(logTag, "getCurrentUserId called : ${firebaseAuth.currentUser?.uid}" )
        return firebaseAuth.currentUser?.uid
    }

    fun getCurrentUserName(): String? {
        Log.d(logTag, "getCurrentUserName called")
        return firebaseAuth.currentUser?.displayName
    }

    fun getCurrentEmail(): String? {
        Log.d(logTag, "getCurrentEmail called")
        return firebaseAuth.currentUser?.email
    }

    suspend fun getCurrentUserRole(): String? {
        Log.d(logTag, "getCurrentUserRole called")
        val userId = getCurrentUserId() ?: return null
        Log.d(logTag, "Current user ID: $userId")

        try {
            // check users collection
            val userSnapshot = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (userSnapshot.exists()) {
                val role = userSnapshot.getString("role")
                Log.d(logTag, "Role from 'users': $role")
                return role
            }

            // check doctors collection
            val doctorSnapshot = firestore.collection("doctors")
                .document(userId)
                .get()
                .await()

            if (doctorSnapshot.exists()) {
                val role = doctorSnapshot.getString("role")
                Log.d(logTag, "Role from 'doctors': $role")
                return role
            }
        } catch (e: Exception) {
            Log.e(logTag, "getCurrentUserRole error: ${e.message}")
        }
        return null
    }
    fun uploadProfileImage(uri: android.net.Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            // Scale down to 200x200 to stay under Firestore's 1MB limit
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true)

            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val byteArray = outputStream.toByteArray()

            // FIX: Add the Data URI prefix so Coil knows it's a Base64 image
            val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64String"
        } catch (e: Exception) {
            Log.e(logTag, "Base64 conversion failed: ${e.message}")
            null
        }
    }

    suspend fun updateProfile(newName: String, newImageUrl: String?): Boolean {
        val user = firebaseAuth.currentUser ?: return false
        val role = getCurrentUserRole() ?: return false
        val collection = if (role == UserRole.PATIENT) "users" else "doctors"
        val imageField = if (role == UserRole.PATIENT) "profileUrl" else "imageUrl"
// Ensure imageField matches your Firestore key exactly!

        return try {
            val updates = mutableMapOf<String, Any>("name" to newName)
            if (newImageUrl != null) updates[imageField] = newImageUrl

            firestore.collection(collection).document(user.uid).update(updates).await()

            val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build()
            user.updateProfile(profileUpdates).await()
            user.reload().await()
            true
        } catch (e: Exception) { false }
    }

    suspend fun getCurrentUserData(role: String): User? {
        val userId = getCurrentUserId() ?: return null
        return try {
            val collection = if (role == UserRole.PATIENT) "users" else "doctors"
            val snapshot = firestore.collection(collection).document(userId).get().await()

            if (role == UserRole.PATIENT) {
                snapshot.toObject(User::class.java)
            } else {
                val doctor = snapshot.toObject(DoctorItem::class.java)
                User(id = doctor?.id ?: "", name = doctor?.name ?: "", profileUrl = doctor?.imageUrl ?: "")
            }
        } catch (e: Exception) {
            null
        }
    }


    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    fun logOut() {
        firebaseAuth.signOut()
    }

}