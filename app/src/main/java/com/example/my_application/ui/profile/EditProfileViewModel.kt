package com.example.my_application.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.Profile
import com.example.my_application.repository.ProfileRepository
import kotlinx.coroutines.launch

class EditProfileViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfileRepository(application)

    private val _profile = MutableLiveData<Result<Profile>>()
    val profile: LiveData<Result<Profile>> = _profile

    private val _saveResult = MutableLiveData<Result<Profile>>()
    val saveResult: LiveData<Result<Profile>> = _saveResult

    fun loadProfile() {
        viewModelScope.launch {
            _profile.value = runCatching { repository.getProfile() }
        }
    }

    fun saveUsername(username: String) {
        viewModelScope.launch {
            _saveResult.value = runCatching { repository.updateProfile(username) }
        }
    }
}