package com.nitesh.healthmate.ambulencelist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.ambulencelist.usecase.AmbulenceListUseCase

class AmbulenceListViewModelFactory(
    private val useCase: AmbulenceListUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AmbulenceListViewModel::class.java)) {
            return AmbulenceListViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

