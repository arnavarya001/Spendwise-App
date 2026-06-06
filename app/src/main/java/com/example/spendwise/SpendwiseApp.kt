package com.example.spendwise

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class SpendwiseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("SpendwiseApp", "Application onCreate started")
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                Log.d("SpendwiseApp", "Initializing Firebase with dummy options")
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyDummyKey-1234567890")
                    .setApplicationId("1:1234567890:android:abcdef123456")
                    .setProjectId("spendwise-dummy")
                    .build()
                FirebaseApp.initializeApp(this, options)
                Log.d("SpendwiseApp", "Firebase initialized successfully")
            } else {
                Log.d("SpendwiseApp", "Firebase already initialized")
            }
        } catch (e: Exception) {
            Log.e("SpendwiseApp", "Firebase initialization failed", e)
        }
    }
}
