package com.wifind.app

import android.app.Application
import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestore
import com.wifind.app.di.AppGraph
import org.osmdroid.config.Configuration

/**
 * Day 1: Firebase init — offline persistence ON, anonymous auth at launch.
 * Step 6: AppGraph.init gives the device wrappers (Wi-Fi, cellular,
 * connectivity) their Context before any screen composes.
 * Step 8: osmdroid config + contactable user agent before any MapView
 * (OpenStreetMap tile usage policy).
 */
class WiFindApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
        Configuration.getInstance().load(
            this,
            getSharedPreferences("osmdroid", Context.MODE_PRIVATE),
        )
        Configuration.getInstance().userAgentValue = packageName
        Firebase.firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        // Anonymous use, no login required (Spec §4 Scope).
        if (Firebase.auth.currentUser == null) {
            Firebase.auth.signInAnonymously()
        }
    }
}
