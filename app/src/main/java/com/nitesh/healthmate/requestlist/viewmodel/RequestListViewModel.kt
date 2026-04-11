package com.nitesh.healthmate.requestlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.core.model.AlertRequest
import com.nitesh.healthmate.requestlist.repository.RequestListRepository
import com.nitesh.healthmate.requestlist.usecase.RequestListUseCase

class RequestListViewModel(
    private val firebaseFirestore: FirebaseFirestore
) : ViewModel() {

    private val _alertRequests = MutableLiveData<ArrayList<AlertRequest>>()
    val alertRequests: LiveData<ArrayList<AlertRequest>> get() = _alertRequests

    fun loadAlertRequests() {
        RequestListUseCase(
            RequestListRepository(
                firebaseFirestore,
                object : Callback {
                    override fun onDataReceived(data: ArrayList<AlertRequest>) {
                        _alertRequests.value = data
                    }
                }
            )
        ).getAlertRequests()
    }

    interface Callback {
        fun onDataReceived(data: ArrayList<AlertRequest>)
    }
}

