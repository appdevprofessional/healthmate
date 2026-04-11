package com.nitesh.healthmate.customerlist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.customerlist.usecase.CaseListUseCase

class CasesListViewModelFactory(
    private val firebaseFirestore: FirebaseFirestore
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CasesListViewModel::class.java)) {
            return CasesListViewModel(firebaseFirestore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

