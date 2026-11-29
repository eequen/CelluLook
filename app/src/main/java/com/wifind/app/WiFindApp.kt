package com.wifind.app

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.wifind.app.data.repository.WiFindRepository
import org.osmdroid.config.Configuration
import java.io.File

class WiFindApp : Application() {
    override fun onCreate() {
        super.onCreate()
        setUpMap()
        setUpFirebase()
        WiFindRepository.start(this)
    }

    private fun setUpFirebase() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        if (FirebaseApp.getApps(this).isEmpty()) return
        try {
            FirebaseFirestore.getInstance().firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) {
                auth.signInAnonymously().addOnFailureListener {
                    Log.e("WiFindApp", "Anonymous sign-in failed. Is it enabled in Firebase?", it)
                }
            }
        } catch (e: Exception) {
            Log.e("WiFindApp", "Firebase setup failed", e)
        }
    }

    private fun setUpMap() {
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        config.userAgentValue = packageName
        config.osmdroidBasePath = File(cacheDir, "osmdroid")
        config.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
    }
}