package com.nitesh.healthmate.hospitalslist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.hospitalslist.usecase.HospitalsListUseCase

class HospitalsListViewModelFactory(
    private val useCase: HospitalsListUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HospitalsListViewModel::class.java)) {
            return HospitalsListViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

