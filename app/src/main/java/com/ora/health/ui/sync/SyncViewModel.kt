package com.ora.health.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.data.sync.AuthRepository
import com.ora.health.data.sync.AuthResult
import com.ora.health.data.sync.AuthState
import com.ora.health.data.sync.SyncRepository
import com.ora.health.data.sync.SyncResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Drives the email-OTP sign-in flow + manual encrypted sync. */
data class SyncUiState(
    val email: String = "",
    val otpSent: Boolean = false,
    val otpCode: String = "",
    val busy: Boolean = false,
    val message: String? = null,
    val lastSyncedAt: Long = 0L
)

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    private val _ui = MutableStateFlow(SyncUiState())
    val ui: StateFlow<SyncUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.preferences.collect { p ->
                _ui.value = _ui.value.copy(lastSyncedAt = p.lastSyncedAt)
            }
        }
    }

    fun onEmailChange(value: String) { _ui.value = _ui.value.copy(email = value.trim()) }
    fun onOtpChange(value: String) { _ui.value = _ui.value.copy(otpCode = value.trim()) }
    fun clearMessage() { _ui.value = _ui.value.copy(message = null) }

    fun sendCode() = viewModelScope.launch {
        val email = _ui.value.email
        if (email.isBlank() || !email.contains("@")) {
            _ui.value = _ui.value.copy(message = "Enter a valid email")
            return@launch
        }
        _ui.value = _ui.value.copy(busy = true, message = null)
        when (val r = authRepository.sendOtp(email)) {
            is AuthResult.OtpSent ->
                _ui.value = _ui.value.copy(busy = false, otpSent = true, message = "Code sent to $email")
            is AuthResult.Error ->
                _ui.value = _ui.value.copy(busy = false, message = r.message)
            else -> _ui.value = _ui.value.copy(busy = false)
        }
    }

    fun verifyCode() = viewModelScope.launch {
        val s = _ui.value
        if (s.otpCode.length < 6) {
            _ui.value = s.copy(message = "Enter the 6-digit code")
            return@launch
        }
        _ui.value = s.copy(busy = true, message = null)
        when (val r = authRepository.verifyOtp(s.email, s.otpCode)) {
            is AuthResult.Success -> {
                prefsRepo.setSyncEnabled(true)
                _ui.value = _ui.value.copy(busy = false, otpSent = false, otpCode = "",
                    message = "Signed in — your backup is now encrypted end-to-end")
                // First sync after sign-in: pull any existing cloud data
                pull()
            }
            is AuthResult.Error ->
                _ui.value = _ui.value.copy(busy = false, message = r.message)
            else -> _ui.value = _ui.value.copy(busy = false)
        }
    }

    fun backUpNow() = viewModelScope.launch {
        _ui.value = _ui.value.copy(busy = true, message = null)
        handleSync(syncRepository.pushToCloud(), "Backed up securely")
    }

    fun restore() = viewModelScope.launch {
        _ui.value = _ui.value.copy(busy = true, message = null)
        handleSync(syncRepository.pullFromCloud(), "Restored from encrypted backup")
    }

    private suspend fun pull() {
        handleSync(syncRepository.pullFromCloud(), "Restored from encrypted backup")
    }

    private suspend fun handleSync(result: SyncResult, successMsg: String) {
        when (result) {
            is SyncResult.Success -> {
                prefsRepo.setLastSynced(System.currentTimeMillis())
                _ui.value = _ui.value.copy(busy = false, message = successMsg)
            }
            is SyncResult.NoAccount ->
                _ui.value = _ui.value.copy(busy = false, message = "Sign in first")
            is SyncResult.Error ->
                _ui.value = _ui.value.copy(busy = false, message = result.message)
        }
    }

    fun signOut() = viewModelScope.launch {
        _ui.value = _ui.value.copy(busy = true)
        authRepository.signOut()
        prefsRepo.setSyncEnabled(false)
        _ui.value = SyncUiState()
    }

    /** Removes encrypted blobs from the server, then signs out. Local data stays. */
    fun deleteCloudAndSignOut() = viewModelScope.launch {
        _ui.value = _ui.value.copy(busy = true, message = null)
        syncRepository.deleteCloudData()
        authRepository.signOut()
        prefsRepo.setSyncEnabled(false)
        prefsRepo.setLastSynced(0L)
        _ui.value = SyncUiState(message = "Cloud backup deleted")
    }
}
