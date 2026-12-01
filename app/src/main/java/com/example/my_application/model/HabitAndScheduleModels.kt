package com.example.my_application.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
@Serializable
data class HabitCategory(
    val id: Long,
    val name: String,
    val iconUrl: String? = null
)
@Serializable
data class HabitResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val category: HabitCategory,
    val goal: String,
    val created_at: String,
    val updated_at: String
)
@Serializable
data class ScheduleResponse(
    val id: Long,
    @SerializedName("start_time")
    val startTime: LocalDateTime? = null,
    @SerializedName("end_time")
    val endTime: LocalDateTime? = null,
    val status: String? = null,
    val date: String? = null,
    @SerializedName("is_custom")
    val isCustom: Boolean,
    @SerializedName("created_at")
    val createdAt: LocalDateTime? = null,
    @SerializedName("updated_at")
    val updatedAt: LocalDateTime? = null,
    val type: String? = null,
    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,
    val notes: String? = null,
    val participants: List<ParticipantDto>? = emptyList(),
    val habit: HabitResponse? = null,
    val progress: List<ProgressResponseDto>? = emptyList(),
    val isParticipantOnly: Boolean,
)
@Serializable
data class ProgressResponseDto(
    val id: Long? = null,
    val date: String? = null,
    @SerializedName("logged_time")
    val loggedTime: Double? = null,
    val notes: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean? = null
)
@Serializable
data class ParticipantDto(
    val id: Long,
    val name: String,
    val email: String,
    val profileImage: String? = null
)

data class CreateHabitRequest(
    val name: String,
    val description: String? = null,
    val categoryId: Long,
    val goal: String
)

data class CreateProgressRequest(
    val scheduleId: Long,
    val date: String,
    @SerializedName("logged_time") val loggedTime: Double? = null,
    val notes: String? = null,
    @SerializedName("is_completed") val isCompleted: Boolean? = null
)

data class CreateCustomScheduleRequest(
    val habitId: Long,
    val date: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("is_custom") val isCustom: Boolean = true,
    @SerializedName("end_time") val endTime: String? = null,
    @SerializedName("duration_minutes") val durationMinutes: Int? = null,
    val participantIds: List<Long> = emptyList(),
    val notes: String? = null
)

data class CreateRecurringScheduleRequest(
    val habitId: Long,
    @SerializedName("start_time") val startTime: String,
    val repeatPattern: String,
    @SerializedName("is_custom") val isCustom: Boolean = true,
    @SerializedName("end_time") val endTime: String? = null,
    @SerializedName("duration_minutes") val durationMinutes: Int? = null,
    val repeatDays: Int = 30,
    val participantIds: List<Long> = emptyList(),
    val notes: String? = null
)

data class CreateWeekdayScheduleRequest(
    val habitId: Long,
    @SerializedName("start_time") val startTime: String,
    val daysOfWeek: List<Int>,
    val numberOfWeeks: Int = 4,
    @SerializedName("duration_minutes") val durationMinutes: Int? = null,
    @SerializedName("end_time") val endTime: String? = null,
    val participantIds: List<Long> = emptyList(),
    val notes: String? = null
)
data class UpdateScheduleRequest(
    @SerializedName("start_time") val startTime: String? = null,
    @SerializedName("end_time") val endTime: String? = null,
    @SerializedName("duration_minutes") val durationMinutes: Int? = null,
    val status: String? = null,
    val notes: String? = null
)