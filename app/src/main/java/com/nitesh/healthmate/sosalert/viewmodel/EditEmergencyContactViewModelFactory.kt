package com.nitesh.healthmate.sosalert.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.sosalert.repository.PatientRepository

/**
 * Factory for creating [EditEmergencyContactViewModel] with its required
 * [Application] and [PatientRepository] dependencies.
 */
class EditEmergencyContactViewModelFactory(
    private val application: Application,
    private val patientRepository: PatientRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditEmergencyContactViewModel::class.java)) {
            return EditEmergencyContactViewModel(application, patientRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

