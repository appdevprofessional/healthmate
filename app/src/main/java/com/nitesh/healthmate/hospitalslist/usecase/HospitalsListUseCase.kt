package com.nitesh.healthmate.hospitalslist.usecase

import com.nitesh.healthmate.hospitalslist.repository.HospitalsListRepository
import com.nitesh.healthmate.hospitalslist.model.Hospital

class HospitalsListUseCase(
    private val repository: HospitalsListRepository
) {

    fun getHospitals(): List<Hospital> {
        return repository.getHospitals()
    }
}

