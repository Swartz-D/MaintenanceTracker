package com.example.maintenancetracker

import android.app.Application

class MaintenanceApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
}
