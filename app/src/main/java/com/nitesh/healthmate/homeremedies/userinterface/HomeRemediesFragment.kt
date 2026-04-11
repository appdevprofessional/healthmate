package com.nitesh.healthmate.homeremedies.userinterface

import android.content.Context
import android.graphics.Color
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
import com.faishion.vaama.orders.adapter.HomeListRemediesListAdapter
import com.faishion.vaama.orders.adapter.HomeListRemediesListAdapter.HomeRemediesClickListner
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LandingActivity
import com.nitesh.healthmate.databinding.FragmentHomeRemediesBinding
import com.nitesh.healthmate.homeremedies.repository.HomeRemediesRepository
import com.nitesh.healthmate.homeremedies.usecase.HomeRemediesUseCase
import com.nitesh.healthmate.homeremedies.viewmodel.HomeRemediesViewModel
import com.nitesh.healthmate.homeremedies.viewmodel.HomeRemediesViewModelFactory
import com.nitesh.healthmate.homeremedies.model.HomeRemedy

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeRemediesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeRemediesFragment : Fragment(), HomeRemediesClickListner {

    private var param1: String? = null
    private var param2: String? = null
    lateinit var binding: FragmentHomeRemediesBinding

    private lateinit var viewModel: HomeRemediesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        val repository = HomeRemediesRepository()
        val useCase = HomeRemediesUseCase(repository)
        val factory = HomeRemediesViewModelFactory(useCase)
        viewModel = ViewModelProvider(this, factory).get(HomeRemediesViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeRemediesBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as LandingActivity).title = "Home remedies"

        viewModel.homeRemedies.observe(viewLifecycleOwner) { remediesList: List<HomeRemedy> ->
            val adapter = HomeListRemediesListAdapter(context, ArrayList<HomeRemedy>(remediesList), this)
            binding.homeRemediesRv.adapter = adapter
            binding.homeRemediesRv.layoutManager = LinearLayoutManager(context)
        }

        viewModel.loadHomeRemedies()
    }

    fun showRemedyDialog(context: Context, remedy: HomeRemedy) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_remedy_details, null)

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitle)
        val tvCategory = dialogView.findViewById<TextView>(R.id.tvCategory)
        val webView = dialogView.findViewById<WebView>(R.id.webViewDescription)
        val btnClose = dialogView.findViewById<Button>(R.id.btnClose)

        tvTitle.text = remedy.title
        tvCategory.text = remedy.category
        tvCategory.setTextColor(Color.parseColor(remedy.categoryColor))

        webView.settings.javaScriptEnabled = false
        webView.loadDataWithBaseURL(
            null,
            "<style>body{font-size:15px;color:#333333;line-height:1.5;}</style>${remedy.description}",
            "text/html",
            "utf-8",
            null
        )

        val alertDialog = AlertDialog.Builder(context, R.style.CustomAlertDialog)
            .setView(dialogView)
            .create()

        alertDialog.show()

        btnClose.setOnClickListener { alertDialog.dismiss() }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeRemediesFragment.
         */
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeRemediesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onRemediesCLick(remedy: HomeRemedy) {
        context?.let { showRemedyDialog(it, remedy) }
    }
}



