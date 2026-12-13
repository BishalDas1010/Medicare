package com.example.madicare.Data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StartupPreferencesHelper @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("startup_session_prefs", Context.MODE_PRIVATE)

    var isOnboardingDone: Boolean
        get() = prefs.getBoolean("is_onboarding_done", false)
        set(value) = prefs.edit { putBoolean("is_onboarding_done", value) }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit { putBoolean("is_logged_in", value) }

    var isGuest: Boolean
        get() = prefs.getBoolean("is_guest", false)
        set(value) = prefs.edit { putBoolean("is_guest", value) }

    var isPermissionHandled: Boolean
        get() = prefs.getBoolean("is_permission_handled", false)
        set(value) = prefs.edit { putBoolean("is_permission_handled", value) }

    var isProfileSetupDone: Boolean
        get() = prefs.getBoolean("is_profile_setup_done", false)
        set(value) = prefs.edit { putBoolean("is_profile_setup_done", value) }

    var pendingEmail: String
        get() = prefs.getString("pending_email", "") ?: ""
        set(value) = prefs.edit { putString("pending_email", value) }

    fun resetAll() {
        prefs.edit { clear() }
    }
}
