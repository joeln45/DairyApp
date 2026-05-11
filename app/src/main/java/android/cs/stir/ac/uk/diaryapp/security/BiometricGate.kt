package android.cs.stir.ac.uk.diaryapp.security

import android.content.Context
import android.cs.stir.ac.uk.diaryapp.R
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Wraps androidx.biometric.BiometricPrompt with two simple entry points:
 *  - canAuthenticate(context) — true if device has biometric or device PIN set up
 *  - prompt(activity, onSuccess, onCancel) — show the system biometric sheet
 *
 * Falls back to device credential (PIN/pattern) on devices without biometric
 * hardware so the lock still works on emulators / older phones.
 */
object BiometricGate {

    private val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun canAuthenticate(context: Context): Boolean {
        val mgr = BiometricManager.from(context)
        return mgr.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun prompt(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onCancel: () -> Unit = {}
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onCancel()
                }
            })

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.biometric_prompt_title))
            .setSubtitle(activity.getString(R.string.biometric_prompt_subtitle))
            .setAllowedAuthenticators(authenticators)
            // setNegativeButtonText is ignored when DEVICE_CREDENTIAL is allowed
            .build()

        prompt.authenticate(info)
    }
}
