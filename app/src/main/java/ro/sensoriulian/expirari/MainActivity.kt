package ro.sensoriulian.expirari

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.core.content.ContextCompat
import ro.sensoriulian.expirari.data.Prefs
import ro.sensoriulian.expirari.ui.AppRoot
import ro.sensoriulian.expirari.ui.LockScreen
import ro.sensoriulian.expirari.ui.MainViewModel
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.ui.theme.ExpirariTheme

class MainActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_RENEW_ID = "renew_id"
        const val EXTRA_OPEN_SETTINGS = "open_settings"
        private const val KEY_UNLOCKED = "unlocked"
        private const val RELOCK_AFTER_MS = 30_000L
    }

    private val vm: MainViewModel by viewModels()
    private var locked by mutableStateOf(false)
    private var backgroundAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        locked = Prefs.biometricEnabled(this) && savedInstanceState?.getBoolean(KEY_UNLOCKED) != true
        handleIntent(intent)

        setContent {
            ExpirariTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(AppColors.BgTop, AppColors.BgBottom)))
                ) {
                    if (locked) {
                        Box(Modifier.safeDrawingPadding()) { LockScreen(onUnlock = ::authenticate) }
                        LaunchedEffect(Unit) { authenticate() }
                    } else {
                        AppRoot(vm)
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_UNLOCKED, !locked)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun onStop() {
        super.onStop()
        backgroundAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        if (Prefs.biometricEnabled(this) && backgroundAt > 0L &&
            SystemClock.elapsedRealtime() - backgroundAt > RELOCK_AFTER_MS
        ) {
            locked = true
        }
    }

    private fun handleIntent(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_RENEW_ID, -1L) ?: -1L
        if (id > 0L) {
            vm.renewRequest.value = id
            intent?.removeExtra(EXTRA_RENEW_ID)
        }
        if (intent?.getBooleanExtra(EXTRA_OPEN_SETTINGS, false) == true) {
            vm.openSettings.value = true
            intent?.removeExtra(EXTRA_OPEN_SETTINGS)
        }
    }

    private fun authenticate() {
        val authenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
        if (BiometricManager.from(this).canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            // Fără amprentă/PIN configurat pe telefon nu blocăm utilizatorul afară.
            locked = false
            return
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    locked = false
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setSubtitle(getString(R.string.lock_subtitle))
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}
