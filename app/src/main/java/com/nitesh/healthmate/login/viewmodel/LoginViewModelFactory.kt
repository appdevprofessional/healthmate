package com.nitesh.healthmate.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.login.usecase.LoginUseCase

/**
 * Factory for creating [LoginViewModel] with its required [LoginUseCase] dependency.
 *
 * Required because [LoginViewModel] takes a constructor parameter and cannot be
 * instantiated by the default [ViewModelProvider] factory.
 */
class LoginViewModelFactory(
    private val useCase: LoginUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

