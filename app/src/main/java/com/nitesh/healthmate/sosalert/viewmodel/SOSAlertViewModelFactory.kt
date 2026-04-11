package com.nitesh.healthmate.sosalert.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase

class SOSAlertViewModelFactory(
    private val useCase: SOSAlertUseCase,
    private val appContext: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SOSAlertViewModel::class.java)) {
            return SOSAlertViewModel(useCase, appContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

