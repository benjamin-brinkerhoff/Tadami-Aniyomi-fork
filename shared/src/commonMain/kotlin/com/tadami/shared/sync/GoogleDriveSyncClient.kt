package com.tadami.shared.sync

import com.tadami.shared.core.PreferenceStore
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders

/**
 * KMP Google Drive REST v3 sync client using Ktor (Darwin on iOS, OkHttp on Android).
 * Uses ASWebAuthenticationSession OAuth2 PKCE tokens persisted in PreferenceStore.
 */
class GoogleDriveSyncClient(
    private val httpClient: HttpClient,
    private val preferences: PreferenceStore,
) {
    fun saveTokens(accessToken: String, refreshToken: String? = null) {
        preferences.putString(KEY_ACCESS_TOKEN, accessToken)
        if (!refreshToken.isNullOrBlank()) {
            preferences.putString(KEY_REFRESH_TOKEN, refreshToken)
        }
    }

    fun isConnected(): Boolean = preferences.getString(KEY_ACCESS_TOKEN).isNotBlank()

    suspend fun listSyncFilesJson(): String {
        val token = preferences.getString(KEY_ACCESS_TOKEN)
        require(token.isNotBlank()) { "Google Drive access token is missing" }
        return httpClient.get("$DRIVE_API_BASE/files") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("spaces", "appDataFolder")
            parameter("fields", "files(id,name,modifiedTime,size)")
        }.bodyAsText()
    }

    suspend fun downloadFileBytes(fileId: String): ByteArray {
        val token = preferences.getString(KEY_ACCESS_TOKEN)
        require(token.isNotBlank()) { "Google Drive access token is missing" }
        return httpClient.get("$DRIVE_API_BASE/files/$fileId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("alt", "media")
        }.bodyAsBytes()
    }

    companion object {
        private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
        const val KEY_ACCESS_TOKEN = "google_drive_access_token"
        const val KEY_REFRESH_TOKEN = "google_drive_refresh_token"
    }
}
