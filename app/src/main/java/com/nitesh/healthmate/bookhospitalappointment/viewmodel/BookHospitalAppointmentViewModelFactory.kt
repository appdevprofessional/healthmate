package com.nitesh.healthmate.bookhospitalappointment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.bookhospitalappointment.usecase.BookHospitalAppointmentUseCase

class BookHospitalAppointmentViewModelFactory(
    private val useCase: BookHospitalAppointmentUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookHospitalAppointmentViewModel::class.java)) {
            return BookHospitalAppointmentViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

