package com.syd.qcpocket

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syd.qcpocket.data.model.GlossaryItem
import com.syd.qcpocket.data.model.RfiConflict
import com.syd.qcpocket.data.prefs.ThemeMode
import com.syd.qcpocket.ui.components.GlossaryBottomSheet
import com.syd.qcpocket.ui.components.NotionPrimaryButton
import com.syd.qcpocket.ui.components.RfiDetailBottomSheet
import com.syd.qcpocket.ui.screens.CalculatorDetailScaffold
import com.syd.qcpocket.ui.screens.CalculatorHubScreen
import com.syd.qcpocket.ui.screens.GlossaryInfoScreen
import com.syd.qcpocket.ui.screens.HomeScreen
import com.syd.qcpocket.ui.screens.ReferenceScreen
import com.syd.qcpocket.ui.screens.RfiTrackerScreen
import com.syd.qcpocket.ui.theme.Notion
import com.syd.qcpocket.ui.theme.NotionTheme
import com.syd.qcpocket.ui.viewmodel.AppTab
import com.syd.qcpocket.ui.viewmodel.DbLoadState
import com.syd.qcpocket.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val prefs by vm.userPrefs.collectAsState()
            val currentTab by vm.currentTab.collectAsState()
            val activeCalc by vm.activeCalculator.collectAsState()

            val isDark = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Adaptive status bar: Home tab starts with Deep Navy hero band -> always light icons on status bar
            val darkStatusBarBg = isDark || (currentTab == AppTab.HOME && activeCalc == null)
            LaunchedEffect(isDark, darkStatusBarBg) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkStatusBarBg) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            NotionTheme(darkTheme = isDark) {
                QcPocketRoot(
                    vm = vm,
                    onExitApp = { finish() }
                )
            }
        }
    }
}

