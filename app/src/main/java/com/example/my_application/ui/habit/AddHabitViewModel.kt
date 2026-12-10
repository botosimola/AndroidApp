package com.example.my_application.ui.habit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.my_application.model.CreateHabitRequest
import com.example.my_application.model.HabitCategory
import com.example.my_application.model.HabitResponse
import com.example.my_application.repository.ScheduleRepository
import kotlinx.coroutines.launch

class AddHabitViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _categories = MutableLiveData<Result<List<HabitCategory>>>()
    val categories: LiveData<Result<List<HabitCategory>>> = _categories

    private val _result = MutableLiveData<Result<HabitResponse>>()
    val result: LiveData<Result<HabitResponse>> = _result

    fun loadCategories() {
        viewModelScope.launch {
            _categories.value = runCatching {
                repository.getHabitCategories()
            }
        }
    }

    fun saveHabit(name: String, description: String, goal: String, categoryId: Long) {
        viewModelScope.launch {
            _result.value = runCatching {
                repository.createHabit(
                    CreateHabitRequest(
                        name = name,
                        description = description.ifBlank { null },
                        categoryId = categoryId,
                        goal = goal
                    )
                )
            }
        }
    }
}