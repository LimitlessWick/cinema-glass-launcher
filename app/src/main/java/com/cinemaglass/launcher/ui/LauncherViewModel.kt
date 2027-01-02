package com.cinemaglass.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cinemaglass.launcher.data.AppRepository
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.data.UpdateRepository
import com.cinemaglass.launcher.data.WatchNextRepository
import com.cinemaglass.launcher.data.WeatherRepository
import android.view.KeyEvent
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.DayPhase
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import com.cinemaglass.launcher.model.WeatherCondition
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.system.SystemController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class LauncherUiState(
    val allApps: List<TvApp> = emptyList(),
    val visibleApps: List<TvApp> = emptyList(),
    val hiddenApps: List<TvApp> = emptyList(),
    val pinnedApps: List<TvApp> = emptyList(),
    val recentApps: List<TvApp> = emptyList(),
    val filteredDrawerApps: List<TvApp> = emptyList(),
    val liveTvApps: List<TvApp> = emptyList(),
    val watchNextState: WatchNextState = WatchNextState.Empty,
    val watchNextItems: List<WatchNextItem> = emptyList(),
    val watchNextByPackage: Map<String, WatchNextItem> = emptyMap(),
    val prefs: LauncherPrefs = LauncherPrefs(),
    val networkStatus: NetworkStatus = NetworkStatus.WIFI,
    val accessibilityEnabled: Boolean = false,
    val hdmiInputs: List<TvInputItem> = emptyList(),
    val tunerInputs: List<TvInputItem> = emptyList(),
    val activeTab: LauncherTab = LauncherTab.HOME,
    val appsFilter: AppsFilter = AppsFilter.ALL,
    val searchOpen: Boolean = false,
    val searchQuery: String = "",
    val settingsOpen: Boolean = false,
    val appOptionsTarget: TvApp? = null,
    val detailsTarget: WatchNextItem? = null,
    val reorderingPackage: String? = null,
    val sleepTimerMinutesLeft: Int? = null,
    val sleepBlankActive: Boolean = false,
    val ambientScreensaverActive: Boolean = false,
    val dockFocusRequestTick: Long = 0L,
    val toastMessage: String? = null,
    val currentVersionName: String = "4.2.0",
    val updateState: UpdateState = UpdateState.Idle
) {
    val activeDockStyle: DockStyle
        get() = DockStyle.fromId(prefs.dockStyle)
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val appRepo = AppRepository(application)
    private val watchNextRepo = WatchNextRepository(application)
    private val updateRepo = UpdateRepository(application)
    private val weatherRepo = WeatherRepository()
    private val systemController = SystemController(application, prefsRepo)

    private val _uiState = MutableStateFlow(
        LauncherUiState(currentVersionName = updateRepo.currentVersionName())
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    // High-frequency isolated flows so D-pad focus hops, clock ticks, weather, volume, day phase & media never recompose root
    private val _focusedApp = MutableStateFlow<TvApp?>(null)
    val focusedApp: StateFlow<TvApp?> = _focusedApp.asStateFlow()

    private val _clockText = MutableStateFlow("")
    val clockText: StateFlow<String> = _clockText.asStateFlow()

    private val _screensaverClockText = MutableStateFlow("")
    val screensaverClockText: StateFlow<String> = _screensaverClockText.asStateFlow()

    private val _dateText = MutableStateFlow("")
    val dateText: StateFlow<String> = _dateText.asStateFlow()

    private val _shortDateText = MutableStateFlow("")
    val shortDateText: StateFlow<String> = _shortDateText.asStateFlow()

    private val _weather = MutableStateFlow<WeatherInfo?>(null)
    val weather: StateFlow<WeatherInfo?> = _weather.asStateFlow()

    private val _audioState = MutableStateFlow(systemController.getAudioState())
    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    private val _dayPhase = MutableStateFlow(
        DayPhase.fromHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    )
    val dayPhase: StateFlow<DayPhase> = _dayPhase.asStateFlow()

    private val _isMediaPlaying = MutableStateFlow(systemController.isMediaPlaying())
    val isMediaPlaying: StateFlow<Boolean> = _isMediaPlaying.asStateFlow()

    @Volatile
    var lastFocusedDockPkg: String? = null
        private set

    @Volatile
    private var lastUpdateCheckMs: Long = 0L

    @Volatile
    private var lastWeatherFetchMs: Long = 0L

    @Volatile
    private var lastInteractionMs: Long = System.currentTimeMillis()

    @Volatile
    private var sleepEndEpochMs: Long? = null

    @Volatile
    private var dreamTriggeredAtMs: Long = 0L

    private var initialDockFocusSent: Boolean = false
    private var toastClearJob: Job? = null
    private var pendingUpdateFile: File? = null

    init {
        updateRepo.cleanupOldUpdates()

        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                updateStateRecomputed { it.copy(prefs = prefs) }
                updateClock(prefs.use24HourClock)
            }
        }
        viewModelScope.launch {
            systemController.observeNetworkStatus().collect { status ->
                _uiState.update { it.copy(networkStatus = status) }
            }
        }
        viewModelScope.launch {
            refreshAll()
            delay(2500L)
            val s = _uiState.value
            if (s.prefs.autoCheckUpdates) {
                checkForUpdates(manual = false)
            }
            if (s.prefs.showWeather) {
                refreshWeather(force = false)
            }
        }
        viewModelScope.launch {
            appRepo.observePackageChanges().collect {
                refreshAppsAndWatchNext()
            }
        }
        // Lightweight clock, day-phase, idle screensaver, sleep timer, weather (30m) & OTA update (6h) ticker
        viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                updateClock(state.prefs.use24HourClock)

                val now = System.currentTimeMillis()

                // Check in-app idle screensaver timeout (only when on Home with no open overlays)
                val idleMin = state.prefs.idleScreensaverMinutes
                if (idleMin > 0 &&
                    !state.ambientScreensaverActive &&
                    !state.sleepBlankActive &&
                    !state.settingsOpen &&
                    !state.searchOpen &&
                    state.appOptionsTarget == null &&
                    state.detailsTarget == null &&
                    state.reorderingPackage == null &&
                    state.activeTab == LauncherTab.HOME &&
                    now - lastInteractionMs >= idleMin * 60_000L
                ) {
                    _uiState.update { it.copy(ambientScreensaverActive = true) }
                }

                val endMs = sleepEndEpochMs
                if (endMs != null) {
                    val remainingMs = endMs - now
                    if (remainingMs <= 0L) {
                        sleepEndEpochMs = null
                        dreamTriggeredAtMs = now
                        _uiState.update {
                            it.copy(
                                sleepTimerMinutesLeft = null,
                                sleepBlankActive = true,
                                ambientScreensaverActive = false,
                                reorderingPackage = null,
                                settingsOpen = false,
                                searchOpen = false,
                                appOptionsTarget = null,
                                detailsTarget = null
                            )
                        }
                        systemController.triggerSystemDream()
                    } else {
                        val minsLeft = ((remainingMs + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
                        if (state.sleepTimerMinutesLeft != minsLeft) {
                            _uiState.update { it.copy(sleepTimerMinutesLeft = minsLeft) }
                        }
                    }
                }

                if (state.prefs.showWeather &&
                    state.networkStatus != NetworkStatus.OFFLINE &&
                    now - lastWeatherFetchMs > WEATHER_REFRESH_INTERVAL_MS
                ) {
                    refreshWeather(force = false)
                }

                if (state.prefs.autoCheckUpdates &&
                    now - lastUpdateCheckMs > UPDATE_CHECK_INTERVAL_MS
                ) {
                    checkForUpdates(manual = false)
                }
                delay(15_000L)
            }
        }
    }

    private fun updateStateRecomputed(transform: (LauncherUiState) -> LauncherUiState) {
        _uiState.update { current -> recompute(transform(current)) }
    }

    private fun recompute(state: LauncherUiState): LauncherUiState {
        val hidden = state.prefs.hiddenPackages
        val visible = state.allApps.filterNot { it.packageName in hidden }
        val hiddenList = state.allApps.filter { it.packageName in hidden }
        val byPkg = visible.associateBy { it.packageName }
        val pinned = state.prefs.pinnedPackages.mapNotNull { byPkg[it] }
        val recent = state.prefs.recentPackages.mapNotNull { byPkg[it] }.take(4)
        val filtered = when (state.appsFilter) {
            AppsFilter.ALL -> visible
            AppsFilter.TV -> visible.filter { it.isLeanback }
            AppsFilter.SIDELOADED -> visible.filter { !it.isLeanback }
        }
        val liveApps = visible.filter { SystemController.isLiveTvApp(it.packageName, it.label) }
        val tuners = state.hdmiInputs.filter { it.typeLabel == "TUNER" }
        val wnItems = (state.watchNextState as? WatchNextState.Loaded)?.items.orEmpty()
        val wnByPkg = linkedMapOf<String, WatchNextItem>()
        for (item in wnItems) {
            if (item.providerPackage.isNotBlank() && !wnByPkg.containsKey(item.providerPackage)) {
                wnByPkg[item.providerPackage] = item
            }
        }

        return state.copy(
            visibleApps = visible,
            hiddenApps = hiddenList,
            pinnedApps = pinned,
            recentApps = recent,
            filteredDrawerApps = filtered,
            liveTvApps = liveApps,
            tunerInputs = tuners,
            watchNextItems = wnItems,
            watchNextByPackage = wnByPkg
        )
    }

    fun onResume() {
        lastInteractionMs = System.currentTimeMillis()
        _audioState.value = systemController.getAudioState()
        _isMediaPlaying.value = systemController.isMediaPlaying()
        if (_uiState.value.sleepBlankActive && System.currentTimeMillis() - dreamTriggeredAtMs > 5_000L) {
            wakeFromSleep()
        }
        viewModelScope.launch {
            val inputs = systemController.queryHdmiInputs()
            val acc = systemController.isAccessibilityServiceEnabled()
            updateStateRecomputed { it.copy(accessibilityEnabled = acc, hdmiInputs = inputs) }
            refreshWatchNext()

            val currentUpdate = _uiState.value.updateState
            if (currentUpdate is UpdateState.NeedsPermission && updateRepo.canInstallPackages()) {
                val file = pendingUpdateFile
                _uiState.update { it.copy(updateState = UpdateState.Available(currentUpdate.info)) }
                if (file != null && file.exists()) {
                    updateRepo.launchApkInstaller(file)
                }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            refreshAppsAndWatchNext()
            val inputs = systemController.queryHdmiInputs()
            val acc = systemController.isAccessibilityServiceEnabled()
            updateStateRecomputed { it.copy(accessibilityEnabled = acc, hdmiInputs = inputs) }
        }
    }

    private suspend fun refreshAppsAndWatchNext() {
        val apps = appRepo.loadInstalledApps()
        val currentPrefs = _uiState.value.prefs
        if (!currentPrefs.dockSeeded && apps.isNotEmpty()) {
            val defaults = appRepo.pickDefaultDockPackages(apps, maxCount = 10)
            prefsRepo.seedPinnedIfEmpty(defaults)
        }
        updateStateRecomputed { it.copy(allApps = apps) }
        if (_focusedApp.value == null) {
            val s = _uiState.value
            val initial = s.pinnedApps.firstOrNull() ?: s.visibleApps.firstOrNull()
            _focusedApp.value = initial
            if (initial != null && initial.packageName in s.prefs.pinnedPackages) {
                lastFocusedDockPkg = initial.packageName
            }
        }
        if (!initialDockFocusSent && apps.isNotEmpty() && _uiState.value.activeTab == LauncherTab.HOME) {
            initialDockFocusSent = true
            _uiState.update { it.copy(dockFocusRequestTick = it.dockFocusRequestTick + 1L) }
        }
        refreshWatchNext(apps)
    }

    private suspend fun refreshWatchNext(apps: List<TvApp> = _uiState.value.allApps) {
        val labels = apps.associate { it.packageName to it.label }
        val wn = watchNextRepo.loadWatchNext(labels)
        updateStateRecomputed { it.copy(watchNextState = wn) }
    }

    private fun refreshWeather(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastWeatherFetchMs < WEATHER_REFRESH_INTERVAL_MS) return
        lastWeatherFetchMs = now
        viewModelScope.launch {
            val info = weatherRepo.fetchCurrentWeather()
            if (info != null) {
                _weather.value = info
                prefsRepo.cacheWeatherForDream(info.tempF, weatherConditionLabel(info.condition))
            }
        }
    }

    private fun updateClock(use24h: Boolean) {
        val now = Date()
        val fmt = if (use24h) "HH:mm" else "h:mm a"
        val timeStr = SimpleDateFormat(fmt, Locale.getDefault()).format(now)
        if (_clockText.value != timeStr) {
            _clockText.value = timeStr
        }
        val saverFmt = if (use24h) "HH:mm" else "h:mm"
        val saverStr = SimpleDateFormat(saverFmt, Locale.getDefault()).format(now)
        if (_screensaverClockText.value != saverStr) {
            _screensaverClockText.value = saverStr
        }
        val dateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
        if (_dateText.value != dateStr) {
            _dateText.value = dateStr
        }
        val shortDate = SimpleDateFormat("EEE · MMM d", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
        if (_shortDateText.value != shortDate) {
            _shortDateText.value = shortDate
        }
        val phase = DayPhase.fromHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
        if (_dayPhase.value != phase) {
            _dayPhase.value = phase
        }
    }

    fun checkForUpdates(manual: Boolean) {
        if (_uiState.value.updateState is UpdateState.Checking ||
            _uiState.value.updateState is UpdateState.Downloading
        ) return
        lastUpdateCheckMs = System.currentTimeMillis()
        viewModelScope.launch {
            if (manual) {
                _uiState.update { it.copy(updateState = UpdateState.Checking) }
            }
            val result = updateRepo.checkForUpdate()
            result.onSuccess { info ->
                if (info != null) {
                    _uiState.update { it.copy(updateState = UpdateState.Available(info)) }
                    if (manual) showToast("Update v${info.versionName} available")
                } else {
                    _uiState.update { it.copy(updateState = UpdateState.UpToDate) }
                    if (manual) showToast("Cinema Glass is up to date")
                }
            }.onFailure { err ->
                if (manual) {
                    val msg = if (err is kotlinx.coroutines.TimeoutCancellationException) {
                        "Timed out"
                    } else {
                        err.message ?: "Network error"
                    }
                    _uiState.update { it.copy(updateState = UpdateState.Error(msg)) }
                    showToast("Update check failed: $msg")
                }
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val info = when (val s = _uiState.value.updateState) {
            is UpdateState.Available -> s.info
            is UpdateState.NeedsPermission -> s.info
            else -> return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(updateState = UpdateState.Downloading(info, 0f)) }
            val result = updateRepo.downloadApk(info) { progress ->
                _uiState.update { it.copy(updateState = UpdateState.Downloading(info, progress)) }
            }
            result.onSuccess { apkFile ->
                pendingUpdateFile = apkFile
                if (!updateRepo.canInstallPackages()) {
                    _uiState.update { it.copy(updateState = UpdateState.NeedsPermission(info)) }
                    showToast("Allow Cinema Glass to install updates")
                    updateRepo.openInstallPermissionSettings()
                } else {
                    _uiState.update { it.copy(updateState = UpdateState.Available(info)) }
                    if (!updateRepo.launchApkInstaller(apkFile)) {
                        showToast("Could not launch installer")
                    }
                }
            }.onFailure { err ->
                val msg = err.message ?: "Download failed"
                _uiState.update { it.copy(updateState = UpdateState.Error(msg)) }
                showToast("Update download failed: $msg")
            }
        }
    }

    fun openInstallPermissionSettings() {
        updateRepo.openInstallPermissionSettings()
    }

    fun selectTab(tab: LauncherTab, moveFocusToContent: Boolean = false) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                searchOpen = false,
                settingsOpen = false,
                appOptionsTarget = null,
                detailsTarget = null,
                reorderingPackage = null,
                dockFocusRequestTick = if (tab == LauncherTab.HOME && moveFocusToContent) {
                    it.dockFocusRequestTick + 1L
                } else {
                    it.dockFocusRequestTick
                }
            )
        }
        if (tab == LauncherTab.INPUTS || tab == LauncherTab.LIVE) {
            viewModelScope.launch {
                val inputs = systemController.queryHdmiInputs()
                updateStateRecomputed { it.copy(hdmiInputs = inputs) }
            }
        }
    }

    fun setAppsFilter(filter: AppsFilter) {
        updateStateRecomputed { it.copy(appsFilter = filter) }
    }

    fun focusApp(app: TvApp) {
        if (_focusedApp.value?.packageName != app.packageName) {
            _focusedApp.value = app
        }
        if (app.packageName in _uiState.value.prefs.pinnedPackages) {
            lastFocusedDockPkg = app.packageName
        }
    }

    fun requestDockFocus() {
        _uiState.update { it.copy(dockFocusRequestTick = it.dockFocusRequestTick + 1L) }
    }

    fun launchApp(app: TvApp) {
        _uiState.update {
            it.copy(
                searchOpen = false,
                settingsOpen = false,
                appOptionsTarget = null,
                reorderingPackage = null
            )
        }
        if (appRepo.launchApp(app.packageName)) {
            viewModelScope.launch { prefsRepo.recordRecentApp(app.packageName) }
        } else {
            showToast("Could not open ${app.label}")
        }
    }

    fun openAppInfo(app: TvApp) {
        appRepo.openAppInfo(app.packageName)
        _uiState.update { it.copy(appOptionsTarget = null, settingsOpen = false) }
    }

    fun launchWatchNext(item: WatchNextItem) {
        _uiState.update { it.copy(detailsTarget = null, searchOpen = false, reorderingPackage = null) }
        if (watchNextRepo.launchWatchNext(item)) {
            if (item.providerPackage.isNotBlank()) {
                viewModelScope.launch { prefsRepo.recordRecentApp(item.providerPackage) }
            }
        } else {
            showToast("Could not resume ${item.title}")
        }
    }

    fun openAppOptions(app: TvApp) {
        _uiState.update { it.copy(appOptionsTarget = app, reorderingPackage = null) }
    }

    fun openDetails(item: WatchNextItem) {
        _uiState.update { it.copy(detailsTarget = item) }
    }

    fun toggleSearch(open: Boolean) {
        _uiState.update {
            it.copy(
                searchOpen = open,
                searchQuery = if (open) it.searchQuery else "",
                settingsOpen = if (open) false else it.settingsOpen,
                appOptionsTarget = null,
                detailsTarget = null,
                reorderingPackage = null,
                dockFocusRequestTick = if (!open && it.activeTab == LauncherTab.HOME) {
                    it.dockFocusRequestTick + 1L
                } else {
                    it.dockFocusRequestTick
                }
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSettings(open: Boolean) {
        if (open) {
            _audioState.value = systemController.getAudioState()
            _isMediaPlaying.value = systemController.isMediaPlaying()
        }
        _uiState.update {
            it.copy(
                settingsOpen = open,
                searchOpen = if (open) false else it.searchOpen,
                appOptionsTarget = null,
                detailsTarget = null,
                reorderingPackage = null,
                accessibilityEnabled = if (open) systemController.isAccessibilityServiceEnabled() else it.accessibilityEnabled,
                dockFocusRequestTick = if (!open && it.activeTab == LauncherTab.HOME) {
                    it.dockFocusRequestTick + 1L
                } else {
                    it.dockFocusRequestTick
                }
            )
        }
    }

    fun dismissOverlays(): Boolean {
        val s = _uiState.value
        return when {
            s.sleepBlankActive -> { wakeFromSleep(); true }
            s.ambientScreensaverActive -> { dismissAmbientScreensaver(); true }
            s.reorderingPackage != null -> { finishReordering(); true }
            s.appOptionsTarget != null -> {
                _uiState.update {
                    it.copy(
                        appOptionsTarget = null,
                        dockFocusRequestTick = if (it.activeTab == LauncherTab.HOME) it.dockFocusRequestTick + 1L else it.dockFocusRequestTick
                    )
                }
                true
            }
            s.detailsTarget != null -> {
                _uiState.update {
                    it.copy(
                        detailsTarget = null,
                        dockFocusRequestTick = if (it.activeTab == LauncherTab.HOME) it.dockFocusRequestTick + 1L else it.dockFocusRequestTick
                    )
                }
                true
            }
            s.searchOpen -> { toggleSearch(false); true }
            s.settingsOpen -> { toggleSettings(false); true }
            s.activeTab != LauncherTab.HOME -> { selectTab(LauncherTab.HOME, moveFocusToContent = true); true }
            else -> false
        }
    }

    fun startReordering(pkg: String) {
        lastFocusedDockPkg = pkg
        _uiState.update {
            it.copy(
                appOptionsTarget = null,
                activeTab = LauncherTab.HOME,
                reorderingPackage = pkg,
                dockFocusRequestTick = it.dockFocusRequestTick + 1L
            )
        }
    }

    fun finishReordering() {
        _uiState.update {
            it.copy(
                reorderingPackage = null,
                dockFocusRequestTick = it.dockFocusRequestTick + 1L
            )
        }
        showToast("Dock order saved")
    }

    fun togglePinned(pkg: String, label: String) = viewModelScope.launch {
        val wasPinned = pkg in _uiState.value.prefs.pinnedPackages
        prefsRepo.togglePinned(pkg)
        _uiState.update {
            it.copy(
                appOptionsTarget = null,
                reorderingPackage = if (wasPinned && it.reorderingPackage == pkg) null else it.reorderingPackage,
                dockFocusRequestTick = if (it.activeTab == LauncherTab.HOME) it.dockFocusRequestTick + 1L else it.dockFocusRequestTick
            )
        }
        showToast(if (wasPinned) "Removed $label from dock" else "Pinned $label to dock")
    }

    fun reorderPinned(pkg: String, direction: Int) {
        // Optimistic update so rapid D-pad Left/Right/Up/Down moves tiles instantaneously at 60fps
        updateStateRecomputed { s ->
            val updated = PreferencesRepository.reorderPinnedList(s.prefs.pinnedPackages, pkg, direction)
            s.copy(prefs = s.prefs.copy(pinnedPackages = updated))
        }
        viewModelScope.launch {
            prefsRepo.reorderPinned(pkg, direction)
        }
    }

    fun fillHomeWallToTen() = viewModelScope.launch {
        val s = _uiState.value
        val current = s.prefs.pinnedPackages
        if (current.size >= 10) return@launch
        val extras = appRepo.pickDefaultDockPackages(s.visibleApps, maxCount = 10)
            .filterNot { it in current }
        val remaining = (10 - current.size).coerceAtLeast(0)
        val toAdd = (extras + s.visibleApps.map { it.packageName }.filterNot { it in current || it in extras })
            .take(remaining)
        for (pkg in toAdd) {
            prefsRepo.togglePinned(pkg)
        }
        if (toAdd.isNotEmpty()) {
            showToast("Filled Home Wall to ${current.size + toAdd.size} apps")
        }
    }

    fun toggleHidden(pkg: String, label: String) = viewModelScope.launch {
        val wasHidden = pkg in _uiState.value.prefs.hiddenPackages
        prefsRepo.toggleHidden(pkg)
        _uiState.update {
            it.copy(
                appOptionsTarget = null,
                reorderingPackage = if (!wasHidden && it.reorderingPackage == pkg) null else it.reorderingPackage,
                dockFocusRequestTick = if (it.activeTab == LauncherTab.HOME) it.dockFocusRequestTick + 1L else it.dockFocusRequestTick
            )
        }
        showToast(if (wasHidden) "Restored $label" else "Hidden $label")
    }

    fun adjustVolume(delta: Int) {
        _audioState.value = systemController.adjustVolume(delta)
    }

    fun toggleMute() {
        _audioState.value = systemController.toggleMute()
    }

    fun cycleSleepTimer() {
        val next = nextSleepTimerMinutes(_uiState.value.sleepTimerMinutesLeft)
        sleepEndEpochMs = next?.let { System.currentTimeMillis() + it * 60_000L }
        _uiState.update { it.copy(sleepTimerMinutesLeft = next) }
        showToast(if (next != null) "Sleep timer: $next min" else "Sleep timer off")
    }

    fun wakeFromSleep() {
        _uiState.update {
            it.copy(
                sleepBlankActive = false,
                dockFocusRequestTick = it.dockFocusRequestTick + 1L
            )
        }
    }

    fun setDockStyle(style: DockStyle) = viewModelScope.launch {
        prefsRepo.setDockStyle(style.id)
        showToast("Dock style: ${style.label}")
    }

    fun setAutoCheckUpdates(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoCheckUpdates(enabled)
        showToast(if (enabled) "Auto-check updates on" else "Auto-check updates off")
    }

    fun setUse24HourClock(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setUse24HourClock(enabled)
    }

    fun setHomeOverrideEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setHomeOverrideEnabled(enabled)
        showToast(if (enabled) "Home override active" else "Home override paused")
    }

    fun setAutoSwitchTabs(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoSwitchTabs(enabled)
        showToast(if (enabled) "Auto-switch tabs on" else "Auto-switch tabs off")
    }

    fun setOledBackdrop(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setOledBackdrop(enabled)
        showToast(if (enabled) "Backdrop: OLED Black" else "Backdrop: Twilight")
    }

    fun noteUserInteraction() {
        lastInteractionMs = System.currentTimeMillis()
    }

    fun playUiSound(isSelect: Boolean = false) {
        if (_uiState.value.prefs.uiSoundsEnabled) {
            systemController.playUiSound(isSelect)
        }
    }

    fun startAmbientScreensaver() {
        lastInteractionMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                ambientScreensaverActive = true,
                settingsOpen = false,
                searchOpen = false,
                appOptionsTarget = null,
                detailsTarget = null,
                reorderingPackage = null
            )
        }
    }

    fun dismissAmbientScreensaver() {
        lastInteractionMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                ambientScreensaverActive = false,
                dockFocusRequestTick = it.dockFocusRequestTick + 1L
            )
        }
    }

    fun cycleIdleScreensaver() = viewModelScope.launch {
        val next = nextIdleScreensaverMinutes(_uiState.value.prefs.idleScreensaverMinutes)
        prefsRepo.setIdleScreensaverMinutes(next)
        lastInteractionMs = System.currentTimeMillis()
        showToast(if (next > 0) "Idle screensaver: ${next}m" else "Idle screensaver off")
    }

    fun setUiSoundsEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setUiSoundsEnabled(enabled)
        if (enabled) systemController.playUiSound(isSelect = true)
        showToast(if (enabled) "UI click sounds on" else "UI click sounds off")
    }

    fun setAutoDayNightTint(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoDayNightTint(enabled)
        showToast(if (enabled) "Auto day/night tint on" else "Auto day/night tint off")
    }

    fun setMonochromeIdleCards(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setMonochromeIdleCards(enabled)
    }

    fun setAmbientGlowFollowsFocus(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAmbientGlowFollowsFocus(enabled)
    }

    fun mediaPlayPause() {
        systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        viewModelScope.launch {
            delay(180L)
            _isMediaPlaying.value = systemController.isMediaPlaying()
        }
    }

    fun mediaNext() {
        systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        viewModelScope.launch {
            delay(180L)
            _isMediaPlaying.value = systemController.isMediaPlaying()
        }
    }

    fun mediaPrevious() {
        systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        viewModelScope.launch {
            delay(180L)
            _isMediaPlaying.value = systemController.isMediaPlaying()
        }
    }

    fun setShowWeather(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setShowWeather(enabled)
        if (enabled && _weather.value == null) {
            refreshWeather(force = true)
        }
    }

    fun launchVoiceSearch() {
        toggleSearch(false)
        if (!systemController.launchVoiceSearch()) {
            showToast("Voice search not available on this device")
        }
    }

    fun openWifiSettings() { systemController.openWifiSettings() }
    fun openBluetoothSettings() { systemController.openBluetoothSettings() }
    fun openDisplaySettings() { systemController.openDisplaySettings() }
    fun openTvSettings() { systemController.openTvSettings() }
    fun openAccessibilitySettings() {
        if (!systemController.openAccessibilitySettings()) {
            showToast("Open TV Settings > Accessibility")
        }
    }

    fun launchInput(input: TvInputItem) {
        _uiState.update { it.copy(settingsOpen = false) }
        if (!systemController.launchInput(input.id)) {
            showToast("Could not switch to ${input.label}")
        }
    }

    fun openLiveTv() {
        _uiState.update { it.copy(settingsOpen = false) }
        if (!systemController.openLiveTv(_uiState.value.visibleApps)) {
            showToast("Could not open Live TV")
        }
    }

    fun openStockGoogleTv() {
        _uiState.update { it.copy(settingsOpen = false) }
        if (!systemController.openStockGoogleTv()) {
            showToast("Stock Google TV launcher not found")
        } else {
            showToast("Bypassing Home override for 15s")
        }
    }

    private fun showToast(msg: String) {
        toastClearJob?.cancel()
        _uiState.update { it.copy(toastMessage = msg) }
        toastClearJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    companion object {
        private const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
        private const val WEATHER_REFRESH_INTERVAL_MS = 30 * 60 * 1000L

        fun nextSleepTimerMinutes(currentMinutesLeft: Int?): Int? = when (currentMinutesLeft) {
            null -> 30
            in 1..30 -> 60
            in 31..60 -> 90
            else -> null
        }

        fun nextIdleScreensaverMinutes(currentMinutes: Int): Int = when (currentMinutes) {
            0 -> 5
            5 -> 10
            10 -> 15
            else -> 0
        }

        fun weatherConditionLabel(condition: WeatherCondition): String = when (condition) {
            WeatherCondition.CLEAR_DAY -> "Clear"
            WeatherCondition.CLEAR_NIGHT -> "Clear"
            WeatherCondition.PARTLY_CLOUDY -> "Partly Cloudy"
            WeatherCondition.CLOUDY -> "Cloudy"
            WeatherCondition.RAIN -> "Rain"
            WeatherCondition.SNOW -> "Snow"
            WeatherCondition.STORM -> "Storm"
        }
    }
}
