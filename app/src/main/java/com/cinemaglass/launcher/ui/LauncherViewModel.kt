package com.cinemaglass.launcher.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cinemaglass.launcher.data.AppRepository
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.data.UpdateRepository
import com.cinemaglass.launcher.data.WatchNextRepository
import com.cinemaglass.launcher.model.AppsFilter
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class LauncherUiState(
    val allApps: List<TvApp> = emptyList(),
    val visibleApps: List<TvApp> = emptyList(),
    val hiddenApps: List<TvApp> = emptyList(),
    val pinnedApps: List<TvApp> = emptyList(),
    val filteredDrawerApps: List<TvApp> = emptyList(),
    val liveTvApps: List<TvApp> = emptyList(),
    val watchNextState: WatchNextState = WatchNextState.Empty,
    val watchNextItems: List<WatchNextItem> = emptyList(),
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
    val toastMessage: String? = null,
    val currentVersionName: String = "3.0.0",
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
    private val systemController = SystemController(application, prefsRepo)

    private val _uiState = MutableStateFlow(
        LauncherUiState(currentVersionName = updateRepo.currentVersionName())
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    // High-frequency isolated flows so D-pad focus hops & clock ticks never recompose the root UI
    private val _focusedApp = MutableStateFlow<TvApp?>(null)
    val focusedApp: StateFlow<TvApp?> = _focusedApp.asStateFlow()

    private val _clockText = MutableStateFlow("")
    val clockText: StateFlow<String> = _clockText.asStateFlow()

    @Volatile
    private var lastUpdateCheckMs: Long = 0L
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
            if (_uiState.value.prefs.autoCheckUpdates) {
                checkForUpdates(manual = false)
            }
        }
        viewModelScope.launch {
            appRepo.observePackageChanges().collect {
                refreshAppsAndWatchNext()
            }
        }
        // Lightweight clock & throttled 6-hour update check ticker
        viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                updateClock(state.prefs.use24HourClock)
                if (state.prefs.autoCheckUpdates &&
                    System.currentTimeMillis() - lastUpdateCheckMs > UPDATE_CHECK_INTERVAL_MS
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
        val filtered = when (state.appsFilter) {
            AppsFilter.ALL -> visible
            AppsFilter.TV -> visible.filter { it.isLeanback }
            AppsFilter.SIDELOADED -> visible.filter { !it.isLeanback }
        }
        val liveApps = visible.filter { SystemController.isLiveTvApp(it.packageName, it.label) }
        val tuners = state.hdmiInputs.filter { it.typeLabel == "TUNER" }
        val wnItems = (state.watchNextState as? WatchNextState.Loaded)?.items.orEmpty()

        return state.copy(
            visibleApps = visible,
            hiddenApps = hiddenList,
            pinnedApps = pinned,
            filteredDrawerApps = filtered,
            liveTvApps = liveApps,
            tunerInputs = tuners,
            watchNextItems = wnItems
        )
    }

    fun onResume() {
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
            val defaults = appRepo.pickDefaultDockPackages(apps, maxCount = 7)
            prefsRepo.seedPinnedIfEmpty(defaults)
        }
        updateStateRecomputed { it.copy(allApps = apps) }
        if (_focusedApp.value == null) {
            val s = _uiState.value
            _focusedApp.value = s.pinnedApps.firstOrNull() ?: s.visibleApps.firstOrNull()
        }
        refreshWatchNext(apps)
    }

    private suspend fun refreshWatchNext(apps: List<TvApp> = _uiState.value.allApps) {
        val labels = apps.associate { it.packageName to it.label }
        val wn = watchNextRepo.loadWatchNext(labels)
        updateStateRecomputed { it.copy(watchNextState = wn) }
    }

    private fun updateClock(use24h: Boolean) {
        val fmt = if (use24h) "HH:mm" else "h:mm a"
        val timeStr = SimpleDateFormat(fmt, Locale.getDefault()).format(Date())
        if (_clockText.value != timeStr) {
            _clockText.value = timeStr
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

    fun selectTab(tab: LauncherTab) {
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
    }

    fun launchApp(app: TvApp) {
        _uiState.update { it.copy(searchOpen = false, appOptionsTarget = null) }
        if (!appRepo.launchApp(app.packageName)) {
            showToast("Could not open ${app.label}")
        }
    }

    fun openAppInfo(app: TvApp) {
        appRepo.openAppInfo(app.packageName)
        _uiState.update { it.copy(appOptionsTarget = null) }
    }

    fun launchWatchNext(item: WatchNextItem) {
        _uiState.update { it.copy(detailsTarget = null, searchOpen = false) }
        if (!watchNextRepo.launchWatchNext(item)) {
            showToast("Could not resume ${item.title}")
        }
    }

    fun openAppOptions(app: TvApp) {
        _uiState.update { it.copy(appOptionsTarget = app) }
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
                detailsTarget = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSettings(open: Boolean) {
        _uiState.update {
            it.copy(
                settingsOpen = open,
                searchOpen = if (open) false else it.searchOpen,
                appOptionsTarget = null,
                detailsTarget = null,
                accessibilityEnabled = if (open) systemController.isAccessibilityServiceEnabled() else it.accessibilityEnabled
            )
        }
    }

    fun dismissOverlays(): Boolean {
        val s = _uiState.value
        return when {
            s.appOptionsTarget != null -> { _uiState.update { it.copy(appOptionsTarget = null) }; true }
            s.detailsTarget != null -> { _uiState.update { it.copy(detailsTarget = null) }; true }
            s.searchOpen -> { toggleSearch(false); true }
            s.settingsOpen -> { toggleSettings(false); true }
            s.activeTab != LauncherTab.HOME -> { selectTab(LauncherTab.HOME); true }
            else -> false
        }
    }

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
    }
}
