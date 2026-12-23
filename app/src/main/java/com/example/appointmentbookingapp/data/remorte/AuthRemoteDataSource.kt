package com.example.appointmentbookingapp.data.remorte

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.appointmentbookingapp.domain.model.DoctorExtras
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.util.Resource
import com.example.appointmentbookingapp.util.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {
    val logTag = "AuthRemoteDataSource"

    suspend fun signUp(
        currUser: User,
        role: String,
        doctorExtras: DoctorExtras? = null,
        profileImageUri: Uri?
    ): Resource<Unit> {
        return try {
            val authResult = firebaseAuth
                .createUserWithEmailAndPassword(currUser.email, currUser.password)
                .await()
            val firebaseUser = authResult.user
            val uid = firebaseUser?.uid ?: throw Exception("UID generation failed")

            // CONVERT IMAGE TO BASE64 STRING
            val base64Image = profileImageUri?.let { uriToBase64(it) } ?: ""

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(currUser.name)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            when (role.lowercase()) {
                UserRole.PATIENT -> {
                    val patientData = currUser.copy(
                        id = uid,
                        role = UserRole.PATIENT,
                        profileUrl = base64Image // Storing Base64 String
                    )
                    savePatientToFirestore(uid, patientData)
                }
                UserRole.DOCTOR -> {
                    if (doctorExtras == null) throw IllegalArgumentException("Doctor extras missing")
                    val doctorItem = DoctorItem(
                        id = uid,
                        name = currUser.name,
                        email = currUser.email,
                        imageUrl = base64Image, // Storing Base64 String
                        docCategory = doctorExtras.docCategory,
                        experienceYears = doctorExtras.experienceYears,
                        consultationFee = doctorExtras.consultationFee,
                        languagesSpoken = doctorExtras.languagesSpoken,
                        gender = doctorExtras.gender,
                        aboutDoctor = doctorExtras.aboutDoctor,
                        role = UserRole.DOCTOR
                    )
                    saveDoctorToFirestore(uid, doctorItem)
                }
                else -> throw IllegalArgumentException("Invalid role: $role")
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Sign up failed")
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true)
            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
        } catch (e: Exception) { null }
    }

    suspend fun signIn(email: String, password: String): Resource<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Sign in failed")
        }
    }

    private suspend fun savePatientToFirestore(userId: String, user: User) {
        firestore.collection("users").document(userId).set(user).await()
    }

    private suspend fun saveDoctorToFirestore(userId: String, doctor: DoctorItem) {
        firestore.collection("doctors").document(userId).set(doctor).await()
    }
}