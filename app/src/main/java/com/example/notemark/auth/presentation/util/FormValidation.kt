package com.example.notemark.auth.presentation.util

import com.example.notemark.auth.domain.Result
import com.example.notemark.auth.domain.UserDataValidator
import com.example.notemark.auth.domain.UserDataValidator.EmailError
import com.example.notemark.auth.domain.UserDataValidator.PasswordError
import com.example.notemark.auth.domain.UserDataValidator.PasswordMatchError
import com.example.notemark.auth.domain.UserDataValidator.UsernameError


object FormValidation {

    private const val PASSWORD_RULE_MESSAGE = "Password must be at least 8 characters and include a number or symbol."
    private val validator = UserDataValidator()

    fun validateUsername(username: String): ValidationResult {
        return when (val result = validator.validateUsername(username)) {
            is Result.Success -> ValidationResult.Valid
            is Result.Error -> when (result.error) {
                UsernameError.TOO_SHORT -> ValidationResult.Error("Username must be at least 3 characters.")
                UsernameError.TOO_LONG -> ValidationResult.Error("Username can't be longer than 20 characters.")
            }
        }
    }

    fun validateEmail(email: String): ValidationResult {
        return when (val result = validator.validateEmail(email)) {
            is Result.Success -> ValidationResult.Valid
            is Result.Error -> when (result.error) {
                EmailError.INVALID_FORMAT -> ValidationResult.Error("Invalid email provided")
            }
        }
    }

    fun validatePassword(password: String): ValidationResult {
        return when (val result = validator.validatePassword(password)) {
            is Result.Success -> ValidationResult.Valid
            is Result.Error -> when (result.error) {
                PasswordError.TOO_SHORT,
                PasswordError.NO_NUMBER_OR_SYMBOL -> ValidationResult.Error(PASSWORD_RULE_MESSAGE)
            }
        }
    }

    fun validateRepeatPassword(password: String, repeatPassword: String): ValidationResult {
        return when (val result = validator.validateRepeatPassword(password, repeatPassword)) {
            is Result.Success -> ValidationResult.Valid
            is Result.Error -> when (result.error) {
                PasswordMatchError.PASSWORDS_DO_NOT_MATCH -> ValidationResult.Error("Passwords do not match")
            }
        }
    }

    fun isFormValid(
        username: String,
        email: String,
        password: String,
        repeatPassword: String
    ): Boolean = validator.isFormValid(username, email, password, repeatPassword)
}

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}