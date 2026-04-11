package com.nitesh.healthmate.customerlist.usecase

import com.nitesh.healthmate.customerlist.repository.CaseListRepository
import com.nitesh.healthmate.core.model.Cases

class CaseListUseCase(
    private val repository: CaseListRepository
) {

    fun getCases(severity: Int? = 0) {
         repository.getCases(severity)
    }
}

