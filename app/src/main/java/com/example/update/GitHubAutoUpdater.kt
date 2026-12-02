package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "GitHubAutoUpdater"
private const val REPO_LATEST_RELEASE_API = "https://api.github.com/repos/ssyPromax/CETor/releases/latest"

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val currentVersion: String) : UpdateUiState
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateUiState
    data class Downloading(
        val release: GitHubReleaseInfo,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateUiState
    data class ReadyToInstall(
        val release: GitHubReleaseInfo,
        val apkFilePath: String
    ) : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

object GitHubAutoUpdater {

    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    suspend fun checkLatestRelease(): Result<GitHubReleaseInfo?> = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(REPO_LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "CETor-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val status = conn.responseCode
                if (status !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("检查更新失败（GitHub HTTP $status）"))
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name").trim()
                if (tag.isBlank() || !isNewerVersion(tag, currentVersionName)) {
                    return@withContext Result.success(null)
                }

                val assets = json.optJSONArray("assets")
                var apkName = ""
                var apkUrl = ""
                var apkSize = 0L
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkName = name
                            apkUrl = asset.optString("browser_download_url")
                            apkSize = asset.optLong("size", 0L)
                            break
                        }
                    }
                }
                if (apkUrl.isBlank()) {
                    return@withContext Result.success(null)
                }

                Result.success(
                    GitHubReleaseInfo(
                        tagName = tag,
                        title = json.optString("name").ifBlank { "CETor $tag" },
                        releaseNotes = json.optString("body").trim(),
                        htmlUrl = json.optString("html_url"),
                        apkName = apkName,
                        apkDownloadUrl = apkUrl,
                        apkSizeBytes = apkSize
                    )
                )
            } finally {
                conn.disconnect()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to check GitHub release", e)
            Result.failure(Exception("检查更新失败：${e.localizedMessage ?: "请检查网络连接"}"))
        }
    }

    suspend fun downloadApkInBackground(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, percent: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val updateDir = File(context.applicationContext.cacheDir, "updates").apply { mkdirs() }
            val safeTag = release.tagName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetFile = File(updateDir, "CETor-$safeTag.apk")
            val tmpFile = File(updateDir, "CETor-$safeTag.apk.tmp")

            // Clean up older cached APKs
            updateDir.listFiles()?.forEach { file ->
                if (file.name != targetFile.name && file.name != tmpFile.name) {
                    runCatching { file.delete() }
                }
            }

            // Reuse already downloaded complete APK
            if (targetFile.exists() && release.apkSizeBytes > 0L && targetFile.length() == release.apkSizeBytes) {
                onProgress(release.apkSizeBytes, release.apkSizeBytes, 100)
                return@withContext Result.success(targetFile)
            }

            var currentUrl = release.apkDownloadUrl
            var conn: HttpURLConnection? = null
            try {
                // Follow cross-host redirects cleanly (GitHub releases -> objects.githubusercontent.com)
                var redirects = 0
                while (redirects < 6) {
                    val candidate = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "CETor-Android/${BuildConfig.VERSION_NAME}")
                    }
                    val code = candidate.responseCode
                    if (code in 300..399) {
                        val loc = candidate.getHeaderField("Location")
                        candidate.disconnect()
                        if (loc.isNullOrBlank()) {
                            return@withContext Result.failure(IllegalStateException("下载重定向地址为空"))
                        }
                        currentUrl = loc
                        redirects++
                    } else {
                        conn = candidate
                        break
                    }
                }

                val activeConn = conn ?: return@withContext Result.failure(IllegalStateException("下载重定向次数过多"))
                val status = activeConn.responseCode
                if (status !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("安装包下载失败（HTTP $status）"))
                }

                val totalBytes = activeConn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
                var downloaded = 0L
                var lastReportPercent = -1

                activeConn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0L) {
                                ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                0
                            }
                            if (pct != lastReportPercent) {
                                lastReportPercent = pct
                                onProgress(downloaded, totalBytes, pct)
                            }
                        }
                        output.flush()
                    }
                }

                if (tmpFile.length() < 100_000L) {
                    tmpFile.delete()
                    return@withContext Result.failure(IllegalStateException("下载的 APK 文件不完整，请重试"))
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tmpFile.renameTo(targetFile)) {
                    tmpFile.copyTo(targetFile, overwrite = true)
                    tmpFile.delete()
                }
                onProgress(targetFile.length(), targetFile.length(), 100)
                Result.success(targetFile)
            } finally {
                conn?.disconnect()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "APK background download failed", e)
            Result.failure(Exception("后台下载更新失败：${e.localizedMessage ?: "网络异常"}"))
        }
    }

    /**
     * Launches Android's system package installer for the downloaded APK.
     * Returns true if installer opened, or false if the user needs to grant
     * "Install unknown apps" permission first (in which case settings are opened).
     */
    fun launchApkInstaller(context: Context, apkFile: File): Result<Boolean> {
        if (!apkFile.exists()) {
            return Result.failure(IllegalStateException("安装包文件不存在，请重新下载"))
        }
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
                return Result.success(false)
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch APK installer", e)
            Result.failure(Exception("无法调起系统安装器：${e.localizedMessage ?: "请重试"}"))
        }
    }

    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val currentParts = parseVersionParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore('-')
        return cleaned.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
