package com.example.my_application.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.ScheduleResponse
import com.example.my_application.model.UpdateScheduleRequest
import com.example.my_application.repository.ScheduleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class EditScheduleViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _schedule = MutableLiveData<Result<ScheduleResponse>>()
    val schedule: LiveData<Result<ScheduleResponse>> = _schedule

    private val _saveResult = MutableLiveData<Result<ScheduleResponse>>()
    val saveResult: LiveData<Result<ScheduleResponse>> = _saveResult

    fun loadSchedule(id: Long) {
        viewModelScope.launch {
            _schedule.value = runCatching { repository.getScheduleById(id) }
        }
    }

    fun save(
        id: Long,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime?,
        durationMinutes: Int?,
        status: String,
        notes: String
    ) {
        val request = UpdateScheduleRequest(
            startTime = toIso(date, startTime),
            endTime = endTime?.let { toIso(date, it) },
            durationMinutes = durationMinutes,
            status = status,
            notes = notes
        )
        viewModelScope.launch {
            _saveResult.value = runCatching { repository.updateSchedule(id, request) }
        }
    }

    private fun toIso(date: LocalDate, time: LocalTime): String =
        date.atTime(time).atZone(ZoneId.systemDefault()).toInstant().toString()
}