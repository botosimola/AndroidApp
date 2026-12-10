package com.example.my_application.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.CreateCustomScheduleRequest
import com.example.my_application.model.CreateRecurringScheduleRequest
import com.example.my_application.model.CreateWeekdayScheduleRequest
import com.example.my_application.model.HabitResponse
import com.example.my_application.repository.ScheduleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class CreateScheduleViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _habits = MutableLiveData<Result<List<HabitResponse>>>()
    val habits: LiveData<Result<List<HabitResponse>>> = _habits

    private val _result = MutableLiveData<Result<Unit>>()
    val result: LiveData<Result<Unit>> = _result

    fun loadHabits() {
        viewModelScope.launch {
            _habits.value = runCatching { repository.getHabits() }
        }
    }

    fun createSchedule(
        habitId: Long,
        time: LocalTime,
        repeatPattern: String,
        durationMinutes: Int?,
        daysOfWeek: List<Int>,
        numberOfWeeks: Int
    ) {
        val startTime = LocalDate.now()
            .atTime(time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toString()

        viewModelScope.launch {
            _result.value = runCatching {
                if (repeatPattern == "custom") {
                    repository.createWeekdaySchedule(
                        CreateWeekdayScheduleRequest(
                            habitId = habitId,
                            startTime = startTime,
                            daysOfWeek = daysOfWeek,
                            numberOfWeeks = numberOfWeeks,
                            durationMinutes = durationMinutes
                        )
                    )
                } else if (repeatPattern == "none") {
                    repository.createCustomSchedule(
                        CreateCustomScheduleRequest(
                            habitId = habitId,
                            date = startTime,
                            startTime = startTime,
                            durationMinutes = durationMinutes
                        )
                    )
                } else {
                    repository.createRecurringSchedule(
                        CreateRecurringScheduleRequest(
                            habitId = habitId,
                            startTime = startTime,
                            repeatPattern = repeatPattern,
                            durationMinutes = durationMinutes
                        )
                    )
                }
                Unit
            }
        }
    }
}