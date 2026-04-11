package com.nitesh.healthmate.sosalert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase

/**
 * Factory for creating [SOSAlertViewModel] with its required [SOSAlertUseCase] dependency.
 *
 * Required because [SOSAlertViewModel] takes a constructor parameter and cannot be
 * instantiated by the default [ViewModelProvider] factory.
 */
class SOSAlertViewModelFactory(
    private val useCase: SOSAlertUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SOSAlertViewModel::class.java)) {
            return SOSAlertViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
