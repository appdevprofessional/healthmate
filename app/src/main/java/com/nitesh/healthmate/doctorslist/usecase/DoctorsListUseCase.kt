package com.nitesh.healthmate.doctorslist.usecase

import com.nitesh.healthmate.doctorslist.repository.DoctorsListRepository

class DoctorsListUseCase(
    private val repository: DoctorsListRepository
) {

    fun getDoctors(): List<String> {
        return repository.getDoctors()
    }
}

