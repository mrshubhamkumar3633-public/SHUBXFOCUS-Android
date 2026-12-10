package com.shubxfocus.app.data

/** Pure input checks (unit-tested). Server-side rules still apply on top. */
object AuthValidator {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    const val MIN_PASSWORD = 8

    fun isValidEmail(email: String) = emailRegex.matches(email.trim())
    fun isValidPassword(password: String) = password.length >= MIN_PASSWORD
}
