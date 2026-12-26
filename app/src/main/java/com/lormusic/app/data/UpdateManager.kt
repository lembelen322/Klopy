package com.lormusic.app.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.lormusic.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionName: String,
    val changelog: String,
    val downloadUrl: String,
    val size: Long = 0L
)

sealed interface UpdateState {
    object Idle : UpdateState
    object Checking : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val progress: Float, val downloadedBytes: Long, val totalBytes: Long) : UpdateState
    data class ReadyToInstall(val apkFile: File) : UpdateState
    data class Error(val message: String) : UpdateState
    object UpToDate : UpdateState
}

/** Checks GitHub releases of [REPOSITORY] and downloads the APK of a newer one. */
class UpdateManager(private val context: Context) {

    suspend fun checkForUpdates(
        currentVersion: String = BuildConfig.VERSION_NAME,
        includeBeta: Boolean = true
    ): UpdateState = withContext(Dispatchers.IO) {
        val current = currentVersion.ifBlank { BuildConfig.VERSION_NAME }
        try {
            val conn = (URL("$API_BASE/releases?per_page=30").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Klopy-Android/$current")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val status = conn.responseCode
            if (status == 404) {
                conn.disconnect()
                return@withContext UpdateState.UpToDate
            }
            if (status != 200) {
                conn.disconnect()
                return@withContext UpdateState.Error("GitHub: HTTP $status")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val releases = JSONArray(body)
            var best: JSONObject? = null
            var bestVersion = ""
            var bestApk = ""
            for (i in 0 until releases.length()) {
                val release = releases.getJSONObject(i)
                if (release.optBoolean("draft", false)) continue
                if (!includeBeta && release.optBoolean("prerelease", false)) continue
                val tag = release.optString("tag_name", "").ifBlank { release.optString("name", "") }
                val version = tag.removePrefix("v").removePrefix("V").trim()
                if (version.isBlank()) continue
                val apk = findApkUrl(release)
                if (apk.isBlank()) continue
                if (best == null || isNewerVersion(version, bestVersion)) {
                    best = release
                    bestVersion = version
                    bestApk = apk
                }
            }
            val release = best ?: return@withContext UpdateState.UpToDate
            if (!isNewerVersion(bestVersion, current)) return@withContext UpdateState.UpToDate

            val changelog = release.optString("body", "").trim().ifBlank { "Klopy $bestVersion" }
            UpdateState.Available(AppUpdateInfo(versionName = bestVersion, changelog = changelog, downloadUrl = bestApk, size = assetSize(release, bestApk)))
        } catch (e: Exception) {
            UpdateState.Error(e.localizedMessage ?: "Ошибка проверки обновлений")
        }
    }

    private fun assetSize(release: JSONObject, url: String): Long {
        val assets = release.optJSONArray("assets") ?: return 0L
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            if (asset.optString("browser_download_url") == url) return asset.optLong("size", 0L)
        }
        return 0L
    }

    private fun findApkUrl(release: JSONObject): String {
        val assets = release.optJSONArray("assets") ?: return ""
        var fallback = ""
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            val name = asset.optString("name", "")
            if (!name.endsWith(".apk", ignoreCase = true)) continue
            val url = asset.optString("browser_download_url", "")
            if (url.isBlank()) continue
            if (name.contains("klopy", ignoreCase = true)) return url
            if (fallback.isBlank()) fallback = url
        }
        return fallback
    }

    suspend fun downloadUpdate(
        info: AppUpdateInfo,
        onProgress: (Float, Long, Long) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.getExternalFilesDir(null) ?: context.cacheDir, "updates")
            if (!updatesDir.exists()) updatesDir.mkdirs()
            updatesDir.listFiles()?.forEach { if (it.name.endsWith(".apk")) it.delete() }
            val safeName = info.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val targetFile = File(updatesDir, "Klopy-$safeName.apk")

            var currentUrl = info.downloadUrl
            var conn: HttpURLConnection
            var redirects = 0
            while (true) {
                conn = URL(currentUrl).openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = false
                conn.setRequestProperty("User-Agent", "Klopy-Android")
                conn.connectTimeout = 12000
                conn.readTimeout = 12000

                val status = conn.responseCode
                if (status == HttpURLConnection.HTTP_MOVED_TEMP ||
                    status == HttpURLConnection.HTTP_MOVED_PERM ||
                    status == HttpURLConnection.HTTP_SEE_OTHER ||
                    status == 307 || status == 308
                ) {
                    val newUrl = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (newUrl != null && redirects < 5) {
                        currentUrl = newUrl
                        redirects++
                        continue
                    }
                    return@withContext null
                }
                if (status != 200) {
                    conn.disconnect()
                    return@withContext null
                }
                break
            }

            val totalBytes = conn.contentLengthLong.coerceAtLeast(1L)
            conn.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalDownloaded = 0L
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalDownloaded += bytesRead
                        onProgress((totalDownloaded.toFloat() / totalBytes).coerceIn(0f, 1f), totalDownloaded, totalBytes)
                    }
                    output.flush()
                }
            }
            conn.disconnect()
            targetFile
        } catch (e: Exception) {
            null
        }
    }

    fun installApk(file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private data class ParsedVersion(val parts: List<Int>, val preReleaseNumber: Int?)

    /** "1.0.0 BETA-3" -> [1,0,0] + pre 3; "v1.0.0-beta.4" -> [1,0,0] + pre 4; "1.0.0" -> [1,0,0] + no pre. */
    private fun parseVersion(raw: String): ParsedVersion {
        val clean = raw.trim().removePrefix("v").removePrefix("V").trim()
        val match = Regex("(?i)(beta|alpha|rc|pre)[^0-9]*([0-9]*)").find(clean)
        val pre = match?.let { it.groupValues[2].toIntOrNull() ?: 0 }
        val basePart = (if (match != null) clean.substring(0, match.range.first) else clean)
            .trim().trimEnd('-', '_', ' ', '.')
        val parts = Regex("[0-9]+").findAll(basePart).mapNotNull { it.value.toIntOrNull() }.toList()
        return ParsedVersion(parts, pre)
    }

    private fun isNewerVersion(remote: String, current: String): Boolean {
        if (remote.isBlank()) return false
        val r = parseVersion(remote)
        val c = parseVersion(current)
        for (i in 0 until maxOf(r.parts.size, c.parts.size)) {
            val rPart = r.parts.getOrElse(i) { 0 }
            val cPart = c.parts.getOrElse(i) { 0 }
            if (rPart > cPart) return true
            if (rPart < cPart) return false
        }
        val rPre = r.preReleaseNumber
        val cPre = c.preReleaseNumber
        if (rPre == null && cPre != null) return true
        if (rPre != null && cPre == null) return false
        if (rPre != null && cPre != null) return rPre > cPre
        return false
    }

    companion object {
        const val REPOSITORY = "lembelen322/klopy"
        private const val API_BASE = "https://api.github.com/repos/$REPOSITORY"
    }
}
