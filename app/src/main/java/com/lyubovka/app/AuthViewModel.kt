package com.lyubovka.app

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class AuthViewModel(
    private val gateway: AuthGateway = SupabaseAuthGateway()
) : ViewModel() {
    var state by mutableStateOf<AuthState>(AuthState.Locked)
        private set
    val configured get() = gateway.configured
    private var session: AuthSession? = null
    private var expiry: Job? = null
    private var signInJob: Job? = null

    fun signIn(login: String, password: String) {
        if (state is AuthState.SigningIn || state is AuthState.Authenticated) return
        if (!configured) { state = AuthState.Error(AuthError.NOT_CONFIGURED); return }
        if (emailForLogin(login) == null) { state = AuthState.Error(AuthError.INVALID_LOGIN); return }
        if (password.isBlank()) { state = AuthState.Error(AuthError.INVALID_CREDENTIALS); return }
        state = AuthState.SigningIn
        signInJob = viewModelScope.launch {
            try {
                val obtained = gateway.signIn(login, password)
                session = obtained
                state = AuthState.Authenticated(obtained.slot)
                expiry = viewModelScope.launch {
                    delay((obtained.expiresAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0))
                    signOut()
                }
            } catch (e: CancellationException) { throw e }
            catch (e: AuthException) { state = AuthState.Error(e.kind) }
            catch (_: Exception) { state = AuthState.Error(AuthError.NETWORK) }
        }
    }

    fun signOut() {
        expiry?.cancel()
        expiry = null
        signInJob?.cancel()
        signInJob = null
        val current = session
        session = null
        state = AuthState.Locked
        if (current != null) viewModelScope.launch { gateway.signOut(current) }
    }
}
