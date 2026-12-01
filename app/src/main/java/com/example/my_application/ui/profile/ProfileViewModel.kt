package com.example.my_application.ui.profile
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.AuthResponse
import com.example.my_application.model.Profile
import com.example.my_application.repository.ProfileRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class ProfileViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfileRepository(application)

    private val _profile = MutableLiveData<Result<Profile>>()
    val profile: LiveData<Result<Profile>> = _profile

    fun getProfile(): Unit {
        viewModelScope.launch {
            _profile.value = runCatching {
                repository.getProfile()
            }
        }
    }
}
