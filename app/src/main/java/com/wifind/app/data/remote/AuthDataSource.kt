package com.wifind.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/** Anonymous auth — no login required (Spec §4 Scope). */
class AuthDataSource(private val auth: FirebaseAuth) {
    suspend fun ensureSignedIn(): String {
        if (auth.currentUser == null) auth.signInAnonymously().await()
        return auth.currentUser?.uid.orEmpty()
    }
}
