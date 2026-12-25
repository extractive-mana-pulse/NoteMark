package com.example.notemark.auth.domain

class UserDataValidator {

    fun validateUsername(username: String): Result<Unit, UsernameError> {
        if(username.length < 3) {
            return Result.Error(UsernameError.TOO_SHORT)
        }
        if(username.length > 20) {
            return Result.Error(UsernameError.TOO_LONG)
        }
        return Result.Success(Unit)
    }

    fun validateEmail(email: String): Result<Unit, EmailError> {
        return if (EMAIL_REGEX.matches(email)) {
            Result.Success(Unit)
        } else {
            Result.Error(EmailError.INVALID_FORMAT)
        }
    }

    fun validatePassword(password: String): Result<Unit, PasswordError> {
        if(password.length < 8) {
            return Result.Error(PasswordError.TOO_SHORT)
        }

        val hasNumberOrSymbol = password.any { it.isDigit() || !it.isLetterOrDigit() }
        if(!hasNumberOrSymbol) {
            return Result.Error(PasswordError.NO_NUMBER_OR_SYMBOL)
        }

        return Result.Success(Unit)
    }

    fun validateRepeatPassword(password: String, repeatPassword: String): Result<Unit, PasswordMatchError> {
        if(password != repeatPassword) {
            return Result.Error(PasswordMatchError.PASSWORDS_DO_NOT_MATCH)
        }
        return Result.Success(Unit)
    }

    fun isFormValid(
        username: String,
        email: String,
        password: String,
        repeatPassword: String
    ): Boolean {
        return validateUsername(username) is Result.Success &&
                validateEmail(email) is Result.Success &&
                validatePassword(password) is Result.Success &&
                validateRepeatPassword(password, repeatPassword) is Result.Success
    }

    enum class PasswordError: Error {
        TOO_SHORT,
        NO_NUMBER_OR_SYMBOL
    }

    enum class EmailError: Error {
        INVALID_FORMAT,
    }

    enum class UsernameError: Error {
        TOO_SHORT,
        TOO_LONG
    }

    enum class PasswordMatchError : Error {
        PASSWORDS_DO_NOT_MATCH
    }

    private companion object {
        // Same pattern as android.util.Patterns.EMAIL_ADDRESS, copied so the domain layer doesn't depend on Android.
        val EMAIL_REGEX = Regex(
            "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
        )
    }
}
