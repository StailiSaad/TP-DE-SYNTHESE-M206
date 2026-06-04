package com.example.pharmaciegarde.data.repository

import com.example.pharmaciegarde.data.local.PharmacyDao
import com.example.pharmaciegarde.data.local.PharmacyEntity
import com.example.pharmaciegarde.data.remote.PharmacyApi
import com.example.pharmaciegarde.model.Pharmacy
import com.example.pharmaciegarde.utils.NetworkUtils

class PharmacyRepository(
    private val pharmacyApi: PharmacyApi,
    private val pharmacyDao: PharmacyDao,
    private val networkUtils: NetworkUtils
) {

    suspend fun getPharmacies(): DataResult<List<Pharmacy>> {
        return if (networkUtils.isNetworkAvailable()) {
            try {
                val remoteData = pharmacyApi.getPharmacies()
                val entities = remoteData.map { it.toEntity() }
                pharmacyDao.deleteAll()
                pharmacyDao.insertAll(entities)
                DataResult.Success(remoteData, isOnline = true)
            } catch (e: Exception) {
                try {
                    val localData = pharmacyDao.getAllPharmacies()
                    if (localData.isNotEmpty()) {
                        DataResult.Success(localData.map { it.toModel() }, isOnline = false)
                    } else {
                        DataResult.Error(
                            message = "Erreur réseau et aucune donnée en cache.",
                            exception = e
                        )
                    }
                } catch (dbException: Exception) {
                    DataResult.Error(
                        message = "Erreur réseau: ${e.localizedMessage}",
                        exception = e
                    )
                }
            }
        } else {
            try {
                val localData = pharmacyDao.getAllPharmacies()
                if (localData.isNotEmpty()) {
                    DataResult.Success(localData.map { it.toModel() }, isOnline = false)
                } else {
                    DataResult.Error(message = "Aucune donnée disponible hors ligne.")
                }
            } catch (e: Exception) {
                DataResult.Error(message = "Erreur de lecture du cache: ${e.localizedMessage}", exception = e)
            }
        }
    }

    suspend fun getPharmacyById(id: Int): DataResult<Pharmacy> {
        return if (networkUtils.isNetworkAvailable()) {
            try {
                val pharmacies = pharmacyApi.getPharmacies()
                val pharmacy = pharmacies.find { it.id == id }
                if (pharmacy != null) {
                    val entity = pharmacy.toEntity()
                    pharmacyDao.insertAll(listOf(entity))
                    DataResult.Success(pharmacy, isOnline = true)
                } else {
                    DataResult.Error(message = "Pharmacie non trouvée")
                }
            } catch (e: Exception) {
                getLocalPharmacyById(id)
            }
        } else {
            getLocalPharmacyById(id)
        }
    }

    private suspend fun getLocalPharmacyById(id: Int): DataResult<Pharmacy> {
        return try {
            val entity = pharmacyDao.getPharmacyById(id)
            if (entity != null) {
                DataResult.Success(entity.toModel(), isOnline = false)
            } else {
                DataResult.Error(message = "Pharmacie non trouvée en cache.")
            }
        } catch (e: Exception) {
            DataResult.Error(message = "Erreur: ${e.localizedMessage}", exception = e)
        }
    }

    private fun Pharmacy.toEntity() = PharmacyEntity(id = id, name = name, address = address, phone = phone)
    private fun PharmacyEntity.toModel() = Pharmacy(id = id, name = name, address = address, phone = phone)
}

sealed class DataResult<out T> {
    data class Success<T>(val data: T, val isOnline: Boolean) : DataResult<T>()
    data class Error(val message: String, val exception: Throwable? = null) : DataResult<Nothing>()
}
