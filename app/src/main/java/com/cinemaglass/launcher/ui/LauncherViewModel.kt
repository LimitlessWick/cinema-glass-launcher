package com.cinemaglass.launcher.ui

import android.app.Application
import android.text.format.DateFormat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cinemaglass.launcher.data.AppRepository
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.data.UpdateRepository
import com.cinemaglass.launcher.data.WatchNextRepository
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import com.cinemaglass.launcher.system.SystemController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LauncherUiState(
    val allApps: List<TvApp> = emptyList(),
    val watchNextState: WatchNextState = WatchNextState.Empty,
    val prefs: LauncherPrefs = LauncherPrefs(),
    val networkStatus: NetworkStatus = NetworkStatus.WIFI,
    val accessibilityEnabled: Boolean = false,
    val hdmiInputs: List<TvInputItem> = emptyList(),
    val clockText: String = "",
    val ambientDateText: String = "",
    val activeTab: LauncherTab = LauncherTab.HOME,
    val appsFilter: AppsFilter = AppsFilter.ALL,
    val focusedWatchNext: WatchNextItem? = null,
    val focusedApp: TvApp? = null,
    val searchOpen: Boolean = false,
    val searchQuery: String = "",
    val settingsOpen: Boolean = false,
    val ambientActive: Boolean = false,
    val appOptionsTarget: TvApp? = null,
    val detailsTarget: WatchNextItem? = null,
    val toastMessage: String? = null,
    val launchingLabel: String? = null,
    val currentVersionName: String = "2.0.0",
    val updateState: UpdateState = UpdateState.Idle
) {
    val activeTheme: BackdropTheme
        get() = BackdropTheme.byId(prefs.backdropThemeId)

    val activeDockStyle: DockStyle
        get() = DockStyle.fromId(prefs.dockStyle)

    val visibleApps: List<TvApp>
        get() = allApps.filterNot { it.packageName in prefs.hiddenPackages }

    val hiddenApps: List<TvApp>
        get() = allApps.filter { it.packageName in prefs.hiddenPackages }

    val pinnedApps: List<TvApp>
        get() {
            val map = visibleApps.associateBy { it.packageName }
            return prefs.pinnedPackages.mapNotNull { map[it] }
        }

    val spotlightApp: TvApp?
        get() = focusedApp ?: pinnedApps.firstOrNull() ?: visibleApps.firstOrNull()

    val tunerInputs: List<TvInputItem>
        get() = hdmiInputs.filter { it.typeLabel == "TUNER" }

    val liveTvApps: List<TvApp>
        get() = visibleApps.filter { SystemController.isLiveTvApp(it.packageName, it.label) }

    val filteredDrawerApps: List<TvApp>
        get() = when (appsFilter) {
            AppsFilter.ALL -> visibleApps
            AppsFilter.TV -> visibleApps.filter { it.isLeanback }
            AppsFilter.SIDELOADED -> visibleApps.filter { !it.isLeanback }
        }

    val watchNextItems: List<WatchNextItem>
        get() = (watchNextState as? WatchNextState.Loaded)?.items.orEmpty()

    val heroWatchNext: WatchNextItem?
        get() = focusedWatchNext ?: watchNextItems.firstOrNull()
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val appRepo = AppRepository(application)
    private val watchNextRepo = WatchNextRepository(application)
    private val updateRepo = UpdateRepository(application)
    private val systemController = SystemController(application, prefsRepo)

    private val _uiState = MutableStateFlow(
        LauncherUiState(currentVersionName = updateRepo.currentVersionName())
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    @Volatile
    private var lastInteractionMs: Long = System.currentTimeMillis()
    @Volatile
    private var lastUpdateCheckMs: Long = 0L
    private var toastClearJob: kotlinx.coroutines.Job? = null
    private var launchCurtainJob: kotlinx.coroutines.Job? = null
    private var pendingUpdateFile: java.io.File? = null

    init {
        updateRepo.cleanupOldUpdates()

        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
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
            if (_uiState.value.prefs.autoCheckUpdates) {
                checkForUpdates(manual = false)
            }
        }
        viewModelScope.launch {
            appRepo.observePackageChanges().collect {
                refreshAppsAndWatchNext()
            }
        }
        // Lightweight clock, idle-ambient, and throttled 6-hour update check ticker
        viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                updateClock(state.prefs.use24HourClock)
                val timeoutMin = state.prefs.ambientTimeoutMinutes
                if (timeoutMin > 0 && !state.ambientActive && !state.searchOpen && !state.settingsOpen) {
                    val idleMs = System.currentTimeMillis() - lastInteractionMs
                    if (idleMs >= timeoutMin * 60_000L) {
                        _uiState.update { it.copy(ambientActive = true) }
                    }
                }
                if (state.prefs.autoCheckUpdates &&
                    System.currentTimeMillis() - lastUpdateCheckMs > UPDATE_CHECK_INTERVAL_MS
                ) {
                    checkForUpdates(manual = false)
                }
                delay(15_000L)
            }
        }
    }

    fun onResume() {
        recordUserInteraction()
        launchCurtainJob?.cancel()
        _uiState.update { it.copy(launchingLabel = null) }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    accessibilityEnabled = systemController.isAccessibilityServiceEnabled(),
                    hdmiInputs = systemController.queryHdmiInputs()
                )
            }
            refreshWatchNext()
            // If user just granted install permission for a downloaded update, resume install
            val currentUpdate = _uiState.value.updateState
            if (currentUpdate is UpdateState.NeedsPermission && updateRepo.canInstallPackages()) {
                val file = pendingUpdateFile
                if (file != null && file.exists()) {
                    _uiState.update { it.copy(updateState = UpdateState.Available(currentUpdate.info)) }
                    updateRepo.launchApkInstaller(file)
                } else {
                    _uiState.update { it.copy(updateState = UpdateState.Available(currentUpdate.info)) }
                }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            refreshAppsAndWatchNext()
            _uiState.update {
                it.copy(
                    accessibilityEnabled = systemController.isAccessibilityServiceEnabled(),
                    hdmiInputs = systemController.queryHdmiInputs()
                )
            }
        }
    }

    private suspend fun refreshAppsAndWatchNext() {
        val apps = appRepo.loadInstalledApps()
        val currentPrefs = _uiState.value.prefs
        if (!currentPrefs.dockSeeded && apps.isNotEmpty()) {
            val defaults = appRepo.pickDefaultDockPackages(apps, maxCount = 7)
            prefsRepo.seedPinnedIfEmpty(defaults)
        }
        _uiState.update { it.copy(allApps = apps) }
        refreshWatchNext(apps)
    }

    private suspend fun refreshWatchNext(apps: List<TvApp> = _uiState.value.allApps) {
        val labels = apps.associate { it.packageName to it.label }
        val wn = watchNextRepo.loadWatchNext(labels)
        _uiState.update { state ->
            val currentFocusedId = state.focusedWatchNext?.id
            val resolvedFocus = (wn as? WatchNextState.Loaded)?.items?.firstOrNull { it.id == currentFocusedId }
                ?: (wn as? WatchNextState.Loaded)?.items?.firstOrNull()
            state.copy(watchNextState = wn, focusedWatchNext = resolvedFocus)
        }
    }

    private fun updateClock(use24h: Boolean) {
        val now = Date()
        val fmt = if (use24h) "HH:mm" else "h:mm a"
        val timeStr = SimpleDateFormat(fmt, Locale.getDefault()).format(now)
        val dateStr = DateFormat.format("EEEE, MMMM d", now).toString().uppercase(Locale.getDefault())
        _uiState.update { it.copy(clockText = timeStr, ambientDateText = dateStr) }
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
                    if (manual) showToast("ChalkTV is up to date")
                }
            }.onFailure { err ->
                if (manual) {
                    val msg = err.message ?: "Network error"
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
                    showToast("Allow ChalkTV to install updates")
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

    fun recordUserInteraction() {
        lastInteractionMs = System.currentTimeMillis()
        if (_uiState.value.ambientActive) {
            _uiState.update { it.copy(ambientActive = false) }
        }
    }

    fun selectTab(tab: LauncherTab) {
        recordUserInteraction()
        _uiState.update {
            it.copy(
                activeTab = tab,
                searchOpen = false,
                settingsOpen = false,
                appOptionsTarget = null,
                detailsTarget = null
            )
        }
        if (tab == LauncherTab.INPUTS || tab == LauncherTab.LIVE) {
            viewModelScope.launch {
                _uiState.update { it.copy(hdmiInputs = systemController.queryHdmiInputs()) }
            }
        }
    }

    fun setAppsFilter(filter: AppsFilter) {
        _uiState.update { it.copy(appsFilter = filter) }
    }

    fun focusWatchNext(item: WatchNextItem) {
        _uiState.update { it.copy(focusedWatchNext = item, focusedApp = null) }
    }

    fun focusApp(app: TvApp) {
        _uiState.update { it.copy(focusedApp = app) }
    }

    private fun launchWithCurtain(label: String, errorMsg: String, launcher: () -> Boolean) {
        recordUserInteraction()
        launchCurtainJob?.cancel()
        _uiState.update {
            it.copy(
                launchingLabel = label,
                searchOpen = false,
                settingsOpen = false,
                appOptionsTarget = null,
                detailsTarget = null
            )
        }
        launchCurtainJob = viewModelScope.launch {
            delay(130L)
            val ok = launcher()
            if (!ok) {
                _uiState.update { it.copy(launchingLabel = null) }
                showToast(errorMsg)
            } else {
                delay(1200L)
                _uiState.update { it.copy(launchingLabel = null) }
            }
        }
    }

    fun launchApp(app: TvApp) {
        launchWithCurtain(app.label, "Could not open ${app.label}") {
            appRepo.launchApp(app.packageName)
        }
    }

    fun openAppInfo(app: TvApp) {
        appRepo.openAppInfo(app.packageName)
        _uiState.update { it.copy(appOptionsTarget = null) }
    }

    fun launchWatchNext(item: WatchNextItem) {
        launchWithCurtain(item.title, "Could not resume ${item.title}") {
            watchNextRepo.launchWatchNext(item)
        }
    }

    fun openAppOptions(app: TvApp) {
        _uiState.update { it.copy(appOptionsTarget = app) }
    }

    fun openDetails(item: WatchNextItem) {
        _uiState.update { it.copy(detailsTarget = item) }
    }

    fun toggleSearch(open: Boolean) {
        recordUserInteraction()
        _uiState.update {
            it.copy(
                searchOpen = open,
                searchQuery = if (open) it.searchQuery else "",
                settingsOpen = if (open) false else it.settingsOpen,
                appOptionsTarget = null,
                detailsTarget = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSettings(open: Boolean) {
        recordUserInteraction()
        _uiState.update {
            it.copy(
                settingsOpen = open,
                searchOpen = if (open) false else it.searchOpen,
                appOptionsTarget = null,
                detailsTarget = null,
                accessibilityEnabled = if (open) systemController.isAccessibilityServiceEnabled() else it.accessibilityEnabled,
                hdmiInputs = if (open) systemController.queryHdmiInputs() else it.hdmiInputs
            )
        }
    }

    fun startAmbientNow() {
        _uiState.update { it.copy(settingsOpen = false, searchOpen = false, ambientActive = true) }
    }

    fun dismissOverlays(): Boolean {
        val s = _uiState.value
        return when {
            s.ambientActive -> { recordUserInteraction(); true }
            s.appOptionsTarget != null -> { _uiState.update { it.copy(appOptionsTarget = null) }; true }
            s.detailsTarget != null -> { _uiState.update { it.copy(detailsTarget = null) }; true }
            s.searchOpen -> { toggleSearch(false); true }
            s.settingsOpen -> { toggleSettings(false); true }
            s.activeTab != LauncherTab.HOME -> { selectTab(LauncherTab.HOME); true }
            else -> false
        }
    }

    // Preferences mutations
    fun togglePinned(pkg: String, label: String) = viewModelScope.launch {
        val wasPinned = pkg in _uiState.value.prefs.pinnedPackages
        prefsRepo.togglePinned(pkg)
        _uiState.update { it.copy(appOptionsTarget = null) }
        showToast(if (wasPinned) "Removed $label from dock" else "Pinned $label to dock")
    }

    fun reorderPinned(pkg: String, direction: Int) = viewModelScope.launch {
        prefsRepo.reorderPinned(pkg, direction)
    }

    fun toggleHidden(pkg: String, label: String) = viewModelScope.launch {
        val wasHidden = pkg in _uiState.value.prefs.hiddenPackages
        prefsRepo.toggleHidden(pkg)
        _uiState.update { it.copy(appOptionsTarget = null) }
        showToast(if (wasHidden) "Restored $label" else "Hidden $label")
    }

    fun setBackdropTheme(themeId: String) = viewModelScope.launch {
        prefsRepo.setBackdropTheme(themeId)
    }

    fun setChalkTheme(themeId: String) = viewModelScope.launch {
        prefsRepo.setChalkTheme(themeId)
    }

    fun setOledBlack(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setOledBlack(enabled)
        showToast(if (enabled) "OLED True Black on" else "Chalkboard tint restored")
    }

    fun setDockStyle(style: DockStyle) = viewModelScope.launch {
        prefsRepo.setDockStyle(style.id)
        showToast("Dock style: ${style.label}")
    }

    fun setAutoCheckUpdates(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoCheckUpdates(enabled)
        showToast(if (enabled) "Auto-check updates on" else "Auto-check updates off")
    }

    fun setAdaptiveAppTint(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAdaptiveAppTint(enabled)
    }

    fun setUse24HourClock(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setUse24HourClock(enabled)
    }

    fun setShowBrandWordmark(show: Boolean) = viewModelScope.launch {
        prefsRepo.setShowBrandWordmark(show)
    }

    fun setAmbientTimeout(minutes: Int) = viewModelScope.launch {
        prefsRepo.setAmbientTimeoutMinutes(minutes)
        showToast(if (minutes == 0) "Auto Ambient turned off" else "Ambient after ${minutes}m idle")
    }

    fun setHomeOverrideEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setHomeOverrideEnabled(enabled)
        showToast(if (enabled) "Home override active" else "Home override paused")
    }

    // System controls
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
    fun openScreensaverSettings() { systemController.openScreensaverSettings() }

    fun launchInput(input: TvInputItem) {
        launchWithCurtain(input.label, "Could not switch to ${input.label}") {
            systemController.launchInput(input.id)
        }
    }

    fun openLiveTv() {
        launchWithCurtain("Live TV", "Could not open Live TV") {
            systemController.openLiveTv(_uiState.value.visibleApps)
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
            delay(2600L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    companion object {
        private const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    }
}
