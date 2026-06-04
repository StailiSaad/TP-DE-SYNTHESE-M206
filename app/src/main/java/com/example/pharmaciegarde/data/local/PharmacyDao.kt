package com.example.pharmaciegarde.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PharmacyDao {
    @Query("SELECT * FROM pharmacies ORDER BY id ASC")
    suspend fun getAllPharmacies(): List<PharmacyEntity>

    @Query("SELECT * FROM pharmacies WHERE id = :id")
    suspend fun getPharmacyById(id: Int): PharmacyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pharmacies: List<PharmacyEntity>)

    @Query("DELETE FROM pharmacies")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM pharmacies")
    suspend fun getCount(): Int
}
