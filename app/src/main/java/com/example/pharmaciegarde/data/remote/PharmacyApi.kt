package com.example.pharmaciegarde.data.remote

import com.example.pharmaciegarde.model.Pharmacy
import retrofit2.http.GET

interface PharmacyApi {
    @GET("pharmacies")
    suspend fun getPharmacies(): List<Pharmacy>
}
