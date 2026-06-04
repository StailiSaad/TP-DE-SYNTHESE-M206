package com.example.pharmaciegarde.ui.pharmacies

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pharmaciegarde.PharmacieGardeApplication
import com.example.pharmaciegarde.databinding.ActivityPharmaciesBinding
import com.example.pharmaciegarde.model.Pharmacy
import com.example.pharmaciegarde.ui.adapter.PharmacyAdapter
import com.example.pharmaciegarde.ui.login.LoginActivity
import com.example.pharmaciegarde.utils.NetworkUtils
import com.example.pharmaciegarde.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

class PharmaciesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPharmaciesBinding
    private lateinit var viewModel: PharmaciesViewModel
    private lateinit var adapter: PharmacyAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPharmaciesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        viewModel = ViewModelProvider(this)[PharmaciesViewModel::class.java]

        val app = application as PharmacieGardeApplication
        viewModel.initialize(
            api = com.example.pharmaciegarde.data.remote.RetrofitClient.pharmacyApi,
            dao = app.database.pharmacyDao(),
            networkUtils = NetworkUtils(this)
        )

        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        observeViewModel()

        viewModel.loadPharmacies()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = ""
        binding.tvToolbarTitle.text = getString(com.example.pharmaciegarde.R.string.pharmacies_title)
        binding.btnLogout.setOnClickListener { showLogoutDialog() }
    }

    private fun setupRecyclerView() {
        adapter = PharmacyAdapter { pharmacy -> openDetail(pharmacy) }
        binding.rvPharmacies.layoutManager = LinearLayoutManager(this)
        binding.rvPharmacies.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
        binding.swipeRefresh.setColorSchemeColors(
            getColor(com.example.pharmaciegarde.R.color.primary),
            getColor(com.example.pharmaciegarde.R.color.secondary)
        )
    }

    private fun observeViewModel() {
        viewModel.pharmacies.observe(this) { list ->
            adapter.submitList(list)
            val isEmpty = list.isEmpty()
            binding.emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.ivEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            if (!loading) {
                binding.swipeRefresh.isRefreshing = false
            }
        }

        viewModel.isOnline.observe(this) { online ->
            binding.bannerOffline.visibility = if (online) View.GONE else View.VISIBLE
            binding.tvBannerOffline.text = if (online) "" else getString(com.example.pharmaciegarde.R.string.offline_mode)
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG)
                    .setAction(getString(com.example.pharmaciegarde.R.string.retry)) {
                        viewModel.refresh()
                    }
                    .show()
            }
        }
    }

    private fun openDetail(pharmacy: Pharmacy) {
        val intent = Intent(this, PharmacyDetailActivity::class.java)
        intent.putExtra("pharmacy_id", pharmacy.id)
        intent.putExtra("pharmacy_name", pharmacy.name)
        intent.putExtra("pharmacy_address", pharmacy.address)
        intent.putExtra("pharmacy_phone", pharmacy.phone)
        startActivity(intent)
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Déconnexion")
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setPositiveButton("Oui") { _, _ ->
                sessionManager.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Non", null)
            .show()
    }
}
