package com.nitesh.healthmate.customerlist.userinterface

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.faishion.vaama.orders.adapter.CasesListAdapter
import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.HospitalLandingActivity
import com.nitesh.healthmate.customerlist.viewmodel.CasesListViewModel
import com.nitesh.healthmate.customerlist.viewmodel.CasesListViewModelFactory
import com.nitesh.healthmate.databinding.FragmentCustomerListBinding
import com.nitesh.healthmate.core.model.Cases
import com.nitesh.healthmate.customerlist.model.DiagnosisSeverity

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CasesListFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class CasesListFragment : Fragment(), CasesListAdapter.CustomerListSelectClickListner {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var binding: FragmentCustomerListBinding

    private lateinit var viewModel: CasesListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        val factory = CasesListViewModelFactory(FirebaseFirestore.getInstance())
        viewModel = ViewModelProvider(this, factory).get(CasesListViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCustomerListBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if(activity is HospitalLandingActivity){
            (activity as HospitalLandingActivity).title = "Patients"
        }

        val customerListAdapter = CasesListAdapter(context, arrayListOf(), this)
        binding.customerRv.adapter = customerListAdapter
        binding.customerRv.layoutManager = LinearLayoutManager(context)

        viewModel.customers.observe(viewLifecycleOwner) { customersList: ArrayList<Cases> ->
            customerListAdapter.updateOrderList(customersList)
        }

        val serverityRadioGroup = binding.severityFilterRg
        serverityRadioGroup.setOnCheckedChangeListener { _, i ->
            when (i) {
                R.id.low_severity -> viewModel.loadCustomers(DiagnosisSeverity.LOW.code)
                R.id.medium_severity -> viewModel.loadCustomers(DiagnosisSeverity.MEDIUM.code)
                R.id.high_severity -> viewModel.loadCustomers(DiagnosisSeverity.HIGH.code)
                else -> viewModel.loadCustomers()
            }
        }

        viewModel.loadCustomers()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment CustomerListFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            CasesListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    fun showCusotmerDetails(context: Context, customer: Cases) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_remedy_details, null)

        val title = dialogView.findViewById<TextView>(R.id.tvTitle)
        val category = dialogView.findViewById<TextView>(R.id.tvCategory)

        title.text = customer.diagnosis
        category.text = when (customer.diagnosisSeverityCode?.toInt()) {
            1 -> "Normal Case"
            2 -> "Moderate Condition"
            3 -> "Emergency Case"
            else -> "Medical Case"
        }

        val webView = dialogView.findViewById<WebView>(R.id.webViewDescription)
        val btnClose = dialogView.findViewById<Button>(R.id.btnClose)


        webView.settings.javaScriptEnabled = false

        webView.loadDataWithBaseURL(
            null,
            buildHtml(customer),
            "text/html",
            "UTF-8",
            null
        )

        val alertDialog = AlertDialog.Builder(context, R.style.CustomAlertDialog)
            .setView(dialogView)
            .create()

        alertDialog.show()
        val window = alertDialog.window
        val params = window?.attributes
        val displayMetrics = resources.displayMetrics
        params?.width = (displayMetrics.widthPixels * 0.95).toInt()
        params?.height = (displayMetrics.heightPixels * 0.75).toInt()
        window?.attributes = params

        btnClose.setOnClickListener { alertDialog.dismiss() }
    }

    fun buildHtml(customer: Cases): String {
        return """
        <html>
        <body style="font-family:sans-serif; padding:8px;">

        <h3>Patient Details</h3>
        <p>
        <b>Name:</b> ${customer.name}<br>
        <b>Age:</b> ${customer.age}<br>
        <b>Address:</b> ${customer.address}<br>
        <b>Phone:</b> ${customer.phone}
        </p>

        <h3>Diagnosis Summary</h3>
        <p>${customer.treatmentSummary?.replace("\n","<br>")}</p>

        <h3>Care Instructions</h3>
        <ul>
            <li>Follow prescribed medication strictly</li>
            <li>Monitor symptoms regularly</li>
            <li>Consult doctor if condition worsens</li>
        </ul>

        <p><i>Note: This report is system generated for quick medical reference.</i></p>

        </body>
        </html>
    """.trimIndent()
    }

    override fun onCustomerSelect(customer: Cases) {
        context?.let { showCusotmerDetails(it, customer) }
    }
}

