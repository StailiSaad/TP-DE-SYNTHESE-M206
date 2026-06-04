package com.example.pharmaciegarde

import android.app.Application

class PharmacieGardeApplication : Application() {
    val database by lazy { com.example.pharmaciegarde.data.local.PharmacyDatabase.getDatabase(this) }
}
