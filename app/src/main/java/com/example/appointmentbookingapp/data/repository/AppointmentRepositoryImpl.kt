package com.example.appointmentbookingapp.data.repository

import android.util.Log
import com.example.appointmentbookingapp.data.remorte.AppointmentRemoteDataSource
import com.example.appointmentbookingapp.domain.model.Appointment
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.domain.repository.AppointmentRepository
import com.example.appointmentbookingapp.util.Resource
import com.example.appointmentbookingapp.util.UserRole
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.util.Date
import javax.inject.Inject

class AppointmentRepositoryImpl @Inject constructor(
    private val remote: AppointmentRemoteDataSource,
    private val firestore: FirebaseFirestore // Added firestore here so it can be used in deleteAppointment
) : AppointmentRepository {

    override fun getCurrentUserId(): String {
        return remote.getCurrentUserId()
    }

    override suspend fun getFirebaseServerTime(): Resource<LocalDate> {
        return try {
            val data = remote.getFirebaseServerTime()
            Resource.Success(data)
        } catch (e: Exception) {
            Resource.Error(e.message.toString())
        }
    }

    override suspend fun bookAppointment(appointment: Appointment) {
        try {
            remote.bookAppointment(appointment)
        } catch (e: Exception) {
            // Log the error for debugging
            Log.e("AppointmentRepo", "Booking error: ${e.message}")
        }
    }

    override suspend fun cancelAppointment(appointment: Appointment) {
        try {
            remote.cancelAppointment(appointment)
        } catch (e: Exception) {
            Log.e("AppointmentRepo", "Cancel error: ${e.message}")
        }
    }

    override suspend fun isTimeSlotAvailable(
        doctorId: String,
        date: LocalDate,
        time: String
    ): Boolean {
        return remote.isTimeSlotAvailable(doctorId, date, time)
    }

    override suspend fun getNotAvailableSlots(doctorId: String, date: Date): List<String?> {
        return remote.getNotAvailableSlots(doctorId, date)
    }

    override suspend fun getMyAppointments(): List<Appointment?> {
        return remote.getMyAppointments()
    }

    override suspend fun getMyAppointmentsAsDoctor(): List<Appointment?> {
        return remote.getMyAppointmentsAsDoctor()
    }

    override suspend fun getPatientById(doctorId: String): User? {
        return remote.getPatientById(doctorId)
    }

    override suspend fun getDoctorById(doctorId: String): DoctorItem? {
        return remote.getDoctorById(doctorId)
    }

    // Now firestore is recognized because it's in the constructor
    override suspend fun deleteAppointment(appointment: Appointment) {
        try {
            firestore.collection("appointments")
                .document(appointment.appointmentId)
                .delete()
                .await()
            Log.d("AppointmentRepo", "Successfully deleted appointment: ${appointment.appointmentId}")
        } catch (e: Exception) {
            Log.e("AppointmentRepo", "Delete failed: ${e.message}")
        }
    }
    override suspend fun markAppointmentsAsSeen(role: String) {
        val userId = remote.getCurrentUserId()
        val collection = "appointments"
        val fieldToMatch = if (role == UserRole.DOCTOR) "doctorId" else "patientId"

        try {
            val snapshot = firestore.collection(collection)
                .whereEqualTo(fieldToMatch, userId)
                .whereEqualTo("isSeen", false)
                .get().await()

            for (doc in snapshot.documents) {
                doc.reference.update("isSeen", true).await()
            }
        } catch (e: Exception) { Log.e("Repo", "Error marking seen: ${e.message}") }
    }
}