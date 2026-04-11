package com.nitesh.healthmate.core.model

data class Cases(val caseId: String? = null,
                 val customerId: String? = null,
                 val name: String? = null,
                 val address: String,
                 val diagnosis: String? = null,
                 val email: String? = null,
                 val phone: String? = null,
                 val age: Long,
                 val diagnosisSeverityCode: Int? = 1,
                 val treatmentSummary: String? = null
)

