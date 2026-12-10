package com.example.my_application.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.CreateProgressRequest
import com.example.my_application.model.ProgressResponseDto
import com.example.my_application.repository.ScheduleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

class AddProgressViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _result = MutableLiveData<Result<ProgressResponseDto>>()
    val result: LiveData<Result<ProgressResponseDto>> = _result

    fun saveProgress(
        scheduleId: Long,
        loggedTime: Double?,
        notes: String,
        isCompleted: Boolean
    ) {
        viewModelScope.launch {
            _result.value = runCatching {
                repository.createProgress(
                    CreateProgressRequest(
                        scheduleId = scheduleId,
                        date = LocalDate.now().toString(),
                        loggedTime = loggedTime,
                        notes = notes.ifBlank { null },
                        isCompleted = isCompleted
                    )
                )
            }
        }
    }
}