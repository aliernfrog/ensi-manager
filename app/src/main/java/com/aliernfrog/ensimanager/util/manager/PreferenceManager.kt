package com.aliernfrog.ensimanager.util.manager

import android.content.Context
import com.aliernfrog.ensimanager.defaultReleasesURL
import io.github.aliernfrog.shared.ui.theme.Theme
import io.github.aliernfrog.shared.util.manager.BasePreferenceManager

class PreferenceManager(context: Context) : BasePreferenceManager(
    prefs = context.getSharedPreferences("APP_CONFIG", Context.MODE_PRIVATE)
) {
    // Appearance options
    val theme = intPreference("appTheme", Theme.SYSTEM.ordinal)
    val materialYou = booleanPreference("materialYou", true)
    val pitchBlack = booleanPreference("pitchBlack", false)
    val blur = booleanPreference("blur", false)
    val bottomGradient = booleanPreference("bottomGradient", true)

    // API
    val apiProfiles = stringPreference("apiProfiles", "[]")
    val rememberLastSelectedAPIProfile = booleanPreference("rememberLastSelectedApiProfile", false)
    val defaultAPIProfileIndex = intPreference("defaultApiProfileIndex", -1, experimental = true, includeInDebugInfo = false)

    @Deprecated("This should only be used for migration purposes")
    val legacyAPIURL = stringPreference("apiEndpointsUrl", experimental = true, includeInDebugInfo = false)
    @Deprecated("This should only be used for migration purposes")
    val legacyAPIAuth = stringPreference("apiAuthorization", experimental = true, includeInDebugInfo = false)

    // Security options
    val biometricUnlockEnabled = booleanPreference("biometricUnlockEnabled", false)

    // Technical prefs
    val showMediaOverlayGuide = booleanPreference("showMediaOverlayGuide", true, experimental = true, includeInDebugInfo = false)

    // Experimental (developer) options
    val experimentalOptionsEnabled = booleanPreference("experimentalOptionsEnabled", false)
    val autoCheckUpdates = booleanPreference("autoUpdates", true)
    val encryptionSuggestionDismissed = booleanPreference("encryptionSuggestionDismissed", false, experimental = true, includeInDebugInfo = false)
    val releasesURL = stringPreference("releasesUrl", defaultReleasesURL, experimental = true, includeInDebugInfo = false)
}