package com.example.appointmentbookingapp.data.repository

import com.example.appointmentbookingapp.data.remorte.ProfileRemoteDataSource
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.domain.repository.ProfileRepository
import com.example.appointmentbookingapp.util.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

class ProfileRepositoryImp @Inject constructor(
    private val profileRemoteDataSource: ProfileRemoteDataSource
): ProfileRepository {
    private val _userRole = MutableStateFlow(UserRole.NONE)
    override val userRole: StateFlow<String> = _userRole.asStateFlow()
    private val _profileUpdateSignal = MutableSharedFlow<Unit>(replay = 1)
    override val profileUpdateSignal: SharedFlow<Unit> = _profileUpdateSignal.asSharedFlow()

    override suspend fun triggerRefresh() {
        _profileUpdateSignal.emit(Unit)
    }

    // Update your updateProfile to trigger the signal
    override suspend fun updateProfile(newName: String, newImageUrl: String?): Boolean {
        val success = profileRemoteDataSource.updateProfile(newName, newImageUrl)
        if (success) {
            triggerRefresh() // Tell everyone to refresh!
        }
        return success
    }

    override suspend fun loadUserRole() {
        val role = getCurrentUserRole() ?: UserRole.NONE
        _userRole.value = role
    }

    override fun setUserRoleManually(role: String) {
        _userRole.value = role
    }


    override fun getCurrentUserId(): String? {
        return profileRemoteDataSource.getCurrentUserId()
    }

    override fun getCurrentUserName(): String? {
        return profileRemoteDataSource.getCurrentUserName()
    }

    override fun getCurrentEmail(): String? {
        return profileRemoteDataSource.getCurrentEmail()
    }

    override suspend fun getCurrentUserRole(): String? {
        return profileRemoteDataSource.getCurrentUserRole()
    }

    override fun isUserLoggedIn(): Boolean {
        return profileRemoteDataSource.isUserLoggedIn()
    }
    override suspend fun uploadImage(uri: android.net.Uri): String? {
        return profileRemoteDataSource.uploadProfileImage(uri)
    }
    override suspend fun getCurrentUserData(): User? {
        val role = getCurrentUserRole() ?: return null
        return profileRemoteDataSource.getCurrentUserData(role)
    }

    override fun logOut() = profileRemoteDataSource.logOut()

}