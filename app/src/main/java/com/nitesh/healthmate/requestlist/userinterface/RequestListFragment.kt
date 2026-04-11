package com.nitesh.healthmate.requestlist.userinterface

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.Navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.HospitalLandingActivity
import com.nitesh.healthmate.databinding.FragmentRequestListBinding
import com.nitesh.healthmate.requestlist.adapter.RequestListAdapter
import com.nitesh.healthmate.core.model.AlertRequest
import com.nitesh.healthmate.requestlist.repository.RequestListRepository
import com.nitesh.healthmate.requestlist.viewmodel.RequestListViewModel
import com.nitesh.healthmate.requestlist.viewmodel.RequestListViewModelFactory

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [RequestListFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class RequestListFragment : Fragment(), RequestListAdapter.RequestListSelectClickListner {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var binding: FragmentRequestListBinding

    private lateinit var viewModel: RequestListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        val factory = RequestListViewModelFactory(FirebaseFirestore.getInstance())
        viewModel = ViewModelProvider(this, factory).get(RequestListViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRequestListBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if(activity is HospitalLandingActivity){
            (activity as HospitalLandingActivity).title = "Emergency Requests"
        }

        viewModel.alertRequests.observe(viewLifecycleOwner) { alertRequestList: ArrayList<AlertRequest> ->
            val requestListAdapter = RequestListAdapter(context, alertRequestList, this)
            binding.requestRv.adapter = requestListAdapter
            binding.requestRv.layoutManager = LinearLayoutManager(context)
        }

        viewModel.loadAlertRequests()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ProgressCaseListFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            RequestListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onRequestSelected(alert: AlertRequest) {
        val bundle = Bundle()
        bundle.putParcelable(RequestListRepository.BUNDLE_KEY_ALERT, alert)
        view?.let { findNavController(it).navigate(R.id.action_request_details, bundle) }
    }
}

