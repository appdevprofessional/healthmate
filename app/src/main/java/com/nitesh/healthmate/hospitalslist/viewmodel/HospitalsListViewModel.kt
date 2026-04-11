package com.nitesh.healthmate.hospitalslist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.hospitalslist.usecase.HospitalsListUseCase
import com.nitesh.healthmate.hospitalslist.model.Hospital

class HospitalsListViewModel(
    private val useCase: HospitalsListUseCase
) : ViewModel() {

    private val _hospitals = MutableLiveData<List<Hospital>>()
    val hospitals: LiveData<List<Hospital>> get() = _hospitals

    fun loadHospitals() {
        _hospitals.value = useCase.getHospitals()
    }
}

