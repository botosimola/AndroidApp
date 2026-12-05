package com.example.my_application.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.Profile
import com.example.my_application.repository.ProfileRepository
import kotlinx.coroutines.launch
import android.net.Uri

class EditProfileViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfileRepository(application)

    private val _profile = MutableLiveData<Result<Profile>>()
    val profile: LiveData<Result<Profile>> = _profile

    private val _saveResult = MutableLiveData<Result<Profile>>()
    val saveResult: LiveData<Result<Profile>> = _saveResult
    private val _uploadResult = MutableLiveData<Result<Profile>>()
    val uploadResult: LiveData<Result<Profile>> = _uploadResult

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
    fun uploadImage(uri: Uri) {
        viewModelScope.launch {
            _uploadResult.value = runCatching { repository.uploadProfileImage(uri) }
        }
    }
}