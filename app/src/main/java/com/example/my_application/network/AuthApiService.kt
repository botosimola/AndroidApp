package com.example.my_application.network

import com.example.my_application.model.AuthRequest
import com.example.my_application.model.AuthResponse
import com.example.my_application.model.RegisterRequest
import com.example.my_application.model.ScheduleResponse
import com.example.my_application.model.HabitResponse
import com.example.my_application.model.CreateHabitRequest
import com.example.my_application.model.CreateCustomScheduleRequest
import com.example.my_application.model.CreateRecurringScheduleRequest
import com.example.my_application.model.CreateWeekdayScheduleRequest
import com.example.my_application.model.Profile
import com.example.my_application.model.HabitCategory
import com.example.my_application.model.CreateProgressRequest
import com.example.my_application.model.ProgressResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path
import retrofit2.http.DELETE
import com.example.my_application.model.UpdateScheduleRequest
import retrofit2.http.PATCH
import com.example.my_application.model.UpdateProfileRequest
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.example.my_application.model.Tokens
import retrofit2.http.Header

interface AuthApiService {
    @POST("/auth/local/signin")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @POST("/auth/local/signup")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("/profile")
    suspend fun getProfile(): Profile

    @GET("/schedule/day")
    suspend fun getScheduleByDay(@Query("date") day: String):
            List<ScheduleResponse>
    @GET("/schedule/{id}")
    suspend fun getScheduleById(@Path("id") id: Long): ScheduleResponse
    @GET("/habit")
    suspend fun getHabits(): List<HabitResponse>
    @DELETE("/schedule/{id}")
    suspend fun deleteSchedule(@Path("id") id: Long): Response<Unit>
    @GET("/habit/categories")
    suspend fun getHabitCategories(): List<HabitCategory>
    @POST("/habit")
    suspend fun createHabit(@Body request: CreateHabitRequest): HabitResponse
    @POST("/schedule/custom")
    suspend fun createCustomSchedule(@Body request: CreateCustomScheduleRequest): ScheduleResponse
    @POST("/schedule/recurring")
    suspend fun createRecurringSchedule(@Body request: CreateRecurringScheduleRequest): List<ScheduleResponse>
    @POST("/schedule/recurring/weekdays")
    suspend fun createWeekdaySchedule(@Body request: CreateWeekdayScheduleRequest): List<ScheduleResponse>
    @POST("/progress")
    suspend fun createProgress(@Body request: CreateProgressRequest): ProgressResponseDto
    @PATCH("/schedule/{id}")
    suspend fun updateSchedule(
        @Path("id") id: Long,
        @Body request: UpdateScheduleRequest
    ): ScheduleResponse
    @POST("/auth/local/logout")
    suspend fun logout(): Response<Unit>
    @PATCH("/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Profile
    @Multipart
    @POST("/profile/upload-profile-image")
    suspend fun uploadProfileImage(@Part image: MultipartBody.Part): Profile
    @GET("/habit/user/{userId}")
    suspend fun getHabitsByUser(@Path("userId") userId: Long): List<HabitResponse>
    @POST("/auth/local/refresh")
    suspend fun refreshTokens(@Header("Authorization") bearer: String): Response<Tokens>
}