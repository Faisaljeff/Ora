package com.ora.health

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.ui.lock.AppLockManager
import com.ora.health.ui.lock.LockScreen
import com.ora.health.ui.log.LogBottomSheet
import com.ora.health.ui.navigation.OraNavGraph
import com.ora.health.ui.navigation.Screen
import com.ora.health.ui.navigation.bottomNavItems
import com.ora.health.ui.theme.OraTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var userPreferencesRepository: UserPreferencesRepository
    @Inject lateinit var appLockManager: AppLockManager

    private lateinit var biometricPrompt: BiometricPrompt

    // Notification permission launcher (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* user has accepted or denied — no further action required here */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setupBiometricPrompt()
        requestNotificationPermissionIfNeeded()

        setContent {
            OraTheme {
                val prefs by userPreferencesRepository.preferences
                    .collectAsStateWithLifecycle(initialValue = null)
                val isLocked by appLockManager.isLocked.collectAsStateWithLifecycle()

                if (isLocked && prefs?.appLockEnabled == true) {
                    LockScreen(onUnlockRequested = ::triggerBiometric)
                    return@OraTheme
                }

                val navController = rememberNavController()
                var showLogSheet by remember { mutableStateOf(false) }

                val startDestination = when {
                    prefs == null -> Screen.Today.route
                    !prefs!!.onboardingDone -> Screen.Onboarding.route
                    else -> Screen.Today.route
                }

                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route
                val showChrome = currentRoute !in setOf(
                    Screen.Onboarding.route,
                    Screen.BackupSync.route
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showChrome) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                bottomNavItems.forEach { item ->
                                    val selected = currentRoute == item.screen.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.screen.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (showChrome) {
                            FloatingActionButton(
                                onClick = { showLogSheet = true },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = MaterialTheme.shapes.large
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Log")
                            }
                        }
                    }
                ) { innerPadding ->
                    OraNavGraph(
                        navController = navController,
                        startDestination = startDestination,
                        onLogOpen = { showLogSheet = true },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                if (showLogSheet) {
                    LogBottomSheet(onDismiss = { showLogSheet = false })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val prefs = userPreferencesRepository.preferences.first()
            appLockManager.onAppForeground(prefs.appLockEnabled)
            if (appLockManager.isLocked.value && prefs.appLockEnabled) {
                triggerBiometric()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        appLockManager.onAppBackground()
    }

    // ── Biometric ─────────────────────────────────────────────────────────────

    private fun setupBiometricPrompt() {
        biometricPrompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    appLockManager.unlock()
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Stay locked; LockScreen's "Unlock" button allows retry
                }
                override fun onAuthenticationFailed() {
                    // System handles retry UI; no action needed
                }
            }
        )
    }

    private fun triggerBiometric() {
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Ora")
            .setSubtitle("Your health data is protected")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        }
        biometricPrompt.authenticate(builder.build())
    }

    // ── Notification permission ───────────────────────────────────────────────

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
