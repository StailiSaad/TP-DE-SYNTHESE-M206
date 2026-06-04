package com.example.pharmaciegarde.ui.pharmacies

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pharmaciegarde.data.local.PharmacyDao
import com.example.pharmaciegarde.data.remote.PharmacyApi
import com.example.pharmaciegarde.data.repository.PharmacyRepository
import com.example.pharmaciegarde.model.Pharmacy
import com.example.pharmaciegarde.utils.NetworkUtils
import com.example.pharmaciegarde.data.repository.DataResult
import kotlinx.coroutines.launch

class PharmaciesViewModel : ViewModel() {

    private val _pharmacies = MutableLiveData<List<Pharmacy>>()
    val pharmacies: LiveData<List<Pharmacy>> = _pharmacies

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isOnline = MutableLiveData(true)
    val isOnline: LiveData<Boolean> = _isOnline

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private var repository: PharmacyRepository? = null

    fun initialize(api: PharmacyApi, dao: PharmacyDao, networkUtils: NetworkUtils) {
        if (repository == null) {
            repository = PharmacyRepository(api, dao, networkUtils)
        }
    }

    fun loadPharmacies() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository?.getPharmacies()) {
                is DataResult.Success -> {
                    _pharmacies.value = result.data
                    _isOnline.value = result.isOnline
                }
                is DataResult.Error -> {
                    _errorMessage.value = result.message
                    _pharmacies.value = emptyList()
                }
                null -> {
                    _errorMessage.value = "Erreur inattendue"
                }
            }
            _isLoading.value = false
        }
    }

    fun refresh() {
        loadPharmacies()
    }
}
