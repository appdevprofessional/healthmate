package com.nitesh.healthmate.customerlist.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.core.model.Cases
import com.nitesh.healthmate.customerlist.viewmodel.CasesListViewModel
import com.nitesh.healthmate.requestlist.repository.RequestListRepository.Companion.COLLECTION_ALERT_REQUESTS

class CaseListRepository(
    private val firestore: FirebaseFirestore,
    private val callback: CasesListViewModel.Callback,
) {

    fun getCases(severity: Int? = 0) {
        val list = arrayListOf<Cases>()
        firestore.collection(COLLECTION_ALERT_REQUESTS)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->
                    list.add(
                        Cases(
                            caseId = (doc.get("caseId") ?: "12345") as String,
                            customerId = (doc.get("caseId") ?: "12345") as String,
                            name = (doc.get("name") ?: "name") as String,
                            address = (doc.get("address") ?: "address") as String,
                            diagnosis = (doc.get("diagnosis") ?: "diagnosis") as String,
                            email = (doc.get("email") ?: "email") as String,
                            phone = (doc.get("phone") ?: "phone") as String,
                            age = (doc.get("age") ?: 23) as Long,
                            diagnosisSeverityCode = (doc.get("diagnosisSeverityCode") ?: 1) as Int,
                            treatmentSummary = (doc.get("details") ?: "details") as String,
                        )
                    )
                }
              val updateList =   when (severity) {
                    1 -> list.filter { it.diagnosisSeverityCode?.toInt() == 1 } as ArrayList<Cases>
                    2 -> list.filter { it.diagnosisSeverityCode?.toInt() == 2 } as ArrayList<Cases>
                    3 -> list.filter { it.diagnosisSeverityCode?.toInt()== 3 } as ArrayList<Cases>
                    else -> list
                }
                callback.onDataReceived(updateList)
            }
            .addOnFailureListener { exception ->
                Log.e("CaseListRepository", "Error getting alert requests: $exception")
            }
    }
}

