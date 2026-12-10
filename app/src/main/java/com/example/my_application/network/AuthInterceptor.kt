package com.example.my_application.network

import android.content.Context
import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import com.example.my_application.utils.SessionManager

class AuthInterceptor(context: Context) : Interceptor {
    private val sessionManager = SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val addedToken = original.header("Authorization") == null
        val requestBuilder = original.newBuilder()
        if (addedToken) {
            sessionManager.fetchAuthToken()?.let { token ->
                requestBuilder.addHeader("Authorization", "Bearer " + token)
            }
        }
        val request = requestBuilder.build()
        val response = chain.proceed(request)
        Log.d("Progr3ss", "${request.method} ${request.url.encodedPath} -> ${response.code}")
        if (response.code == 401 && addedToken) {
            sessionManager.clearAuthToken()
        }
        return response
    }
}