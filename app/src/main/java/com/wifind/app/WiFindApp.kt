package com.wifind.app

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestore
import com.wifind.app.di.AppGraph

/**
 * Day 1: Firebase init — offline persistence ON, anonymous auth at launch.
 * Step 6: AppGraph.init gives the device wrappers (Wi-Fi, cellular,
 * connectivity) their Context before any screen composes.
 */
class WiFindApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
        Firebase.firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        // Anonymous use, no login required (Spec §4 Scope).
        if (Firebase.auth.currentUser == null) {
            Firebase.auth.signInAnonymously()
        }
    }
}
