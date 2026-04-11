package com.nitesh.healthmate.requestlist.usecase

import com.nitesh.healthmate.requestlist.repository.RequestListRepository

class RequestListUseCase(
    private val repository: RequestListRepository
) {

    fun getAlertRequests() {
        repository.getAlertRequests()
    }
}

