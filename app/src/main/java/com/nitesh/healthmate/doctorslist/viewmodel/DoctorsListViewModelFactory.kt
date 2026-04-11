package com.nitesh.healthmate.doctorslist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.doctorslist.usecase.DoctorsListUseCase

class DoctorsListViewModelFactory(
    private val useCase: DoctorsListUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DoctorsListViewModel::class.java)) {
            return DoctorsListViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

