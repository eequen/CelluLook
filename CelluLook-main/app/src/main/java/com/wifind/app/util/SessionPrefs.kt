package com.wifind.app.util

import android.content.Context

/**
 * Remembers whether the student chose "Continue as guest" on the landing screen.
 *
 * The app signs in anonymously on every launch, so "has a Firebase user" alone
 * cannot tell us if the student already passed the landing screen. A Google user
 * always has; a guest only has if this flag is saved.
 */
object SessionPrefs {
    private const val FILE = "session"
    private const val KEY_GUEST_CHOSEN = "guest_chosen"

    fun isGuestChosen(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(KEY_GUEST_CHOSEN, false)

    fun setGuestChosen(context: Context, chosen: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_GUEST_CHOSEN, chosen)
            .apply()
    }
}