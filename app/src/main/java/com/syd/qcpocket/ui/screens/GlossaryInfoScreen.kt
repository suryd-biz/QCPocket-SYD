package com.syd.qcpocket.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.BuildConfig
import com.syd.qcpocket.data.model.RksMasterDatabase
import com.syd.qcpocket.data.prefs.ThemeMode
import com.syd.qcpocket.ui.components.NotionCard
import com.syd.qcpocket.ui.components.NotionPastelCard
import com.syd.qcpocket.ui.components.NotionPillTab
import com.syd.qcpocket.ui.components.NotionSearchBar
import com.syd.qcpocket.ui.components.NotionSecondaryButton
import com.syd.qcpocket.ui.components.NotionTagChip
import com.syd.qcpocket.ui.theme.Notion

@Composable
fun GlossaryInfoScreen(
    db: RksMasterDatabase,
    themeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onResetRfiStatuses: () -> Unit,
    onOpenRfiId: (String) -> Unit
) {
    val c = Notion.colors
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0: Kamus 51 Istilah, 1: Hierarki & Pengaturan
    var catFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = remember(db) {
        listOf("Semua") + db.glossary.map { it.kategori }.distinct()
    }
    val filteredGlossary = remember(db, catFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        db.glossary.filter { item ->
            val matchCat = catFilter == "Semua" || item.kategori == catFilter
            val matchQ = q.isEmpty() ||
                item.istilah.lowercase().contains(q) ||
                item.arti.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("Kamus & Pengaturan", style = MaterialTheme.typography.headlineLarge, color = c.ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionPillTab("Kamus Istilah (${db.glossary.size})", subTab == 0, { subTab = 0 })
                NotionPillTab("Hierarki & Aplikasi", subTab == 1, { subTab = 1 })
            }
        }
        HorizontalDivider(color = c.hairline)

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    NotionSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Cari istilah (WCR, HSFG, MDP 2024, AFDD...)"
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            NotionPillTab(cat, catFilter == cat, { catFilter = cat })
                        }
                    }
                }
                items(filteredGlossary, key = { it.istilah }) { item ->
                    NotionCard(padding = 14.dp) {
                        NotionTagChip(item.kategori, c.tintLavender, c.brandPurple800)
                        Spacer(Modifier.height(6.dp))
                        Text(item.istilah, style = MaterialTheme.typography.titleMedium, color = c.ink)
                        Spacer(Modifier.height(4.dp))
                        Text(item.arti, style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Theme Settings
                item {
                    NotionCard {
                        Text("Tampilan Aplikasi", style = MaterialTheme.typography.titleLarge, color = c.ink)
                        Spacer(Modifier.height(4.dp))
                        Text("Notion Editorial Light & Dark Mode dengan status bar adaptif.", style = MaterialTheme.typography.bodyMedium, color = c.slate)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                NotionPillTab(mode.label, themeMode == mode, { onSelectTheme(mode) })
                            }
                        }
                    }
                }

                // Governance & Hierarchy
                item {
                    NotionPastelCard(tint = c.tintCream) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tata Kelola & Hierarki Dokumen", style = MaterialTheme.typography.titleLarge, color = c.ink)
                            if (db.documentHierarchy.rfiWarning) {
                                NotionTagChip(
                                    text = db.documentHierarchy.rfiId,
                                    background = c.tintRose,
                                    textColor = c.error,
                                    onClick = { onOpenRfiId(db.documentHierarchy.rfiId) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        db.documentHierarchy.mandatoryGovernance.forEach { rule ->
                            Text("• $rule", style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                            Spacer(Modifier.height(4.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = c.hairline)
                        Spacer(Modifier.height(8.dp))
                        db.documentHierarchy.versionsInRks.forEach { ver ->
                            Text(ver.sumber, style = MaterialTheme.typography.titleMedium, color = c.ink)
                            if (ver.aturan.isNotBlank()) {
                                Text(ver.aturan, style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                            }
                            if (ver.urutan.isNotEmpty()) {
                                ver.urutan.forEach { line ->
                                    Text("   $line", style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }

                // Source Documents & App Info
                item {
                    NotionCard {
                        Text("Informasi Aplikasi & Sumber Data", style = MaterialTheme.typography.titleLarge, color = c.ink)
                        Spacer(Modifier.height(6.dp))
                        Text("Aplikasi: QCPocket SYD v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodyMedium, color = c.ink)
                        Text("Proyek: ${db.metadata.projectName}", style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                        Text("Lokasi: ${db.metadata.locations.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                        Text("Total Sumber: ${db.metadata.totalSourcePages} halaman RKS & OS (100% Offline)", style = MaterialTheme.typography.bodyMedium, color = c.slate)
                        Spacer(Modifier.height(8.dp))
                        db.metadata.sourceDocuments.forEach { doc ->
                            Text("• ${doc.code}: ${doc.filename} (${doc.pages} hal.)", style = MaterialTheme.typography.bodyMedium, color = c.slate)
                        }
                        Spacer(Modifier.height(14.dp))
                        NotionSecondaryButton(
                            text = "Reset Semua Status RFI ke 'Belum'",
                            onClick = {
                                onResetRfiStatuses()
                                Toast.makeText(context, "Semua status RFI direset", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
