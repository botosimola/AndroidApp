package com.example.my_application.repository

import com.example.my_application.network.RetrofitClient
import com.example.my_application.model.AuthRequest
import com.example.my_application.model.RegisterRequest
import android.content.Context

class AuthRepository(context: Context) {
    private val api = RetrofitClient.getInstance(context)

    suspend fun login(email: String, password: String) =
        api.login(AuthRequest(email = email, password = password))

    suspend fun register(username: String, email: String, password: String) =
        api.register(RegisterRequest(username = username, email = email, password = password))
    suspend fun logout() = api.logout()
}
