package com.example.my_application.ui.home

import androidx.lifecycle.*
import android.util.Log
import com.example.my_application.repository.ScheduleRepository
import com.example.my_application.model.ScheduleResponse
import kotlinx.coroutines.launch
import com.example.my_application.model.UpdateScheduleRequest
import java.time.LocalDate
class HomeViewModel(private val repository: ScheduleRepository) :
    ViewModel() {
    private val _schedules = MutableLiveData<List<ScheduleResponse>>()
    val schedules: LiveData<List<ScheduleResponse>> get() = _schedules
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage
    private var currentDay: String = LocalDate.now().toString()
    fun getScheduleByDay(day: String) {
        currentDay = day
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getScheduleByDay(day)
                    .sortedBy { it.startTime }
                _schedules.value = response
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load schedules"
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun updateStatus(schedule: ScheduleResponse, isCompleted: Boolean) {
        val newStatus = if (isCompleted) "Completed" else "Planned"
        viewModelScope.launch {
            try {
                repository.updateSchedule(
                    schedule.id,
                    UpdateScheduleRequest(status = newStatus)
                )
                // siker: a helyi listában átírjuk a státuszt, nincs újratöltés
                _schedules.value = _schedules.value.orEmpty().map {
                    if (it.id == schedule.id) it.copy(status = newStatus) else it
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to update status"
                // hiba: újratöltjük a listát, hogy a pipa a valós állapotot mutassa
                getScheduleByDay(currentDay)
            }
        }
    }
    fun clearError() {
        _errorMessage.value = null
    }
}