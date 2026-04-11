package com.nitesh.healthmate.requestlist.repository

import android.util.Log // Import Log for logging purposes
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.core.model.AlertRequest
import com.nitesh.healthmate.core.model.AlertStatus
import com.nitesh.healthmate.requestlist.viewmodel.RequestListViewModel

class RequestListRepository(
    private val firestore: FirebaseFirestore,
    private val callback: RequestListViewModel.Callback
) {

    companion object {
        private const val TAG = "RequestListRepository" // Tag for logging

        // Firestore collection
        const val COLLECTION_ALERT_REQUESTS = "alertrequest"

        // Document field keys
        const val FIELD_ALERT_ID            = "alertId"
        const val FIELD_PATIENT_ID          = "customerId"
        const val FIELD_PATIENT_NAME        = "patientName"
        const val FIELD_AGE                 = "age"
        const val FIELD_SEVERITY_LEVEL      = "severity"
        const val FIELD_EMERGENCY_TYPE      = "incidentType"
        const val FIELD_DIAGNOSIS           = "condition"
        const val FIELD_DESCRIPTION         = "description"
        const val FIELD_SYMPTOMS            = "symptoms"
        const val FIELD_LATITUDE            = "latitude"
        const val FIELD_LONGITUDE           = "longitude"
        const val FIELD_ADDRESS             = "location"
        const val FIELD_CONTACT_NUMBER      = "primaryContact"
        const val FIELD_ALTERNATE_CONTACT   = "secondaryContact"
        const val FIELD_REQUESTED_HOSPITAL  = "requestedHospitalId"
        const val FIELD_ASSIGNED_HOSPITAL   = "assignedHospitalId"
        const val FIELD_ASSIGNED_DOCTOR     = "assignedDoctorId"
        const val FIELD_ASSIGNED_AMBULANCE  = "ambulanceId"
        const val FIELD_STATUS              = "status"
        const val FIELD_CREATED_AT          = "createdAt"
        const val FIELD_ACCEPTED_AT         = "acceptedAt"
        const val FIELD_COMPLETED_AT        = "completedAt"
        const val FIELD_REQUIRES_AMBULANCE  = "requiresAmbulance"
        const val FIELD_REQUIRES_ICU        = "requiresICU"
        const val FIELD_ATTACHMENTS         = "attachments"

        // Default / fallback values
        const val DEFAULT_ALERT_ID          = ""
        const val DEFAULT_SEVERITY_LEVEL    = 1L
        const val DEFAULT_LATITUDE          = 0.0
        const val DEFAULT_LONGITUDE         = 0.0
        const val DEFAULT_CREATED_AT        = 0L
        const val DEFAULT_STATUS            = "PENDING"

        // Severity levels
        const val SEVERITY_EMERGENCY        = 3
        const val SEVERITY_URGENT           = 2
        const val SEVERITY_NORMAL           = 1

        // Severity labels
        const val LABEL_EMERGENCY           = "EMERGENCY"
        const val LABEL_URGENT              = "URGENT"
        const val LABEL_NORMAL              = "NORMAL"

        // UI formatting
        const val DATE_FORMAT_TIME          = "hh:mm a"
        const val AGE_SUFFIX                = " years"

        // Navigation / Bundle keys
        const val BUNDLE_KEY_ALERT          = "ALERT_KEY"
        const val NAV_ACTION_REQUEST_DETAIL = "action_request_details"
    }

    fun getAlertRequests() {
        val list = arrayListOf<AlertRequest>()

        firestore.collection(COLLECTION_ALERT_REQUESTS)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->

                    list.add(
                        AlertRequest(
                            alertId           = (doc.get(FIELD_ALERT_ID) ?: DEFAULT_ALERT_ID) as String,
                            patientId         = doc.get(FIELD_PATIENT_ID) as? String,
                            patientName       = doc.get(FIELD_PATIENT_NAME) as? String,
                            age               = (doc.get(FIELD_AGE) as? Long)?.toInt(),

                            severityLevel     = ((doc.get(FIELD_SEVERITY_LEVEL) as? Long) ?: DEFAULT_SEVERITY_LEVEL).toInt(),
                            emergencyType     = doc.get(FIELD_EMERGENCY_TYPE) as? String,
                            diagnosis         = doc.get(FIELD_DIAGNOSIS) as? String,

                            description       = doc.get(FIELD_DESCRIPTION) as? String,
                            symptoms          = (doc.get(FIELD_SYMPTOMS) as? List<*>)?.filterIsInstance<String>(),

                            latitude          = (doc.get(FIELD_LATITUDE) as? Double) ?: DEFAULT_LATITUDE,
                            longitude         = (doc.get(FIELD_LONGITUDE) as? Double) ?: DEFAULT_LONGITUDE,
                            address           = doc.get(FIELD_ADDRESS) as? String,

                            contactNumber     = doc.get(FIELD_CONTACT_NUMBER) as? String,
                            alternateContact  = doc.get(FIELD_ALTERNATE_CONTACT) as? String,

                            requestedHospitalId = doc.get(FIELD_REQUESTED_HOSPITAL) as? String,
                            assignedHospitalId  = doc.get(FIELD_ASSIGNED_HOSPITAL) as? String,

                            assignedDoctorId    = doc.get(FIELD_ASSIGNED_DOCTOR) as? String,
                            assignedAmbulanceId = doc.get(FIELD_ASSIGNED_AMBULANCE) as? String,

                            status = try {
                                AlertStatus.valueOf((doc.get(FIELD_STATUS) as? String) ?: DEFAULT_STATUS)
                            } catch (e: IllegalArgumentException) {
                                AlertStatus.PENDING
                            },
                            createdAt    = (doc.get(FIELD_CREATED_AT) as? Long) ?: DEFAULT_CREATED_AT,
                            acceptedAt   = doc.get(FIELD_ACCEPTED_AT) as? Long,
                            completedAt  = doc.get(FIELD_COMPLETED_AT) as? Long,

                            requiresAmbulance = (doc.get(FIELD_REQUIRES_AMBULANCE) as? Boolean) ?: false,
                            requiresICU       = (doc.get(FIELD_REQUIRES_ICU) as? Boolean) ?: false,

                            attachments = (doc.get(FIELD_ATTACHMENTS) as? List<*>)?.filterIsInstance<String>()
                        )
                    )
                }
                callback.onDataReceived(list)
            }
            .addOnFailureListener { exception ->
                Log.e(TAG, "Error getting alert requests: $exception")
            }
    }
}
