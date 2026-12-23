package com.example.appointmentbookingapp.presentation.ui.home.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.repository.HomeRepository
import com.example.appointmentbookingapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SharedDoctorViewModel @Inject constructor(
    private val repository: HomeRepository
) : ViewModel() {

    private var _selectedDoctor = MutableStateFlow<DoctorItem>(DoctorItem())
    val selectedDoctor = _selectedDoctor.asStateFlow()

    fun fetchDoctorById(doctorId: String) {
        viewModelScope.launch {
            when (val result = repository.getDoctorById(doctorId)) {
                is Resource.Success -> {
                    _selectedDoctor.emit(result.data)
                    Log.d("SharedDoctorViewModel", "fetchDoctorById: Success")
                }
                is Resource.Error -> {
                    Log.e("SharedDoctorViewModel", "fetchDoctorById: ${result.message}")
                }
                else -> {}
            }
        }
    }

    suspend fun setSelectedDoctor(doctorItem: DoctorItem) {
        _selectedDoctor.emit(doctorItem)
        Log.d("SharedDoctorViewModel", "setSelectedDoctor: $doctorItem")
    }
}
