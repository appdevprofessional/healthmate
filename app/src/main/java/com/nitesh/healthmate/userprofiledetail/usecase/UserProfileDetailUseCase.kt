package com.nitesh.healthmate.userprofiledetail.usecase

import com.nitesh.healthmate.userprofiledetail.repository.UserProfileDetailRepository

class UserProfileDetailUseCase(
    private val repository: UserProfileDetailRepository
) {

    fun getUserProfile(): String {
        return repository.getUserProfile()
    }
}

