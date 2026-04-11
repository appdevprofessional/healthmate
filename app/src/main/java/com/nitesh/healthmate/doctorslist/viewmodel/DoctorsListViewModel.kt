package com.nitesh.healthmate.doctorslist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.doctorslist.usecase.DoctorsListUseCase

class DoctorsListViewModel(
    private val useCase: DoctorsListUseCase
) : ViewModel() {

    private val _doctors = MutableLiveData<List<String>>()
    val doctors: LiveData<List<String>> get() = _doctors

    fun loadDoctors() {
        _doctors.value = useCase.getDoctors()
    }
}

