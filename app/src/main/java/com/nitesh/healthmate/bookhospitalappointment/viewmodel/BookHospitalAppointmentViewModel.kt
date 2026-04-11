package com.nitesh.healthmate.bookhospitalappointment.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.bookhospitalappointment.usecase.BookHospitalAppointmentUseCase

class BookHospitalAppointmentViewModel(
    private val useCase: BookHospitalAppointmentUseCase
) : ViewModel() {

    private val _bookingResult = MutableLiveData<Boolean>()
    val bookingResult: LiveData<Boolean> get() = _bookingResult

    fun bookAppointment(date: String, time: String) {
        _bookingResult.value = useCase.bookAppointment(date, time)
    }
}

