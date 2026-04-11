package com.nitesh.healthmate.homeremedies.usecase

import com.nitesh.healthmate.homeremedies.repository.HomeRemediesRepository
import com.nitesh.healthmate.homeremedies.model.HomeRemedy

class HomeRemediesUseCase(
    private val repository: HomeRemediesRepository
) {

    fun getHomeRemedies(): List<HomeRemedy> {
        return repository.getHomeRemedies()
    }
}
