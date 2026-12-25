package com.cinemaglass.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import android.util.DisplayMetrics
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.cinemaglass.launcher.model.TvApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AppRepository(private val context: Context) {

    private data class CachedAppVisuals(
        val squareIcon: ImageBitmap?,
        val isFullBleedSquare: Boolean,
        val tvBanner: ImageBitmap?
    )

    private val pm: PackageManager = context.packageManager
    private val ownPackage = context.packageName
    private val iconCache = mutableMapOf<String, CachedAppVisuals>()
    private val diskCacheDir = File(context.cacheDir, "app_icons_v1")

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
            val lastUpdateTime = runCatching { pm.getPackageInfo(pkg, 0).lastUpdateTime }.getOrDefault(0L)
            val visuals = iconCache.getOrPut(pkg) {
                loadTvVisuals(pkg, ri, lastUpdateTime)
            }
            seen[pkg] = TvApp(
                packageName = pkg,
                label = label,
                isLeanback = pkg in leanbackPackages,
                squareIcon = visuals.squareIcon,
                isFullBleedSquare = visuals.isFullBleedSquare,
                tvBanner = visuals.tvBanner
            )
        }

        seen.values.sortedWith(compareByDescending<TvApp> { it.isLeanback }.thenBy { it.label.lowercase() })
    }

    private fun loadTvVisuals(pkg: String, ri: ResolveInfo, lastUpdateTime: Long): CachedAppVisuals {
        val safePkg = pkg.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val key = cacheKeyFor(pkg, lastUpdateTime)
        val iconFbFile = File(diskCacheDir, "${key}_icon_fb.png")
        val iconFile = File(diskCacheDir, "${key}_icon.png")
        val bannerFile = File(diskCacheDir, "${key}_banner.png")
        val noBannerMarker = File(diskCacheDir, "${key}_nobanner")

        val hasIconCache = iconFbFile.exists() || iconFile.exists()
        val hasBannerCache = bannerFile.exists() || noBannerMarker.exists()
        if (hasIconCache && hasBannerCache) {
            val isFullBleed = iconFbFile.exists()
            val cachedIconFile = if (isFullBleed) iconFbFile else iconFile
            val cachedIcon = runCatching { BitmapFactory.decodeFile(cachedIconFile.absolutePath)?.asImageBitmap() }.getOrNull()
            if (cachedIcon != null) {
                val cachedBanner = if (bannerFile.exists()) {
                    runCatching { BitmapFactory.decodeFile(bannerFile.absolutePath)?.asImageBitmap() }.getOrNull()
                } else null
                return CachedAppVisuals(
                    squareIcon = cachedIcon,
                    isFullBleedSquare = isFullBleed,
                    tvBanner = cachedBanner
                )
            }
        }

        val appRes = runCatching { pm.getResourcesForApplication(pkg) }.getOrNull()

        // 1. Square icon supersampled for crisp 1080p/4K dock tiles (192x192 target)
        val iconResId = ri.activityInfo.icon.takeIf { it != 0 }
            ?: ri.activityInfo.applicationInfo.icon
        val rawIcon = loadHighDensityDrawable(appRes, iconResId)
            ?: runCatching { ri.loadIcon(pm) }.getOrNull()
            ?: runCatching { pm.getApplicationIcon(pkg) }.getOrNull()

        val (squareIcon, isFullBleed) = rawIcon?.let { renderSquareIcon(it) } ?: (null to false)

        // 2. Wide 16:9 TV banner supersampled (400x225 target)
        val bannerResId = ri.activityInfo.bannerResource.takeIf { it != 0 }
            ?: ri.activityInfo.applicationInfo.banner
        val rawBanner = loadHighDensityDrawable(appRes, bannerResId)
            ?: runCatching { ri.activityInfo.loadBanner(pm) }.getOrNull()
            ?: runCatching { pm.getApplicationBanner(pkg) }.getOrNull()

        val tvBanner = rawBanner?.let { renderBannerBitmap(it) }

        // Persist rendered assets to disk cache for instant cold boot
        runCatching {
            diskCacheDir.mkdirs()
            val prefix = "${safePkg}_"
            val currentPrefix = "${key}_"
            diskCacheDir.listFiles()?.forEach { file ->
                if (file.name.startsWith(prefix) && !file.name.startsWith(currentPrefix)) {
                    file.delete()
                }
            }
            if (squareIcon != null) {
                val targetIconFile = if (isFullBleed) iconFbFile else iconFile
                FileOutputStream(targetIconFile).use { out ->
                    squareIcon.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
            if (tvBanner != null) {
                FileOutputStream(bannerFile).use { out ->
                    tvBanner.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                if (noBannerMarker.exists()) noBannerMarker.delete()
            } else {
                if (!noBannerMarker.exists()) noBannerMarker.createNewFile()
            }
        }

        return CachedAppVisuals(
            squareIcon = squareIcon?.asImageBitmap(),
            isFullBleedSquare = isFullBleed,
            tvBanner = tvBanner?.asImageBitmap()
        )
    }

    private fun loadHighDensityDrawable(res: android.content.res.Resources?, resId: Int): Drawable? {
        if (res == null || resId == 0) return null
        return runCatching {
            res.getDrawableForDensity(resId, DisplayMetrics.DENSITY_XXHIGH, null)
        }.getOrNull() ?: runCatching {
            res.getDrawableForDensity(resId, DisplayMetrics.DENSITY_XHIGH, null)
        }.getOrNull()
    }

    private fun renderSquareIcon(drawable: Drawable): Pair<Bitmap?, Boolean> = runCatching {
        val size = 192
        if (drawable is AdaptiveIconDrawable) {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val bg = drawable.background
            val fg = drawable.foreground
            val pad = (size * 0.16f).toInt()
            bg?.let {
                it.setBounds(-pad, -pad, size + pad, size + pad)
                it.draw(canvas)
            }
            fg?.let {
                it.setBounds(-pad, -pad, size + pad, size + pad)
                it.draw(canvas)
            }
            bmp to (bg != null)
        } else {
            val bmp = renderAspectBitmap(drawable, maxW = 256, maxH = 256, vectorW = size, vectorH = size)
            bmp to false
        }
    }.getOrDefault(null to false)

    private fun renderBannerBitmap(drawable: Drawable): Bitmap? = runCatching {
        renderAspectBitmap(drawable, maxW = 400, maxH = 225, vectorW = 400, vectorH = 225)
    }.getOrNull()

    private fun renderAspectBitmap(
        drawable: Drawable,
        maxW: Int,
        maxH: Int,
        vectorW: Int,
        vectorH: Int
    ): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
            val src = drawable.bitmap
            val scale = minOf(maxW.toFloat() / src.width, maxH.toFloat() / src.height, 1f)
            val outW = (src.width * scale).toInt().coerceAtLeast(1)
            val outH = (src.height * scale).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(src, null, Rect(0, 0, outW, outH), paint)
            return bmp
        }

        val iw = drawable.intrinsicWidth
        val ih = drawable.intrinsicHeight
        val (outW, outH) = if (iw > 0 && ih > 0) {
            val fitScale = minOf(vectorW.toFloat() / iw, vectorH.toFloat() / ih)
            val w = (iw * fitScale).toInt().coerceAtLeast(1)
            val h = (ih * fitScale).toInt().coerceAtLeast(1)
            w to h
        } else {
            vectorW to vectorH
        }
        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, outW, outH)
        drawable.draw(canvas)
        return bmp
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

    companion object {
        fun cacheKeyFor(packageName: String, lastUpdateTime: Long): String {
            val safePkg = packageName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            return "${safePkg}_${lastUpdateTime}"
        }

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
