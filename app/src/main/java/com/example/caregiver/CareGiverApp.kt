package com.example.caregiver

import android.app.Application
import com.google.firebase.FirebaseApp

class CareGiverApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
