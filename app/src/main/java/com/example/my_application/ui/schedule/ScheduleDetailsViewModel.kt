package com.example.my_application.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.ScheduleResponse
import com.example.my_application.repository.ScheduleRepository
import kotlinx.coroutines.launch
import com.example.my_application.model.UpdateScheduleRequest

class ScheduleDetailsViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _schedule = MutableLiveData<Result<ScheduleResponse>>()
    val schedule: LiveData<Result<ScheduleResponse>> = _schedule

    private val _notesResult = MutableLiveData<Result<ScheduleResponse>>()
    val notesResult: LiveData<Result<ScheduleResponse>> = _notesResult

    private val _deleteResult = MutableLiveData<Result<Unit>>()
    val deleteResult: LiveData<Result<Unit>> = _deleteResult
    fun loadSchedule(id: Long) {
        viewModelScope.launch {
            _schedule.value = runCatching { repository.getScheduleById(id) }
        }
    }
    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            _deleteResult.value = runCatching { repository.deleteSchedule(id) }
        }
    }
    fun saveNotes(id: Long, notes: String) {
        viewModelScope.launch {
            _notesResult.value = runCatching {
                repository.updateSchedule(id, UpdateScheduleRequest(notes = notes))
            }
        }
    }
    fun markCompleted(id: Long) {
        viewModelScope.launch {
            runCatching {
                repository.updateSchedule(id, UpdateScheduleRequest(status = "Completed"))
            }
            loadSchedule(id)
        }
    }
}