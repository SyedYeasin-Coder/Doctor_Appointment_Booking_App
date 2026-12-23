package com.example.appointmentbookingapp.presentation.ui.appointment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentbookingapp.domain.model.Appointment
import com.example.appointmentbookingapp.domain.model.AppointmentWithDoctor
import com.example.appointmentbookingapp.domain.model.AppointmentWithPatient
import com.example.appointmentbookingapp.domain.repository.AppointmentRepository
import com.example.appointmentbookingapp.domain.util.AppointmentStatusString
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.util.Resource
import com.example.appointmentbookingapp.util.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val repository: AppointmentRepository
) : ViewModel() {
    private val _bookingConfirmState = MutableStateFlow<UiState<Unit>?>(null)
    val bookingConfirmState: StateFlow<UiState<Unit>?> = _bookingConfirmState
    private val logTag: String = "AppointmentViewModel"

    private val _bookingState = MutableStateFlow<UiState<Unit>?>(null)
    val bookingState: StateFlow<UiState<Unit>?> = _bookingState

    private val _bookingCancelState = MutableStateFlow<UiState<Unit>?>(null)
    val bookingCancelState: StateFlow<UiState<Unit>?> = _bookingCancelState

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId

    private val _firebaseTimeFlow = MutableStateFlow<UiState<LocalDate>>(UiState.Loading)
    val firebaseTimeFlow = _firebaseTimeFlow.asStateFlow()

    private val _isSlotAvailable = MutableStateFlow<Boolean?>(null)
    val isSlotAvailable: StateFlow<Boolean?> = _isSlotAvailable

    private val _notAvailableSlots = MutableStateFlow<List<String?>>(emptyList())
    val notAvailableSlots: MutableStateFlow<List<String?>> = _notAvailableSlots

    private val _appointmentsForPatient = MutableStateFlow<UiState<List<AppointmentWithDoctor?>>>(UiState.Loading)
    val appointmentsForPatient: StateFlow<UiState<List<AppointmentWithDoctor?>>> = _appointmentsForPatient

    private val _appointmentsForDoctor = MutableStateFlow<UiState<List<AppointmentWithPatient?>>>(UiState.Loading)
    val appointmentsForDoctor: StateFlow<UiState<List<AppointmentWithPatient?>>> = _appointmentsForDoctor

    init {
        getFirebaseServerTime()
        getCurrentUserId()
    }

    private fun getCurrentUserId() {
        _currentUserId.value = repository.getCurrentUserId()
    }


    private fun getFirebaseServerTime() = viewModelScope.launch {
        Log.d("AppointmentViewModel", "getFirebaseServerTime is called")
        _firebaseTimeFlow.value = UiState.Loading

        when (val time = repository.getFirebaseServerTime()) {
            is Resource.Success -> {
                _firebaseTimeFlow.value = UiState.Success(time.data)
            }

            is Resource.Error -> {
                _firebaseTimeFlow.value = UiState.Error(time.message)
            }

            else -> {}
        }
    }

    fun bookAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _bookingState.value = UiState.Loading
            try {
                repository.bookAppointment(appointment)
                _bookingState.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _bookingState.value = UiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _bookingCancelState.value = UiState.Loading
            try {
                val cancelledAppointment = appointment.copy(status = AppointmentStatusString.CANCELLED)
                repository.bookAppointment(cancelledAppointment)

                val allAppointments = repository.getMyAppointments()
                val cancelledList = allAppointments
                    .filter { it?.status == AppointmentStatusString.CANCELLED }
                    .sortedByDescending { it?.appointmentDate }

                if (cancelledList.size > 10) {
                    val itemsToDelete = cancelledList.drop(10)
                    itemsToDelete.forEach { oldApp ->
                        oldApp?.let { repository.cancelAppointment(it) }
                    }
                }

                _bookingCancelState.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _bookingCancelState.value = UiState.Error(e.message ?: "Something went wrong")
            }
        }
    }


    fun getNotAvailableSlots(doctorId: String, date: Date) = viewModelScope.launch {
        val result = repository.getNotAvailableSlots(doctorId, date)
        _notAvailableSlots.value = result

        Log.d("AppointmentViewModel", "getNotAvailableSlots: $result")

    }

    fun getAppointments() = viewModelScope.launch {
        Log.d(logTag, "getAppointments is called")
        _appointmentsForPatient.value = UiState.Loading
        try {
            val myAppointments = repository.getMyAppointments()

            val doctorIds = myAppointments.map { it?.doctorId }.distinct()

            val doctorMap = doctorIds.associateWith { id ->
                async { repository.getDoctorById(id!!) }
            }.mapValues { it.value.await() }

            // Added .distinctBy to prevent UI duplicates
            val result = myAppointments.map {
                AppointmentWithDoctor(
                    appointment = it!!,
                    doctor = doctorMap[it.doctorId]
                )
            }.distinctBy { it.appointment.appointmentId }

            Log.d(logTag, "getAppointments: Successfully fetched ${result.size} unique items")
            _appointmentsForPatient.value = UiState.Success(result)
        } catch (e: Exception) {
            _appointmentsForPatient.value = UiState.Error(e.message ?: "Something went wrong")
        }
    }

    fun getAppointmentsForDoctor() = viewModelScope.launch {
        Log.d(logTag, "getAppointmentsForDoctor is called")
        _appointmentsForDoctor.value = UiState.Loading
        try {
            val myAppointments = repository.getMyAppointmentsAsDoctor()

            val patientIds = myAppointments.map { it?.patientId }.distinct()

            val patientMap = patientIds.associateWith { id ->
                async { repository.getPatientById(id!!) }
            }.mapValues { it.value.await() }

            val result = myAppointments.map {
                AppointmentWithPatient(
                    appointment = it!!,
                    patient = patientMap[it.patientId]
                )
            }.distinctBy { it.appointment.appointmentId } // ADD THIS LINE

            Log.d(logTag, "getAppointmentsForDoctor: Found ${result.size} items")
            _appointmentsForDoctor.value = UiState.Success(result)
        } catch (e: Exception) {
            Log.e(logTag, "getAppointmentsForDoctor Error: ${e.message}") // Use Log.e for errors
            _appointmentsForDoctor.value = UiState.Error(e.message ?: "Something went wrong")
        }
    }
    fun confirmAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _bookingConfirmState.value = UiState.Loading
            try {
                // Use the utility object here
                val updatedAppointment = appointment.copy(status = AppointmentStatusString.CONFIRMED)
                repository.bookAppointment(updatedAppointment)
                _bookingConfirmState.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _bookingConfirmState.value = UiState.Error(e.message ?: "Failed to confirm")
            }
        }
    }
    fun markAllAppointmentsAsSeen(userRole: String) = viewModelScope.launch {
        repository.markAppointmentsAsSeen(userRole)
        // Refresh the list so the UI reflects the change
        if (userRole == UserRole.PATIENT) getAppointments() else getAppointmentsForDoctor()
    }
}
