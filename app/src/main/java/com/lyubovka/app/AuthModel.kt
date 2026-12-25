package com.lyubovka.app

import java.net.URI
import java.util.Locale

internal const val LOGIN_DOMAIN = "login.lyubovka.invalid"
internal fun emailForLogin(login: String): String? {
    val normalized = login.trim().lowercase(Locale.ROOT)
    return if (Regex("[a-z0-9_]{3,32}").matches(normalized))
        "$normalized@$LOGIN_DOMAIN" else null
}

internal class AuthConfig(val url: String, val publishableKey: String) {
    val configured: Boolean
        get() = runCatching {
            val uri = URI(url)
            uri.scheme == "https" && uri.host?.matches(Regex("[a-z0-9]+\\.supabase\\.co")) == true &&
                uri.rawUserInfo == null && uri.port == -1 && uri.rawPath.isNullOrEmpty() &&
                uri.rawQuery == null && uri.rawFragment == null &&
                Regex("sb_publishable_[A-Za-z0-9_-]+").matches(publishableKey)
        }.getOrDefault(false)
}

/** In-memory session only. No token is written to disk, logs, or UI state. */
internal class AuthSession(
    val userId: String,
    val slot: Int,
    val accessToken: String,
    val expiresAtElapsedMs: Long
) {
    fun validAt(elapsedMs: Long) = elapsedMs < expiresAtElapsedMs
}

internal enum class AuthError {
    NOT_CONFIGURED, INVALID_LOGIN, INVALID_CREDENTIALS, NOT_ALLOWED, RATE_LIMITED, NETWORK
}

internal class AuthException(val kind: AuthError) : Exception()

internal interface AuthGateway {
    val configured: Boolean
    suspend fun signIn(login: String, password: String): AuthSession
    suspend fun signOut(session: AuthSession)
}

internal sealed interface AuthState {
    data object Locked : AuthState
    data object SigningIn : AuthState
    data class Authenticated(val slot: Int) : AuthState
    data class Error(val error: AuthError) : AuthState
}
