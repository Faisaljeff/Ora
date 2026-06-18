package com.ora.health.ui.sync

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.data.sync.AuthState
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSyncScreen(
    onBack: () -> Unit,
    viewModel: SyncViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(ui.message) {
        ui.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup & Sync") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            ZeroKnowledgeBanner()
            Spacer(Modifier.height(20.dp))

            when (authState) {
                is AuthState.SignedIn -> SignedInContent(
                    email = (authState as AuthState.SignedIn).user.email ?: "your account",
                    lastSyncedAt = ui.lastSyncedAt,
                    busy = ui.busy,
                    onBackUp = viewModel::backUpNow,
                    onRestore = viewModel::restore,
                    onSignOut = viewModel::signOut,
                    onDelete = viewModel::deleteCloudAndSignOut
                )
                else -> SignInContent(
                    email = ui.email,
                    otpSent = ui.otpSent,
                    otpCode = ui.otpCode,
                    busy = ui.busy,
                    onEmail = viewModel::onEmailChange,
                    onOtp = viewModel::onOtpChange,
                    onSend = viewModel::sendCode,
                    onVerify = viewModel::verifyCode
                )
            }
        }
    }
}

@Composable
private fun ZeroKnowledgeBanner() {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Encrypted before it leaves your phone",
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("Your health data is locked with a key only your device holds. " +
                        "Ora's servers store an unreadable blob — we couldn't read or sell it if we tried.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SignInContent(
    email: String,
    otpSent: Boolean,
    otpCode: String,
    busy: Boolean,
    onEmail: (String) -> Unit,
    onOtp: (String) -> Unit,
    onSend: () -> Unit,
    onVerify: () -> Unit
) {
    Text("Sign in to back up", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(4.dp))
    Text("Passwordless — we email you a 6-digit code. No password to leak.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))

    OutlinedTextField(
        value = email,
        onValueChange = onEmail,
        label = { Text("Email") },
        singleLine = true,
        enabled = !otpSent,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth()
    )

    if (otpSent) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = otpCode,
            onValueChange = onOtp,
            label = { Text("6-digit code") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Verify & sign in", busy, onVerify)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSend, modifier = Modifier.fillMaxWidth()) {
            Text("Resend code")
        }
    } else {
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Email me a code", busy, onSend)
    }
}

@Composable
private fun SignedInContent(
    email: String,
    lastSyncedAt: Long,
    busy: Boolean,
    onBackUp: () -> Unit,
    onRestore: () -> Unit,
    onSignOut: () -> Unit,
    onDelete: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CloudDone, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Signed in", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(email, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (lastSyncedAt > 0)
                        "Last backed up: ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(lastSyncedAt))}"
                    else "Not backed up yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    PrimaryButton("Back up now", busy, onBackUp)
    Spacer(Modifier.height(10.dp))
    OutlinedButton(onClick = onRestore, enabled = !busy, modifier = Modifier.fillMaxWidth().height(50.dp)) {
        Text("Restore from backup")
    }

    Spacer(Modifier.height(28.dp))
    TextButton(onClick = onSignOut, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Sign out")
    }
    TextButton(onClick = { confirmDelete = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Delete cloud backup", color = MaterialTheme.colorScheme.error)
    }

    if (confirmDelete) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete cloud backup?") },
            text = { Text("This removes your encrypted backup from Ora's servers and signs you out. " +
                    "Data on this phone is kept.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PrimaryButton(label: String, busy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.large
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}
