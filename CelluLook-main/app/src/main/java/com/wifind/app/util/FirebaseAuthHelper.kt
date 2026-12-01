package com.wifind.app.util

import com.google.firebase.auth.FirebaseAuth

object FirebaseAuthHelper {
    fun currentUid(): String? = FirebaseAuth.getInstance().currentUser?.uid
}