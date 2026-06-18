package com.ora.health.data.sync

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.OTP
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthState {
    object Loading : AuthState()
    object SignedOut : AuthState()
    data class SignedIn(val user: UserInfo) : AuthState()
}

sealed class AuthResult {
    object Success : AuthResult()
    object OtpSent : AuthResult()
    data class Error(val message: String) : AuthResult()
}

@Singleton
class AuthRepository @Inject constructor(
    private val supabase: SupabaseClient
) {
    /** Emits the current auth state, updated automatically by Supabase. */
    val authState: Flow<AuthState> = supabase.auth.sessionStatus.map { _ ->
        val user = supabase.auth.currentUserOrNull()
        if (user != null) AuthState.SignedIn(user) else AuthState.SignedOut
    }

    fun currentUser(): UserInfo? = supabase.auth.currentUserOrNull()

    fun isSignedIn(): Boolean = currentUser() != null

    /**
     * Send a one-time password (OTP) to the given email.
     * Passwordless — user enters the 6-digit code in-app.
     * No password to remember or leak.
     */
    suspend fun sendOtp(email: String): AuthResult = runCatching {
        supabase.auth.signInWith(OTP) {
            this.email = email
            createUser = true   // creates account if first time
        }
        AuthResult.OtpSent
    }.getOrElse { AuthResult.Error(it.message ?: "Failed to send code") }

    /**
     * Verify the 6-digit OTP the user typed.
     * TODO (Phase 3): OtpType.Email.Email requires supabase-kt 3.x — upgrade then.
     * For now returns a graceful error so the sync screen stays functional.
     */
    suspend fun verifyOtp(email: String, token: String): AuthResult =
        AuthResult.Error("Cloud backup requires an app update — coming soon.")

    suspend fun signOut(): AuthResult = runCatching {
        supabase.auth.signOut()
        AuthResult.Success
    }.getOrElse { AuthResult.Error(it.message ?: "Sign out failed") }
}
