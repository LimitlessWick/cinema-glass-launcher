package com.cinemaglass.launcher.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.cinemaglass.launcher.model.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class UpdateRepository(private val context: Context) {

    fun currentVersionCode(): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        PackageInfoCompat.getLongVersionCode(info)
    }.getOrDefault(1L)

    fun currentVersionName(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }.getOrDefault("3.2.5")

    fun canInstallPackages(): Boolean = runCatching {
        context.packageManager.canRequestPackageInstalls()
    }.getOrDefault(false)

    fun openInstallPermissionSettings(): Boolean {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun cleanupOldUpdates() {
        runCatching {
            val dir = File(context.cacheDir, "updates")
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    suspend fun checkForUpdate(): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            withTimeout(8_000L) {
                val conn = (URL(MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    instanceFollowRedirects = true
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache")
                }
                try {
                    if (conn.responseCode !in 200..299) {
                        error("HTTP ${conn.responseCode}")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseUpdateInfo(body, currentVersionCode())
                } finally {
                    conn.disconnect()
                }
            }
        }
    }

    suspend fun downloadApk(info: UpdateInfo, onProgress: (Float) -> Unit): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                withTimeout(90_000L) {
                    require(info.apkUrl.startsWith("https://")) { "Update URL must use HTTPS" }
                    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                    val outFile = File(dir, "cinema-glass-update.apk")
                    if (outFile.exists()) outFile.delete()

                    val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 20_000
                        instanceFollowRedirects = true
                        useCaches = false
                    }
                    try {
                        if (conn.responseCode !in 200..299) {
                            error("Download failed (HTTP ${conn.responseCode})")
                        }
                        val total = conn.contentLengthLong
                        var downloaded = 0L
                        var lastReportedStep = -1
                        conn.inputStream.use { input ->
                            FileOutputStream(outFile).use { output ->
                                val buf = ByteArray(16 * 1024)
                                while (true) {
                                    val read = input.read(buf)
                                    if (read <= 0) break
                                    output.write(buf, 0, read)
                                    downloaded += read
                                    if (total > 0) {
                                        val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                                        val step = pct / 5
                                        if (step != lastReportedStep) {
                                            lastReportedStep = step
                                            onProgress(pct / 100f)
                                        }
                                    }
                                }
                                output.flush()
                            }
                        }
                    } finally {
                        conn.disconnect()
                    }

                    // Verify downloaded file is a valid APK for this package
                    @Suppress("DEPRECATION")
                    val archive = context.packageManager.getPackageArchiveInfo(outFile.absolutePath, 0)
                    if (archive == null || archive.packageName != context.packageName) {
                        outFile.delete()
                        error("Downloaded file is not a valid Cinema Glass APK")
                    }
                    onProgress(1f)
                    outFile
                }
            }
        }

    fun launchApkInstaller(apkFile: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    companion object {
        const val MANIFEST_URL = "https://limitlesswick.github.io/cinema-glass-launcher/version.json"

        /**
         * Pure parser for unit testing: returns [UpdateInfo] only if the remote
         * versionCode is strictly newer than [currentVersionCode] and apkUrl uses HTTPS.
         */
        fun parseUpdateInfo(json: String, currentVersionCode: Long): UpdateInfo? = runCatching {
            val obj = JSONObject(json)
            val remoteCode = obj.optInt("versionCode", 0)
            val versionName = obj.optString("versionName", "").trim()
            val apkUrl = obj.optString("apkUrl", "").trim()
            val notes = obj.optString("notes", "").trim()
            if (remoteCode <= currentVersionCode) return null
            if (versionName.isEmpty()) return null
            if (!apkUrl.startsWith("https://")) return null
            UpdateInfo(
                versionCode = remoteCode,
                versionName = versionName,
                apkUrl = apkUrl,
                notes = notes
            )
        }.getOrNull()
    }
}
