package com.nitesh.healthmate.userprofiledetail.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.userprofiledetail.usecase.UserProfileDetailUseCase

class UserProfileDetailViewModelFactory(
    private val useCase: UserProfileDetailUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserProfileDetailViewModel::class.java)) {
            return UserProfileDetailViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

