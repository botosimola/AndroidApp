package com.example.my_application.utils

import android.util.Base64
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.my_application.R

object ProfileImages {
    // Csak relatív képcímnél használjuk. A RetrofitClient base URL-jével egyezzen
    // (telefonon localhost, emulátoron 10.0.2.2).
    private const val BASE_URL = "http://localhost:8080"

    fun load(view: ImageView, url: String?, base64: String? = null) {
        val full = when {
            url.isNullOrBlank() -> null
            url.startsWith("http") -> url
            else -> BASE_URL + (if (url.startsWith("/")) url else "/$url")
        }
        val source: Any? = when {
            full != null -> full
            !base64.isNullOrBlank() -> runCatching {
                Base64.decode(base64.substringAfter("base64,"), Base64.DEFAULT)
            }.getOrNull()
            else -> null
        }
        Glide.with(view)
            .load(source)
            .circleCrop()
            .placeholder(R.drawable.ic_profile)
            .error(R.drawable.ic_profile)
            .into(view)
    }
}