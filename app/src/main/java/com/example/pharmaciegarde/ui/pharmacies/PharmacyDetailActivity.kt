package com.example.pharmaciegarde.ui.pharmacies

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.pharmaciegarde.PharmacieGardeApplication
import com.example.pharmaciegarde.databinding.ActivityPharmacyDetailBinding
import com.example.pharmaciegarde.utils.NetworkUtils

class PharmacyDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPharmacyDetailBinding
    private lateinit var viewModel: PharmaciesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPharmacyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[PharmaciesViewModel::class.java]
        val app = application as PharmacieGardeApplication
        viewModel.initialize(
            api = com.example.pharmaciegarde.data.remote.RetrofitClient.pharmacyApi,
            dao = app.database.pharmacyDao(),
            networkUtils = NetworkUtils(this)
        )

        setupToolbar()

        val id = intent.getIntExtra("pharmacy_id", -1)
        val name = intent.getStringExtra("pharmacy_name") ?: ""
        val address = intent.getStringExtra("pharmacy_address") ?: ""
        val phone = intent.getStringExtra("pharmacy_phone") ?: ""

        binding.tvDetailName.text = name
        binding.tvDetailAddress.text = address
        binding.tvDetailPhone.text = phone
        binding.tvDetailId.text = "#$id"

        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = ""
        binding.tvToolbarTitle.text = getString(com.example.pharmaciegarde.R.string.detail_title)
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.isOnline.observe(this) { online ->
            binding.bannerOffline.visibility = if (online) View.GONE else View.VISIBLE
            binding.tvBannerOffline.text = if (online) "" else getString(com.example.pharmaciegarde.R.string.offline_mode)
        }
    }
}
