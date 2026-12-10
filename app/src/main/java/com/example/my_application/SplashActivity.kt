package com.example.my_application

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import com.example.my_application.databinding.ActivitySplashBinding
import android.os.SystemClock
import androidx.lifecycle.lifecycleScope
import com.example.my_application.network.RetrofitClient
import com.example.my_application.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashActivity : AppCompatActivity() {
    private val tag = "SplashActivity"
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        private const val SPLASH_TIME_OUT = 2_000L
    }
    private suspend fun refreshSession() {
        val session = SessionManager(applicationContext)
        val refreshToken = session.fetchRefreshToken() ?: return
        try {
            val response = withTimeoutOrNull(4000L) {
                RetrofitClient.getInstance(applicationContext)
                    .refreshTokens("Bearer $refreshToken")
            } ?: return
            val tokens = response.body()
            if (response.isSuccessful && tokens != null) {
                session.saveTokens(tokens.accessToken, tokens.refreshToken)
            } else if (response.code() == 401 || response.code() == 403) {
                session.clearAll()
            }
        } catch (e: Exception) {
            // nincs hálózat vagy a backend nem érhető el: a meglévő tokenekkel megyünk tovább
            Log.d(tag, "refresh failed: ${e.message}")
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(tag, "onCreate: SplashActivity created")

        binding.logo.alpha = 0f
        binding.logo.scaleX = 0.85f
        binding.logo.scaleY = 0.85f
        binding.logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700L).start()
        binding.appName.animate().alpha(1f).setStartDelay(250L).setDuration(500L).start()
        binding.tagline.animate().alpha(1f).setStartDelay(400L).setDuration(500L).start()
        binding.description.animate().alpha(1f).setStartDelay(550L).setDuration(500L).start()

        val startedAt = SystemClock.elapsedRealtime()
        lifecycleScope.launch {
            refreshSession()
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            delay((SPLASH_TIME_OUT - elapsed).coerceAtLeast(0L))
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart: SplashActivity started")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume: SplashActivity resumed")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause: SplashActivity paused")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop: SplashActivity stopped")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "onRestart: SplashActivity restarted")
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
        Log.d(tag, "onDestroy: SplashActivity destroyed")
    }
}