@Composable
private fun QcPocketRoot(
    vm: MainViewModel,
    onExitApp: () -> Unit
) {
    val c = Notion.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val dbState by vm.dbState.collectAsState()
    val prefs by vm.userPrefs.collectAsState()
    val currentTab by vm.currentTab.collectAsState()
    val activeCalc by vm.activeCalculator.collectAsState()
    val refDivFilter by vm.refDivisionFilter.collectAsState()
    val refSubTab by vm.refSubTab.collectAsState()
    val rfiSevFilter by vm.rfiSeverityFilter.collectAsState()

    var inspectedRfi by remember { mutableStateOf<RfiConflict?>(null) }
    var inspectedGlossary by remember { mutableStateOf<GlossaryItem?>(null) }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    // Smart nested back + double-back-press exit confirmation on root Home screen
    BackHandler {
        when {
            inspectedRfi != null -> inspectedRfi = null
            inspectedGlossary != null -> inspectedGlossary = null
            activeCalc != null -> vm.closeCalculator()
            currentTab != AppTab.HOME -> vm.selectTab(AppTab.HOME)
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    onExitApp()
                } else {
                    lastBackPressMs = now
                    Toast.makeText(context, "Tekan sekali lagi untuk keluar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val openRfiById: (String) -> Unit = { id ->
        val db = (dbState as? DbLoadState.Ready)?.db
        val match = db?.rfiConflicts?.firstOrNull { it.id.equals(id, ignoreCase = true) }
        if (match != null) {
            inspectedRfi = match
        } else {
            vm.openRfiWithFilter("ALL")
        }
    }

    Scaffold(
        containerColor = c.canvas,
        bottomBar = {
            if (activeCalc == null) {
                Column {
                    HorizontalDivider(color = c.hairline)
                    NavigationBar(
                        containerColor = c.canvas,
                        tonalElevation = 0.dp
                    ) {
                        val navItems = listOf(
                            Triple(AppTab.HOME, "Beranda", Icons.Rounded.Home),
                            Triple(AppTab.CALC, "Hitung", Icons.Rounded.Calculate),
                            Triple(AppTab.REF, "RKS/SNI", Icons.Rounded.MenuBook),
                            Triple(AppTab.RFI, "RFI", Icons.Rounded.Warning),
                            Triple(AppTab.GLOSSARY, "Kamus", Icons.Rounded.AutoStories)
                        )
                        navItems.forEach { (tab, label, icon) ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = c.primary,
                                    selectedTextColor = c.primary,
                                    indicatorColor = c.tintLavender,
                                    unselectedIconColor = c.steel,
                                    unselectedTextColor = c.steel
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.canvas)
                .padding(innerPadding)
        ) {
            when (val state = dbState) {
                is DbLoadState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = c.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Memuat Database RKS SR NTT...", style = MaterialTheme.typography.bodyMedium, color = c.slate)
                    }
                }

                is DbLoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Gagal Memuat Database", style = MaterialTheme.typography.titleLarge, color = c.error)
                        Spacer(Modifier.height(6.dp))
                        Text(state.message, style = MaterialTheme.typography.bodyMedium, color = c.slate)
                        Spacer(Modifier.height(14.dp))
                        NotionPrimaryButton("Coba Lagi", onClick = { vm.loadDatabase() })
                    }
                }

                is DbLoadState.Ready -> {
                    val db = state.db
                    if (activeCalc != null) {
                        CalculatorDetailScaffold(
                            type = activeCalc!!,
                            db = db,
                            onBack = { vm.closeCalculator() },
                            onOpenRfiId = openRfiById
                        )
                    } else {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                db = db,
                                bookmarkedIds = prefs.bookmarkedParamIds,
                                onOpenCalculator = { vm.openCalculator(it) },
                                onOpenCalcHub = { vm.selectTab(AppTab.CALC) },
                                onOpenDivision = { vm.openReferenceDivision(it, 0) },
                                onOpenTables = { vm.openReferenceDivision("Semua", 1) },
                                onOpenRfi = { vm.openRfiWithFilter(it) },
                                onInspectRfi = { inspectedRfi = it },
                                onInspectGlossary = { inspectedGlossary = it }
                            )

                            AppTab.CALC -> CalculatorHubScreen(
                                onSelectCalculator = { vm.openCalculator(it) }
                            )

                            AppTab.REF -> ReferenceScreen(
                                db = db,
                                selectedSubTab = refSubTab,
                                onSelectSubTab = { vm.setRefSubTab(it) },
                                selectedDivision = refDivFilter,
                                onSelectDivision = { vm.setRefDivisionFilter(it) },
                                bookmarkedIds = prefs.bookmarkedParamIds,
                                onToggleBookmark = { vm.toggleBookmark(it) },
                                onOpenRfiId = openRfiById
                            )

                            AppTab.RFI -> RfiTrackerScreen(
                                rfis = db.rfiConflicts,
                                severityFilter = rfiSevFilter,
                                onSeverityChange = { vm.setRfiSeverityFilter(it) },
                                statuses = prefs.rfiStatuses,
                                onUpdateStatus = { id, st -> vm.setRfiStatus(id, st) },
                                onInspectRfi = { inspectedRfi = it }
                            )

                            AppTab.GLOSSARY -> GlossaryInfoScreen(
                                db = db,
                                themeMode = prefs.themeMode,
                                onSelectTheme = { vm.setThemeMode(it) },
                                onResetRfiStatuses = { vm.resetRfiStatuses() },
                                onOpenRfiId = openRfiById
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedRfi?.let { rfi ->
        RfiDetailBottomSheet(
            rfi = rfi,
            onDismiss = { inspectedRfi = null },
            onCopyDraft = { draft ->
                clipboard.setText(AnnotatedString(draft))
                Toast.makeText(context, "Draf ${rfi.id} disalin", Toast.LENGTH_SHORT).show()
                inspectedRfi = null
            }
        )
    }

    inspectedGlossary?.let { item ->
        GlossaryBottomSheet(
            item = item,
            onDismiss = { inspectedGlossary = null }
        )
    }
}
