package com.example.auth

data class PasswordRequirementStatus(
    val minLength: Boolean,
    val maxLengthOk: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean,
    val hasSpecialChar: Boolean,
    val noWhitespace: Boolean
) {
    val isAllSatisfied: Boolean
        get() = minLength &&
            maxLengthOk &&
            hasUppercase &&
            hasLowercase &&
            hasDigit &&
            hasSpecialChar &&
            noWhitespace
}

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 72
    const val MAX_EMAIL_LENGTH = 120

    private val strictEmailRegex = Regex(
        "^[A-Za-z0-9+_%-]+(\\.[A-Za-z0-9+_%-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$"
    )

    fun normalizeEmail(raw: String): String = raw.trim().lowercase()

    fun validateDisplayName(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your name."
            trimmed.length < 2 -> "Name must be at least 2 characters."
            trimmed.length > 50 -> "Name must be 50 characters or fewer."
            else -> null
        }
    }

    fun validateEmail(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required."
            trimmed.any { it.isWhitespace() } -> "Email cannot contain spaces."
            trimmed.length > MAX_EMAIL_LENGTH -> "Email address is too long."
            trimmed.contains("..") -> "Email cannot contain consecutive dots."
            !strictEmailRegex.matches(trimmed) -> "Enter a valid email address (e.g. name@example.com)."
            else -> null
        }
    }

    fun inspectPassword(password: String): PasswordRequirementStatus {
        return PasswordRequirementStatus(
            minLength = password.length >= MIN_PASSWORD_LENGTH,
            maxLengthOk = password.length <= MAX_PASSWORD_LENGTH,
            hasUppercase = password.any { it in 'A'..'Z' },
            hasLowercase = password.any { it in 'a'..'z' },
            hasDigit = password.any { it in '0'..'9' },
            hasSpecialChar = password.any { !it.isLetterOrDigit() && !it.isWhitespace() },
            noWhitespace = password.none { it.isWhitespace() }
        )
    }

    fun validateNewPassword(password: String): String? {
        val status = inspectPassword(password)
        return when {
            password.isEmpty() -> "Password is required."
            !status.noWhitespace -> "Password cannot contain spaces."
            !status.minLength -> "Password must be at least $MIN_PASSWORD_LENGTH characters."
            !status.maxLengthOk -> "Password must be $MAX_PASSWORD_LENGTH characters or fewer."
            !status.hasUppercase -> "Include at least one uppercase letter (A-Z)."
            !status.hasLowercase -> "Include at least one lowercase letter (a-z)."
            !status.hasDigit -> "Include at least one number (0-9)."
            !status.hasSpecialChar -> "Include at least one special character (e.g. !@#\$%)."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        return when {
            confirm.isEmpty() -> "Please confirm your password."
            password != confirm -> "Passwords do not match."
            else -> null
        }
    }
}
