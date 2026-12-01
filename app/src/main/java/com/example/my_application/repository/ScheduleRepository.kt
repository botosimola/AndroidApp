package com.example.my_application.repository
import android.content.Context
import com.example.my_application.model.ScheduleResponse
import com.example.my_application.model.*
import com.example.my_application.network.RetrofitClient

public class ScheduleRepository(context:Context) {
    private val api by lazy { RetrofitClient.getInstance(context) }
    suspend fun getScheduleByDay(day: String): List<ScheduleResponse> {
        return api.getScheduleByDay(day)
    }
    suspend fun getHabits(): List<HabitResponse> = api.getHabits()
    suspend fun getHabitCategories(): List<HabitCategory> = api.getHabitCategories()
    suspend fun createHabit(request: CreateHabitRequest): HabitResponse = api.createHabit(request)
    suspend fun createCustomSchedule(request: CreateCustomScheduleRequest): ScheduleResponse =
        api.createCustomSchedule(request)
    suspend fun createRecurringSchedule(request: CreateRecurringScheduleRequest): List<ScheduleResponse> =
        api.createRecurringSchedule(request)
    suspend fun createWeekdaySchedule(request: CreateWeekdayScheduleRequest): List<ScheduleResponse> =
        api.createWeekdaySchedule(request)
    suspend fun getScheduleById(id: Long): ScheduleResponse = api.getScheduleById(id)
    suspend fun createProgress(request: CreateProgressRequest): ProgressResponseDto =
        api.createProgress(request)
    suspend fun deleteSchedule(id: Long) {
        val response = api.deleteSchedule(id)
        if (!response.isSuccessful) {
            throw Exception("HTTP_${response.code()}")
        }
    }
    suspend fun updateSchedule(id: Long, request: UpdateScheduleRequest): ScheduleResponse =
        api.updateSchedule(id, request)
}
