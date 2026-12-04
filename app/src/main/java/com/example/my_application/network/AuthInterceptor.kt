package com.example.my_application.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import com.example.my_application.utils.SessionManager
import android.util.Log

class AuthInterceptor(context: Context) : Interceptor {
    private val sessionManager = SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        sessionManager.fetchAuthToken()?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer " + token)
        }
        val request = requestBuilder.build()
        val response = chain.proceed(request)
        Log.d("Progr3ss", "${request.method} ${request.url.encodedPath} -> ${response.code}")
        if (!response.isSuccessful) {
            Log.d("Progr3ss", "error body: " + response.peekBody(1024).string())
        }
        if (response.code == 401) {
            sessionManager.clearAuthToken()
        }
        return response
    }
}
