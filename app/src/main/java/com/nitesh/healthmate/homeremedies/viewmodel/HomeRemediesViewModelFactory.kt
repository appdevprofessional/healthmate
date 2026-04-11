package com.nitesh.healthmate.homeremedies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.homeremedies.usecase.HomeRemediesUseCase

class HomeRemediesViewModelFactory(
    private val useCase: HomeRemediesUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeRemediesViewModel::class.java)) {
            return HomeRemediesViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

