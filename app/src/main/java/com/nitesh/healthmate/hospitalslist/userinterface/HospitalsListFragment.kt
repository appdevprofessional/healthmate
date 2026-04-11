package com.nitesh.healthmate.hospitalslist.userinterface

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.Navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.faishion.vaama.orders.adapter.HospitalListAdapter
import com.faishion.vaama.orders.adapter.HospitalListAdapter.HospitalSelectClickListner
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LandingActivity
import com.nitesh.healthmate.databinding.FragmentHospitalsListBinding
import com.nitesh.healthmate.hospitalslist.repository.HospitalsListRepository
import com.nitesh.healthmate.hospitalslist.usecase.HospitalsListUseCase
import com.nitesh.healthmate.hospitalslist.viewmodel.HospitalsListViewModel
import com.nitesh.healthmate.hospitalslist.viewmodel.HospitalsListViewModelFactory
import com.nitesh.healthmate.hospitalslist.model.Hospital

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HospitalsListFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HospitalsListFragment : Fragment(), HospitalSelectClickListner {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var binding: FragmentHospitalsListBinding

    private lateinit var viewModel: HospitalsListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        val repository = HospitalsListRepository()
        val useCase = HospitalsListUseCase(repository)
        val factory = HospitalsListViewModelFactory(useCase)
        viewModel = ViewModelProvider(this, factory).get(HospitalsListViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentHospitalsListBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as LandingActivity).setTitle("Hospitals")

        viewModel.hospitals.observe(viewLifecycleOwner) { hospitalsList: List<Hospital> ->
            val hospitalListAdapter = HospitalListAdapter(context, ArrayList<Hospital>(hospitalsList), this)
            binding.hospitalRv.adapter = hospitalListAdapter
            binding.hospitalRv.layoutManager = LinearLayoutManager(context)
        }

        viewModel.loadHospitals()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HospitalsListFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HospitalsListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onHospitalSelect(hospital: Hospital) {
       view?.let { findNavController(it).navigate(R.id.action_book_appointment) }
    }
}

