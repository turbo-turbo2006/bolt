package com.example.cloud

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class DriveAuthOutcome {
    data class Authorized(val accessToken: String, val accountEmail: String) : DriveAuthOutcome()
    data class NeedsResolution(val pendingIntent: android.app.PendingIntent) : DriveAuthOutcome()
    data class Error(val message: String) : DriveAuthOutcome()
}

data class DriveBackupMeta(
    val fileId: String,
    val modifiedTime: String,
    val sizeBytes: Long
)

/**
 * Optional Google Drive AppData sync using official Drive REST API v3.
 * Strictly scoped to drive.appdata so Bolt can only read & upload its own backup file.
 */
class GoogleDriveSyncManager {

    companion object {
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
        const val BACKUP_FILE_NAME = "bolt_backup.json"
        private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
        private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun authorizeDrive(activity: Activity): DriveAuthOutcome {
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
                .build()
            val result: AuthorizationResult = suspendCancellableCoroutine { cont ->
                Identity.getAuthorizationClient(activity)
                    .authorize(request)
                    .addOnSuccessListener { res -> if (cont.isActive) cont.resume(res) }
                    .addOnFailureListener { err -> if (cont.isActive) cont.resumeWithException(err) }
            }
            if (result.hasResolution()) {
                val pendingIntent = result.pendingIntent
                if (pendingIntent != null) {
                    DriveAuthOutcome.NeedsResolution(pendingIntent)
                } else {
                    DriveAuthOutcome.Error("Google authorization prompt unavailable.")
                }
            } else {
                val token = result.accessToken
                if (token.isNullOrBlank()) {
                    DriveAuthOutcome.Error("Could not obtain Google Drive access token.")
                } else {
                    val email = result.toGoogleSignInAccount()?.email ?: "Google Drive Linked"
                    DriveAuthOutcome.Authorized(token, email)
                }
            }
        } catch (e: Exception) {
            DriveAuthOutcome.Error(e.localizedMessage ?: "Google Drive authorization failed.")
        }
    }

    fun extractResultFromIntent(activity: Activity, data: Intent?): DriveAuthOutcome {
        if (data == null) return DriveAuthOutcome.Error("Authorization cancelled.")
        return try {
            val res = Identity.getAuthorizationClient(activity).getAuthorizationResultFromIntent(data)
            val token = res.accessToken
            if (token.isNullOrBlank()) {
                DriveAuthOutcome.Error("No access token returned from Google.")
            } else {
                val email = res.toGoogleSignInAccount()?.email ?: "Google Drive Linked"
                DriveAuthOutcome.Authorized(token, email)
            }
        } catch (e: Exception) {
            DriveAuthOutcome.Error(e.localizedMessage ?: "Failed to complete Google Drive sign-in.")
        }
    }

    suspend fun findBackupMeta(accessToken: String): Result<DriveBackupMeta?> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "$DRIVE_FILES_URL?spaces=appDataFolder&q=name='$BACKUP_FILE_NAME'+and+trashed=false&fields=files(id,name,modifiedTime,size)"
            val req = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Drive list failed (${resp.code})")
                }
                val body = resp.body?.string().orEmpty()
                val files = JSONObject(body).optJSONArray("files")
                if (files != null && files.length() > 0) {
                    val first = files.getJSONObject(0)
                    DriveBackupMeta(
                        fileId = first.getString("id"),
                        modifiedTime = first.optString("modifiedTime", ""),
                        sizeBytes = first.optString("size", "0").toLongOrNull() ?: 0L
                    )
                } else {
                    null
                }
            }
        }
    }

    suspend fun uploadBackup(accessToken: String, jsonContent: String): Result<DriveBackupMeta> = withContext(Dispatchers.IO) {
        runCatching {
            val existing = findBackupMeta(accessToken).getOrNull()
            val jsonMedia = "application/json; charset=utf-8".toMediaType()
            val responseJson: String = if (existing == null) {
                val metadata = JSONObject().apply {
                    put("name", BACKUP_FILE_NAME)
                    put("parents", org.json.JSONArray().put("appDataFolder"))
                    put("mimeType", "application/json")
                }.toString()
                val body = MultipartBody.Builder()
                    .setType("multipart/related".toMediaType())
                    .addPart(metadata.toRequestBody(jsonMedia))
                    .addPart(jsonContent.toRequestBody(jsonMedia))
                    .build()
                val req = Request.Builder()
                    .url("$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id,modifiedTime,size")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(body)
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("Drive upload failed (${resp.code})")
                    resp.body?.string().orEmpty()
                }
            } else {
                val req = Request.Builder()
                    .url("$DRIVE_UPLOAD_URL/${existing.fileId}?uploadType=media&fields=id,modifiedTime,size")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .patch(jsonContent.toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("Drive update failed (${resp.code})")
                    resp.body?.string().orEmpty()
                }
            }
            val obj = JSONObject(responseJson)
            DriveBackupMeta(
                fileId = obj.optString("id", existing?.fileId.orEmpty()),
                modifiedTime = obj.optString("modifiedTime", ""),
                sizeBytes = obj.optString("size", jsonContent.toByteArray().size.toString()).toLongOrNull()
                    ?: jsonContent.toByteArray().size.toLong()
            )
        }
    }

    suspend fun downloadBackup(accessToken: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = findBackupMeta(accessToken).getOrThrow()
                ?: throw IllegalStateException("No Bolt backup found in your Google Drive yet.")
            val req = Request.Builder()
                .url("$DRIVE_FILES_URL/${meta.fileId}?alt=media")
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("Drive download failed (${resp.code})")
                resp.body?.string() ?: throw IllegalStateException("Backup file was empty.")
            }
        }
    }
}
