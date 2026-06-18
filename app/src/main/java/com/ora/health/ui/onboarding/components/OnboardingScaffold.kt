package com.ora.health.ui.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ora.health.ui.theme.Sand50
import com.ora.health.ui.theme.oraSoftBrandGradient

/**
 * Shared chrome for every onboarding screen: soft brand-gradient background,
 * faint floating petals, optional back button + step progress bar, scrollable content slot.
 */
@Composable
fun OnboardingScaffold(
    stepIndex: Int = -1,
    totalSteps: Int = 1,
    onBack: (() -> Unit)? = null,
    showPetals: Boolean = true,
    scrollable: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(oraSoftBrandGradient())) {
        if (showPetals) {
            FloatingPetals(modifier = Modifier.fillMaxSize(), count = 8)
        }
        Column(modifier = Modifier.fillMaxSize()) {
            if (onBack != null || stepIndex >= 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }
                    if (stepIndex >= 0 && totalSteps > 1) {
                        OraProgressBar(
                            progress = (stepIndex + 1f) / totalSteps,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        Spacer(Modifier.width(48.dp))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it }
            Column(modifier = contentModifier) {
                content()
            }
        }
    }
}
