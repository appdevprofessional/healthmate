package com.nitesh.healthmate.bookhospitalappointment.usecase

import com.nitesh.healthmate.bookhospitalappointment.repository.BookHospitalAppointmentRepository

class BookHospitalAppointmentUseCase(
    private val repository: BookHospitalAppointmentRepository
) {

    fun bookAppointment(date: String, time: String): Boolean {
        return repository.bookAppointment(date, time)
    }
}

