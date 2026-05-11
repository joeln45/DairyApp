package android.cs.stir.ac.uk.diaryapp.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Thin wrapper over SharedPreferences for the two boolean toggles we expose
 * (daily reminder, biometric lock). Keeps key names in one place.
 */
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var reminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER, value).apply()

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC, value).apply()

    companion object {
        private const val NAME = "diary_settings"
        private const val KEY_REMINDER = "reminder_enabled"
        private const val KEY_BIOMETRIC = "biometric_enabled"
    }
}
