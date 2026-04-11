package com.nitesh.healthmate.homeremedies.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.homeremedies.usecase.HomeRemediesUseCase
import com.nitesh.healthmate.homeremedies.model.HomeRemedy

class HomeRemediesViewModel(
    private val useCase: HomeRemediesUseCase
) : ViewModel() {

    private val _homeRemedies = MutableLiveData<List<HomeRemedy>>()
    val homeRemedies: LiveData<List<HomeRemedy>> get() = _homeRemedies

    fun loadHomeRemedies() {
        _homeRemedies.value = useCase.getHomeRemedies()
    }
}
