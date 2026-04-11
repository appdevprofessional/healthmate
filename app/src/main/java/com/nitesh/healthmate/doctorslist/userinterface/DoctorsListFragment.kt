package com.nitesh.healthmate.doctorslist.userinterface

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.HospitalLandingActivity
import com.nitesh.healthmate.doctorslist.repository.DoctorsListRepository
import com.nitesh.healthmate.doctorslist.usecase.DoctorsListUseCase
import com.nitesh.healthmate.doctorslist.viewmodel.DoctorsListViewModel
import com.nitesh.healthmate.doctorslist.viewmodel.DoctorsListViewModelFactory

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DoctorsListFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DoctorsListFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var viewModel: DoctorsListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        val repository = DoctorsListRepository()
        val useCase = DoctorsListUseCase(repository)
        val factory = DoctorsListViewModelFactory(useCase)
        viewModel = ViewModelProvider(this, factory).get(DoctorsListViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_doctors_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if(activity is HospitalLandingActivity){
            (activity as HospitalLandingActivity).title = "Duty Doctors"
        }

        viewModel.doctors.observe(viewLifecycleOwner) { doctorsList ->
            // TODO: Update UI with doctors list when data is available
        }

        viewModel.loadDoctors()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment DoctorsListFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DoctorsListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}

