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
import com.example.my_application.model.HabitResponse
import com.example.my_application.model.ScheduleResponse
import java.time.LocalDate

class ProfileViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfileRepository(application)
    private val authRepository = AuthRepository(application)
    private val sessionManager = SessionManager(application)

    private val _profile = MutableLiveData<Result<Profile>>()
    val profile: LiveData<Result<Profile>> = _profile

    private val _loggedOut = MutableLiveData<Boolean>()
    val loggedOut: LiveData<Boolean> = _loggedOut
    private val _habits = MutableLiveData<Result<List<HabitResponse>>>()
    val habits: LiveData<Result<List<HabitResponse>>> = _habits
    private val _habitProgress = MutableLiveData<Map<Long, Int>>()
    val habitProgress: LiveData<Map<Long, Int>> = _habitProgress
    fun getProfile(): Unit {
        viewModelScope.launch {
            val result = runCatching { repository.getProfile() }
            _profile.value = result
            result.onSuccess { profile ->
                val userId = sessionManager.fetchUserId() ?: profile.id.toLong()
                _habits.value = runCatching {
                    repository.getHabitsByUser(userId)
                }
                loadHabitProgress()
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
    private fun loadHabitProgress() {
        viewModelScope.launch {
            val days = listOf(LocalDate.now().toString())
            val schedules = repository.getSchedulesForDays(days)
            _habitProgress.value = schedules
                .filter { it.habit != null }
                .groupBy { it.habit!!.id }
                .mapValues { (_, list) ->
                    (list.map { ratioOf(it) }.average() * 100).toInt()
                }
        }
    }

    private fun ratioOf(s: ScheduleResponse): Double {
        val progress = s.progress.orEmpty()
        val done = s.status.equals("Completed", ignoreCase = true) ||
                progress.any { it.isCompleted == true }
        if (done) return 1.0
        val duration = s.durationMinutes ?: return 0.0
        if (duration <= 0) return 0.0
        val logged = progress.sumOf { it.loggedTime ?: 0.0 }
        return (logged / duration).coerceIn(0.0, 1.0)
    }
}