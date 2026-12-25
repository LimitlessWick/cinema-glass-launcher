package com.cinemaglass.launcher.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.KeyEvent
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.service.HomeOverrideAccessibilityService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SystemController(
    private val context: Context,
    private val prefsRepo: PreferencesRepository
) {
    fun launchVoiceSearch(): Boolean {
        val candidates = listOf(
            Intent(Intent.ACTION_ASSIST),
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            },
            Intent("android.search.action.GLOBAL_SEARCH")
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    fun openWifiSettings(): Boolean = startSettings(Settings.ACTION_WIFI_SETTINGS)

    fun openBluetoothSettings(): Boolean = startSettings(Settings.ACTION_BLUETOOTH_SETTINGS)

    fun openDisplaySettings(): Boolean = startSettings(Settings.ACTION_DISPLAY_SETTINGS)

    fun openTvSettings(): Boolean = startSettings(Settings.ACTION_SETTINGS)

    fun openAccessibilitySettings(): Boolean = startSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    fun openScreensaverSettings(): Boolean =
        startSettings(Settings.ACTION_DREAM_SETTINGS) || startSettings(Settings.ACTION_DISPLAY_SETTINGS)

    fun getAudioState(): AudioState = runCatching {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return AudioState()
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val vol = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
        val muted = am.isStreamMute(AudioManager.STREAM_MUSIC)
        AudioState(volume = vol, maxVolume = maxVol, isMuted = muted)
    }.getOrDefault(AudioState())

    fun adjustVolume(delta: Int): AudioState {
        if (delta == 0) return getAudioState()
        val dir = if (delta > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@runCatching
            repeat(kotlin.math.abs(delta)) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, 0)
            }
        }
        return getAudioState()
    }

    fun toggleMute(): AudioState {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@runCatching
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0)
        }
        return getAudioState()
    }

    fun triggerSystemDream(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            setClassName("com.android.systemui", "com.android.systemui.Somnambulator")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun playUiSound(isSelect: Boolean = false) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@runCatching
            val effect = if (isSelect) AudioManager.FX_KEY_CLICK else AudioManager.FX_FOCUS_NAVIGATION_RIGHT
            am.playSoundEffect(effect, 0.35f)
        }
    }

    fun isMediaPlaying(): Boolean = runCatching {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        am.isMusicActive
    }.getOrDefault(false)

    fun dispatchMediaKey(keyCode: Int): Boolean = runCatching {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        true
    }.getOrDefault(false)

    fun isAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(context, HomeOverrideAccessibilityService::class.java)
            .flattenToString()
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(":").any { it.equals(expected, ignoreCase = true) }
    }

    fun queryHdmiInputs(): List<TvInputItem> {
        val tim = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager ?: return emptyList()
        return runCatching {
            tim.tvInputList
                .filter { it.isPassthroughInput && !it.isHidden(context) }
                .map { info ->
                    val label = info.loadCustomLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                        ?: info.loadLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                        ?: info.id.substringAfterLast('/')
                    val type = when (info.type) {
                        TvInputInfo.TYPE_HDMI -> "HDMI"
                        TvInputInfo.TYPE_COMPOSITE, TvInputInfo.TYPE_COMPONENT -> "AV"
                        TvInputInfo.TYPE_TUNER -> "TUNER"
                        else -> "INPUT"
                    }
                    TvInputItem(id = info.id, label = label, typeLabel = type)
                }
                .sortedWith(compareBy({ it.typeLabel != "HDMI" }, { it.label.lowercase() }))
        }.getOrDefault(emptyList())
    }

    fun launchInput(inputId: String): Boolean {
        val uri = TvContract.buildChannelUriForPassthroughInput(inputId)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openStockGoogleTv(): Boolean {
        // Allow 15 seconds to use stock Google TV without Accessibility intercepting it.
        prefsRepo.setBypassStockUntil(System.currentTimeMillis() + 15_000L)
        val pm = context.packageManager
        val stockPackages = listOf(
            "com.google.android.apps.tv.launcherx",
            "com.google.android.tvlauncher"
        )
        for (pkg in stockPackages) {
            val intent = pm.getLeanbackLaunchIntentForPackage(pkg)
                ?: pm.getLaunchIntentForPackage(pkg)
                ?: Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    setPackage(pkg)
                }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    fun observeNetworkStatus(): Flow<NetworkStatus> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(NetworkStatus.OFFLINE)
            awaitClose {}
            return@callbackFlow
        }

        fun currentStatus(): NetworkStatus {
            val active = cm.activeNetwork ?: return NetworkStatus.OFFLINE
            val caps = cm.getNetworkCapabilities(active) ?: return NetworkStatus.OFFLINE
            return when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkStatus.ETHERNET
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.WIFI
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkStatus.WIFI
                else -> NetworkStatus.OFFLINE
            }
        }

        trySend(currentStatus())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(currentStatus())
            }
            override fun onLost(network: Network) {
                trySend(currentStatus())
            }
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(currentStatus())
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching { cm.registerNetworkCallback(request, callback) }
        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }

    private fun startSettings(action: String): Boolean {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openLiveTv(installedApps: List<com.cinemaglass.launcher.model.TvApp>): Boolean {
        val tuner = queryHdmiInputs().firstOrNull { it.typeLabel == "TUNER" }
        if (tuner != null && launchInput(tuner.id)) {
            return true
        }
        val pm = context.packageManager
        val priorityPackages = listOf(
            "com.google.android.tv",
            "com.google.android.youtube.tvunplugged",
            "tv.pluto.android",
            "com.plexapp.android",
            "com.tubitv",
            "com.sling",
            "com.hisense.livetv"
        )
        val liveCandidates = (priorityPackages + installedApps
            .filter { isLiveTvApp(it.packageName, it.label) }
            .map { it.packageName })
            .distinct()

        for (pkg in liveCandidates) {
            val intent = pm.getLeanbackLaunchIntentForPackage(pkg)
                ?: pm.getLaunchIntentForPackage(pkg)
                ?: continue
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return openStockGoogleTv()
    }

    companion object {
        private val LIVE_TV_PACKAGES = setOf(
            "com.google.android.tv",
            "com.google.android.youtube.tvunplugged",
            "tv.pluto.android",
            "com.tubitv",
            "com.plexapp.android",
            "com.sling",
            "com.philo.philo.google",
            "com.fubo.firetv.screen",
            "com.fubo.mobile",
            "com.att.tv",
            "com.directv.stream",
            "com.xumo.xumo",
            "com.haystack.android",
            "com.peacocktv.peacockandroid",
            "com.cbs.ott",
            "com.hulu.livingroomplus",
            "com.hulu.plus",
            "com.localnow.tv"
        )

        private val LIVE_TV_KEYWORDS = listOf(
            "live tv",
            "live channels",
            "youtube tv",
            "pluto",
            "tubi",
            "plex",
            "sling",
            "philo",
            "fubo",
            "directv",
            "xumo",
            "haystack",
            "local now",
            "freevee",
            "antenna",
            "tuner"
        )

        fun isLiveTvApp(packageName: String, label: String): Boolean {
            val pkg = packageName.lowercase()
            if (pkg in LIVE_TV_PACKAGES) return true
            val name = label.lowercase()
            return LIVE_TV_KEYWORDS.any { name.contains(it) }
        }
    }
}
