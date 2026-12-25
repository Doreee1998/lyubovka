package com.lyubovka.app

import android.os.SystemClock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

internal class SupabaseAuthGateway(
    private val config: AuthConfig = AuthConfig(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY)
) : AuthGateway {
    override val configured get() = config.configured

    override suspend fun signIn(login: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        if (!configured) throw AuthException(AuthError.NOT_CONFIGURED)
        val email = emailForLogin(login) ?: throw AuthException(AuthError.INVALID_LOGIN)
        if (password.isBlank()) throw AuthException(AuthError.INVALID_CREDENTIALS)
        var token: String? = null
        try {
            val auth = request("POST", "/auth/v1/token?grant_type=password",
                body = JSONObject().put("email", email).put("password", password))
            if (auth.status == 429) throw AuthException(AuthError.RATE_LIMITED)
            if (auth.status in listOf(400, 401, 403, 422)) throw AuthException(AuthError.INVALID_CREDENTIALS)
            if (auth.status !in 200..299) throw AuthException(AuthError.NETWORK)
            val json = JSONObject(auth.body)
            val access = json.getString("access_token").takeIf { it.isNotBlank() }
                ?: throw AuthException(AuthError.NETWORK)
            token = access
            val userId = UUID.fromString(json.getJSONObject("user").getString("id")).toString()
            val ttl = json.getLong("expires_in").coerceAtMost(3600)
            if (ttl <= 5) throw AuthException(AuthError.NETWORK)
            val expiresAt = SystemClock.elapsedRealtime() + (ttl - 5) * 1000
            // RLS must expose exactly the current authenticated member or no rows.
            val members = request("GET", "/rest/v1/lyubovka_members?select=user_id,slot&user_id=eq.$userId",
                token = access)
            if (members.status == 429) throw AuthException(AuthError.RATE_LIMITED)
            if (members.status !in 200..299) throw AuthException(AuthError.NOT_ALLOWED)
            val rows = JSONArray(members.body)
            if (rows.length() != 1) throw AuthException(AuthError.NOT_ALLOWED)
            val member = rows.getJSONObject(0)
            val slot = member.getInt("slot")
            if (member.getString("user_id") != userId || slot !in 1..2)
                throw AuthException(AuthError.NOT_ALLOWED)
            val session = AuthSession(userId, slot, access, expiresAt)
            if (!session.validAt(SystemClock.elapsedRealtime())) throw AuthException(AuthError.NETWORK)
            token = null // ownership passed to in-memory session
            session
        } catch (e: CancellationException) {
            throw e
        } catch (e: AuthException) {
            throw e
        } catch (_: Exception) {
            throw AuthException(AuthError.NETWORK)
        } finally {
            // A successfully authenticated but non-member account must not leave a live refresh session.
            token?.let { runCatching { request("POST", "/auth/v1/logout?scope=local", token = it) } }
        }
    }

    override suspend fun signOut(session: AuthSession) {
        if (!configured) return
        withContext(Dispatchers.IO) {
            runCatching { request("POST", "/auth/v1/logout?scope=local", token = session.accessToken) }
        }
    }

    private data class Response(val status: Int, val body: String)

    private fun request(method: String, path: String, token: String? = null, body: JSONObject? = null): Response {
        check(configured)
        val conn = URL(config.url + path).openConnection() as HttpsURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.instanceFollowRedirects = false // Never forward credentials across redirects.
            conn.useCaches = false
            conn.setRequestProperty("apikey", config.publishableKey)
            conn.setRequestProperty("Accept", "application/json")
            if (token != null) conn.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = conn.responseCode
            if (status !in 200..299) return Response(status, "")
            val buffer = ByteArrayOutputStream()
            conn.inputStream.use { input ->
                val bytes = ByteArray(4096)
                while (true) {
                    val count = input.read(bytes)
                    if (count < 0) break
                    if (buffer.size() + count > 256 * 1024) throw IOException("Unexpected response size")
                    buffer.write(bytes, 0, count)
                }
            }
            return Response(status, buffer.toString(Charsets.UTF_8.name()))
        } finally {
            conn.disconnect()
        }
    }
}
