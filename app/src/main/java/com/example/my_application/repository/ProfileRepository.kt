package com.example.my_application.repository

import com.example.my_application.model.Profile
import com.example.my_application.network.RetrofitClient
import com.example.my_application.model.AuthRequest
import com.example.my_application.model.RegisterRequest
import android.content.Context
import com.example.my_application.model.UpdateProfileRequest

class ProfileRepository(context: Context) {
    private val api = RetrofitClient.getInstance(context)

    suspend fun getProfile(): Profile{
        val response = api.getProfile()
        return response
    }
    suspend fun updateProfile(username: String): Profile =
        api.updateProfile(UpdateProfileRequest(username = username))

}
