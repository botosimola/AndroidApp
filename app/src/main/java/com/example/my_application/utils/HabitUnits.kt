package com.example.my_application.utils

object HabitUnits {
    fun unitFor(categoryName: String?): String =
        when (categoryName?.lowercase()) {
            "hydration" -> "ml"
            else -> "min"
        }

    fun isTime(categoryName: String?): Boolean = unitFor(categoryName) == "min"
}