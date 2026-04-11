package com.nitesh.healthmate.hospitalslist.repository

import com.nitesh.healthmate.hospitalslist.model.Hospital

class HospitalsListRepository {

    fun getHospitals(): List<Hospital> {
        return listOf(
            Hospital(hospitalId = "12345", hospitalName = "Apex multi-speciality hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "453434", hospitalName = "Shanti Ved Hospital", contact = "86767676", rating = 4),
            Hospital(hospitalId = "454343", hospitalName = "Kamlesh Tandon Nursing Home", contact = "987656789", rating = 4),
            Hospital(hospitalId = "632355", hospitalName = "Agarwal Eye Care Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "768876", hospitalName = "Pushpanjali Hospital & Research Centre", contact = "987656789", rating = 4),
            Hospital(hospitalId = "878565", hospitalName = "Anand Mangal Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "988967", hospitalName = "AMahajan Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "133435", hospitalName = "Rainbow Global Healthcare Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "657645", hospitalName = "Asopa Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "764544", hospitalName = "Lady Lyall Hospital", contact = "987656789", rating = 4),
            Hospital(hospitalId = "123445", hospitalName = "District Hospital, Agra", contact = "987656789", rating = 4),
            Hospital(hospitalId = "877945", hospitalName = "Mental Hospital, Agra", contact = "987656789", rating = 4),
            Hospital(hospitalId = "654534", hospitalName = "Agra Heart Centre", contact = "987656789", rating = 4),
        )
    }
}

