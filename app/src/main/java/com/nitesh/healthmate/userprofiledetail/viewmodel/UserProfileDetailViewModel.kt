package com.nitesh.healthmate.userprofiledetail.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.userprofiledetail.usecase.UserProfileDetailUseCase

class UserProfileDetailViewModel(
    private val useCase: UserProfileDetailUseCase
) : ViewModel() {

    private val _userProfile = MutableLiveData<String>()
    val userProfile: LiveData<String> get() = _userProfile

    fun loadUserProfile() {
        _userProfile.value = useCase.getUserProfile()
    }
}

