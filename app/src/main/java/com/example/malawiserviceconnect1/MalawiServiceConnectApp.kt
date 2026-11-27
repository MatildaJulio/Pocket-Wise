package com.example.malawiserviceconnect1

import android.app.Application
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth

class MalawiServiceConnectApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseAuth.getInstance().signOut()
            FirebaseRepository.currentUserProfile = null
        } catch (e: Exception) {}
    }
}
