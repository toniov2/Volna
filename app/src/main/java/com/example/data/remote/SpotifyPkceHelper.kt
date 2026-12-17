package com.example.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.example.BuildConfig
import java.security.MessageDigest
import java.security.SecureRandom

object SpotifyPkceHelper {
    const val REDIRECT_URI = "volna://spotify-callback"
    private const val AUTH_ENDPOINT = "https://accounts.spotify.com/authorize"
    private const val SCOPES = "user-read-private user-read-email user-library-read playlist-read-private playlist-read-collaborative"

    fun generateCodeVerifier(): String {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateState(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun buildAuthorizeUri(
        verifier: String,
        state: String,
        clientIdOverride: String? = null,
        showDialog: Boolean = false
    ): Uri? {
        val clientId = clientIdOverride?.trim()?.takeIf { it.isNotBlank() } ?: BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank() || clientId == "YOUR_SPOTIFY_CLIENT_ID") return null
        val challenge = generateCodeChallenge(verifier)
        return AUTH_ENDPOINT.toUri().buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("state", state)
            .appendQueryParameter("scope", SCOPES)
            .apply {
                if (showDialog) {
                    appendQueryParameter("show_dialog", "true")
                }
            }
            .build()
    }

    fun launchAuthFlow(context: Context, uri: Uri) {
        runCatching {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(context, uri)
        }.onFailure {
            val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}
