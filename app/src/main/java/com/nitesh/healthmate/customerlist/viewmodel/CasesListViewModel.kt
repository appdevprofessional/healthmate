package com.nitesh.healthmate.customerlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.customerlist.usecase.CaseListUseCase
import com.nitesh.healthmate.core.model.Cases
import com.nitesh.healthmate.customerlist.repository.CaseListRepository

class CasesListViewModel(
    private val firebaseFirestore: FirebaseFirestore
) : ViewModel() {

    private val _customers = MutableLiveData<ArrayList<Cases>>()
    val customers: LiveData<ArrayList<Cases>> get() = _customers

    fun loadCustomers(severity: Int? = 0) {
        CaseListUseCase(CaseListRepository(firebaseFirestore, object : Callback {
            override fun onDataReceived(data: ArrayList<Cases>) {
                _customers.value = data
            }
        })).getCases(severity)
    }

    interface Callback {
        fun onDataReceived(data: ArrayList<Cases>)
    }
}

