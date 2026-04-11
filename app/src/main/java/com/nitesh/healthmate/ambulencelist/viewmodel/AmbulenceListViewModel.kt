package com.nitesh.healthmate.ambulencelist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.ambulencelist.usecase.AmbulenceListUseCase

class AmbulenceListViewModel(
    private val useCase: AmbulenceListUseCase
) : ViewModel() {

    private val _ambulances = MutableLiveData<List<String>>()
    val ambulances: LiveData<List<String>> get() = _ambulances

    fun loadAmbulances() {
        _ambulances.value = useCase.getAmbulances()
    }
}

