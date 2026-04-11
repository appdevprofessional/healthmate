package com.nitesh.healthmate.requestdetail.usecase

import com.nitesh.healthmate.core.model.AlertRequest
import com.nitesh.healthmate.requestdetail.repository.RequestDetailRepository

class RequestDetailUseCase(
    private val repository: RequestDetailRepository
) {

    fun getAlertRequest(alertRequest: AlertRequest?): AlertRequest? {
        return repository.getAlertRequest(alertRequest)
    }
}

