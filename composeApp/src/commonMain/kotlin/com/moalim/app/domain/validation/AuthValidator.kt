package com.moalim.app.domain.validation

object AuthValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE_CLEAN_REGEX = Regex("[\\s\\-+()]+")
    private val DIGITS_ONLY_REGEX = Regex("^\\d{10,15}$")

    fun normalizeDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> append(ch)
            }
        }
    }

    fun validateIdentifier(rawIdentifier: String): String? {
        val trimmed = rawIdentifier.trim()
        if (trimmed.isEmpty()) {
            return "يرجى إدخال رقم الهاتف أو البريد الإلكتروني"
        }
        return if (trimmed.contains('@')) {
            if (EMAIL_REGEX.matches(trimmed)) {
                null
            } else {
                "يرجى إدخال بريد إلكتروني صحيح"
            }
        } else {
            val normalized = normalizeDigits(trimmed).replace(PHONE_CLEAN_REGEX, "")
            if (DIGITS_ONLY_REGEX.matches(normalized)) {
                null
            } else {
                "يرجى إدخال رقم هاتف صحيح أو بريد إلكتروني"
            }
        }
    }

    fun validatePassword(password: String): String? {
        if (password.isEmpty()) {
            return "يرجى إدخال كلمة المرور"
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return "يجب أن تتكون كلمة المرور من $MIN_PASSWORD_LENGTH أحرف على الأقل"
        }
        return null
    }

    fun validateFullName(fullName: String): String? {
        val trimmed = fullName.trim()
        if (trimmed.length < MIN_NAME_LENGTH) {
            return "يرجى إدخال الاسم الكامل ($MIN_NAME_LENGTH أحرف على الأقل)"
        }
        return null
    }

    fun validateSubject(subject: String): String? {
        if (subject.trim().isEmpty()) {
            return "يرجى إدخال المادة الدراسية"
        }
        return null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        if (confirmPassword.isEmpty()) {
            return "يرجى تأكيد كلمة المرور"
        }
        if (confirmPassword != password) {
            return "كلمتا المرور غير متطابقتين"
        }
        return null
    }

    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_NAME_LENGTH = 3
}
