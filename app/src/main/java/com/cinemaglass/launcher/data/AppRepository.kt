package com.cinemaglass.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.palette.graphics.Palette
import com.cinemaglass.launcher.model.TvApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val ownPackage = context.packageName
    private val iconCache = mutableMapOf<String, Pair<Bitmap?, Int>>()

    /**
     * Emits Unit whenever an app is installed, removed, or updated.
     */
    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (pkg != null) iconCache.remove(pkg)
                trySend(Unit)
            }
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    suspend fun loadInstalledApps(): List<TvApp> = withContext(Dispatchers.IO) {
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val leanbackResolve = safeQueryActivities(leanbackIntent)
        val launcherResolve = safeQueryActivities(launcherIntent)

        val leanbackPackages = leanbackResolve.map { it.activityInfo.packageName }.toSet()
        val seen = linkedMapOf<String, TvApp>()

        for (ri in leanbackResolve + launcherResolve) {
            val pkg = ri.activityInfo.packageName
            if (pkg == ownPackage || seen.containsKey(pkg)) continue
            val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
            val (bitmap, accent) = iconCache.getOrPut(pkg) {
                val drawable = runCatching {
                    ri.activityInfo.loadBanner(pm) ?: ri.loadIcon(pm)
                }.getOrNull() ?: runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
                val bmp = drawable?.let { renderBitmap(it) }
                val tint = bmp?.let { extractAccentColor(it) } ?: DEFAULT_ACCENT
                bmp to tint
            }
            seen[pkg] = TvApp(
                packageName = pkg,
                label = label,
                isLeanback = pkg in leanbackPackages,
                icon = bitmap,
                accentColor = accent
            )
        }

        seen.values.sortedWith(compareByDescending<TvApp> { it.isLeanback }.thenBy { it.label.lowercase() })
    }

    fun pickDefaultDockPackages(apps: List<TvApp>, maxCount: Int = 7): List<String> {
        val byPkg = apps.associateBy { it.packageName }
        val byLabel = apps.associateBy { it.label.lowercase() }
        val chosen = linkedSetOf<String>()

        for (pkg in PREFERRED_PACKAGES) {
            if (byPkg.containsKey(pkg)) chosen.add(pkg)
            if (chosen.size >= maxCount) break
        }
        if (chosen.size < maxCount) {
            for (keyword in PREFERRED_LABELS) {
                val match = byLabel.entries.firstOrNull { it.key.contains(keyword) }?.value
                if (match != null) chosen.add(match.packageName)
                if (chosen.size >= maxCount) break
            }
        }
        if (chosen.size < maxCount) {
            for (app in apps.filter { it.isLeanback }) {
                chosen.add(app.packageName)
                if (chosen.size >= maxCount) break
            }
        }
        return chosen.toList()
    }

    fun launchApp(packageName: String): Boolean {
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun safeQueryActivities(intent: Intent) =
        runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())

    private fun renderBitmap(drawable: Drawable): Bitmap? = runCatching {
        val targetW = 192
        val targetH = 192
        val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: targetW
        val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: targetH
        val scale = minOf(targetW.toFloat() / w, targetH.toFloat() / h, 1f)
        val outW = (w * scale).toInt().coerceAtLeast(1)
        val outH = (h * scale).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bmp
    }.getOrNull()

    private fun extractAccentColor(bitmap: Bitmap): Int = runCatching {
        val palette = Palette.from(bitmap).maximumColorCount(12).generate()
        palette.getVibrantColor(
            palette.getMutedColor(
                palette.getDominantColor(DEFAULT_ACCENT)
            )
        )
    }.getOrDefault(DEFAULT_ACCENT)

    companion object {
        private const val DEFAULT_ACCENT = 0xFFD99B58.toInt() // Warm lantern amber

        private val PREFERRED_PACKAGES = listOf(
            "com.netflix.ninja",
            "com.google.android.youtube.tv",
            "com.disney.disneyplus",
            "com.apple.atve.androidtv.appletv",
            "com.wbd.stream",
            "com.hbo.hbonow",
            "com.amazon.amazonvideo.livingroom",
            "com.hulu.livingroomplus",
            "com.spotify.tv.android",
            "com.plexapp.android",
            "com.cbs.ott",
            "com.peacocktv.peacockandroid",
            "com.google.android.youtube.tvunplugged"
        )

        private val PREFERRED_LABELS = listOf(
            "netflix", "youtube", "disney", "apple tv", "max",
            "prime video", "hulu", "spotify", "plex", "paramount", "peacock"
        )
    }
}
