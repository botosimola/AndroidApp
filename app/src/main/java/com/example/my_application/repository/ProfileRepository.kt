package com.example.my_application.repository

import android.content.Context
import android.net.Uri
import com.example.my_application.model.Profile
import com.example.my_application.model.UpdateProfileRequest
import com.example.my_application.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import com.example.my_application.model.HabitResponse
import com.example.my_application.model.ScheduleResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
class ProfileRepository(context: Context) {
    private val appContext = context.applicationContext
    private val api = RetrofitClient.getInstance(context)

    suspend fun getProfile(): Profile = api.getProfile()
    suspend fun getHabitsByUser(userId: Long): List<HabitResponse> =
        api.getHabitsByUser(userId)

    suspend fun updateProfile(username: String): Profile =
        api.updateProfile(UpdateProfileRequest(username = username))
    suspend fun getSchedulesForDays(days: List<String>): List<ScheduleResponse> =
        coroutineScope {
            days.map { day ->
                async { runCatching { api.getScheduleByDay(day) }.getOrDefault(emptyList()) }
            }.awaitAll().flatten()
        }
    suspend fun uploadProfileImage(uri: Uri): Profile {
        val resolver = appContext.contentResolver
        val bytes = withContext(Dispatchers.IO) {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } ?: throw Exception("Cannot read the selected image")
        val mime = resolver.getType(uri) ?: "image/jpeg"
        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("profileImage", "profile.jpg", body)
        return api.uploadProfileImage(part)
    }
}