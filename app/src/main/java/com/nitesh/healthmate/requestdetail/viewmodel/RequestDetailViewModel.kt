package com.nitesh.healthmate.requestdetail.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.core.model.AlertRequest
import com.nitesh.healthmate.requestdetail.usecase.RequestDetailUseCase

class RequestDetailViewModel(
    private val useCase: RequestDetailUseCase
) : ViewModel() {

    private val _alertRequest = MutableLiveData<AlertRequest?>()
    val alertRequest: LiveData<AlertRequest?> get() = _alertRequest

    fun loadAlertRequest(alertRequest: AlertRequest?) {
        _alertRequest.value = useCase.getAlertRequest(alertRequest)
    }
}

