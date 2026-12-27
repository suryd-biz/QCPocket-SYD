package com.syd.qcpocket.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.syd.qcpocket.data.model.RksMasterDatabase
import com.syd.qcpocket.data.prefs.RfiStatus
import com.syd.qcpocket.data.prefs.ThemeMode
import com.syd.qcpocket.data.prefs.UserPrefs
import com.syd.qcpocket.data.prefs.UserPrefsStore
import com.syd.qcpocket.data.repository.RksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DbLoadState {
    data object Loading : DbLoadState
    data class Ready(val db: RksMasterDatabase) : DbLoadState
    data class Error(val message: String) : DbLoadState
}

enum class AppTab(val label: String) {
    HOME("Beranda"),
    CALC("Kalkulator"),
    REF("Referensi"),
    RFI("RFI"),
    GLOSSARY("Kamus")
}

enum class CalculatorType(val title: String, val subtitle: String, val badge: String) {
    CONCRETE_GRADE("Mutu Beton & Uji Tekan", "Konversi K <-> fc', cek silinder & core drill", "SNI 2847"),
    REBAR("Besi Tulangan & Rasio", "Berat SNI 2052, jumlah batang 12 m & cek coupler", "SNI 2052"),
    CONCRETE_VOLUME("Volume Beton & Silinder", "Volume m³, truk mixer/Carmix & kuota benda uji", "RKS Psl 2.5"),
    MASONRY_FINISH("Dinding, Plester & HT", "Bata ringan, thinbed, plester, KP & HT + 5%", "DOC-02"),
    ROAD_ASPHALT("Jalan & Aspal HRS-WC", "LFA B/A, Prime Coat, tonase aspal & kuota uji", "MDP 2024"),
    DRAINAGE("Drainase U-Ditch & Slope", "Unit U-Ditch, pasir alas, cek slope & error optis", "DOC-04")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RksRepository(application.applicationContext)
    private val prefsStore = UserPrefsStore(application.applicationContext)

    private val _dbState = MutableStateFlow<DbLoadState>(DbLoadState.Loading)
    val dbState: StateFlow<DbLoadState> = _dbState.asStateFlow()

    val userPrefs: StateFlow<UserPrefs> = prefsStore.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPrefs()
    )

    // Navigation & cross-tab filter state
    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _activeCalculator = MutableStateFlow<CalculatorType?>(null)
    val activeCalculator: StateFlow<CalculatorType?> = _activeCalculator.asStateFlow()

    private val _refDivisionFilter = MutableStateFlow("Semua")
    val refDivisionFilter: StateFlow<String> = _refDivisionFilter.asStateFlow()

    private val _refSubTab = MutableStateFlow(0) // 0: SNI vs RKS, 1: 13 Tabel, 2: OS
    val refSubTab: StateFlow<Int> = _refSubTab.asStateFlow()

    private val _rfiSeverityFilter = MutableStateFlow("ALL")
    val rfiSeverityFilter: StateFlow<String> = _rfiSeverityFilter.asStateFlow()

    init {
        loadDatabase()
    }

    fun loadDatabase() {
        viewModelScope.launch {
            _dbState.value = DbLoadState.Loading
            runCatching { repository.loadDatabase() }
                .onSuccess { _dbState.value = DbLoadState.Ready(it) }
                .onFailure { _dbState.value = DbLoadState.Error(it.message ?: "Gagal memuat database RKS") }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
        if (tab != AppTab.CALC) {
            _activeCalculator.value = null
        }
    }

    fun openCalculator(type: CalculatorType) {
        _currentTab.value = AppTab.CALC
        _activeCalculator.value = type
    }

    fun closeCalculator() {
        _activeCalculator.value = null
    }

    fun openReferenceDivision(division: String, subTab: Int = 0) {
        _refDivisionFilter.value = division
        _refSubTab.value = subTab
        _activeCalculator.value = null
        _currentTab.value = AppTab.REF
    }

    fun setRefDivisionFilter(division: String) {
        _refDivisionFilter.value = division
    }

    fun setRefSubTab(index: Int) {
        _refSubTab.value = index
    }

    fun openRfiWithFilter(severity: String = "ALL") {
        _rfiSeverityFilter.value = severity
        _activeCalculator.value = null
        _currentTab.value = AppTab.RFI
    }

    fun setRfiSeverityFilter(severity: String) {
        _rfiSeverityFilter.value = severity
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun toggleBookmark(paramId: String) {
        viewModelScope.launch { prefsStore.toggleBookmark(paramId) }
    }

    fun setRfiStatus(rfiId: String, status: RfiStatus) {
        viewModelScope.launch { prefsStore.setRfiStatus(rfiId, status) }
    }

    fun resetRfiStatuses() {
        viewModelScope.launch { prefsStore.resetAllRfiStatuses() }
    }
}
