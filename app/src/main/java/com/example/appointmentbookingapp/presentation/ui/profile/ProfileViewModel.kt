package com.example.appointmentbookingapp.presentation.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentbookingapp.data.repository.ProfileRepositoryImp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.net.Uri
import android.util.Log
import com.example.appointmentbookingapp.domain.repository.ProfileRepository

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName

    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail

    private val _photoUrl = MutableStateFlow<String?>(null)
    val photoUrl: StateFlow<String?> = _photoUrl

    init {
        observeProfileChanges()
        refreshProfile()
    }
    private fun observeProfileChanges() {
        viewModelScope.launch {
            profileRepository.profileUpdateSignal.collect {
                refreshProfile()
            }
        }
    }
    fun refreshProfile() {
        _userName.value = profileRepository.getCurrentUserName()
        _userEmail.value = profileRepository.getCurrentEmail()

        viewModelScope.launch {
            val userData = profileRepository.getCurrentUserData()
            _photoUrl.value = userData?.profileUrl
            Log.d("ProfileVM", "Profile Refreshed: ${userData?.name}, Image length: ${userData?.profileUrl?.length}")
        }
    }

    fun updateProfile(newName: String, newImageUri: android.net.Uri?) {
        viewModelScope.launch {
            var finalImageUrl: String? = null

            // 1. If user picked a new local image, upload it first
            newImageUri?.let {
                finalImageUrl = profileRepository.uploadImage(it)
            }

            // 2. Save the name and the new URL (if any) to Firestore
            val success = profileRepository.updateProfile(newName, finalImageUrl)

            if (success) {
                refreshProfile() // Refresh UI immediately
            }
        }
    }

    fun logOut() = profileRepository.logOut()
}