package com.nitesh.healthmate.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.login.usecase.LoginUseCase
import com.nitesh.healthmate.sosalert.repository.HospitalFcmRepository

/**
 * Factory for creating [LoginViewModel] with its required [LoginUseCase] dependency.
 *
 * Required because [LoginViewModel] takes a constructor parameter and cannot be
 * instantiated by the default [ViewModelProvider] factory.
 */
class LoginViewModelFactory(
    private val useCase: LoginUseCase,
    private val hospitalFcmRepository: HospitalFcmRepository = HospitalFcmRepository()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(useCase, hospitalFcmRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

