package com.example.my_application.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.Profile
import com.example.my_application.repository.AuthRepository
import com.example.my_application.repository.ProfileRepository
import com.example.my_application.utils.SessionManager
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfileRepository(application)
    private val authRepository = AuthRepository(application)
    private val sessionManager = SessionManager(application)

    private val _profile = MutableLiveData<Result<Profile>>()
    val profile: LiveData<Result<Profile>> = _profile

    private val _loggedOut = MutableLiveData<Boolean>()
    val loggedOut: LiveData<Boolean> = _loggedOut

    fun getProfile(): Unit {
        viewModelScope.launch {
            _profile.value = runCatching {
                repository.getProfile()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            // a szerver fele jelezzuk, de ha nem sikerul, attol meg kilepunk
            runCatching { authRepository.logout() }
            sessionManager.clearAuthToken()
            _loggedOut.value = true
        }
    }
}