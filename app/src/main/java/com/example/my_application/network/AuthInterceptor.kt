package com.example.my_application.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import com.example.my_application.utils.SessionManager

class AuthInterceptor(context: Context) : Interceptor {
    private val sessionManager = SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        sessionManager.fetchAuthToken()?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer " + token)
        }
        val response = chain.proceed(requestBuilder.build())
        if (response.code == 401) {
            sessionManager.clearAuthToken()
        }
        return response
    }
}
