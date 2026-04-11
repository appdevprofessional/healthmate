package com.nitesh.healthmate.ambulencelist.usecase

import com.nitesh.healthmate.ambulencelist.repository.AmbulenceListRepository

class AmbulenceListUseCase(
    private val repository: AmbulenceListRepository
) {

    fun getAmbulances(): List<String> {
        return repository.getAmbulances()
    }
}

