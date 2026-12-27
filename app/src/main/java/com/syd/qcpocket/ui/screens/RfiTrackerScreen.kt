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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.data.model.RfiConflict
import com.syd.qcpocket.data.prefs.RfiStatus
import com.syd.qcpocket.ui.components.NotionCard
import com.syd.qcpocket.ui.components.NotionPillTab
import com.syd.qcpocket.ui.components.NotionPrimaryButton
import com.syd.qcpocket.ui.components.NotionSearchBar
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import com.syd.qcpocket.ui.components.NotionTagChip
import com.syd.qcpocket.ui.components.SmartBulletList
import com.syd.qcpocket.ui.theme.NotionRadius
import com.syd.qcpocket.ui.theme.Notion

@Composable
fun RfiTrackerScreen(
    rfis: List<RfiConflict>,
    severityFilter: String,
    onSeverityChange: (String) -> Unit,
    statuses: Map<String, RfiStatus>,
    onUpdateStatus: (String, RfiStatus) -> Unit,
    onInspectRfi: (RfiConflict) -> Unit
) {
    val c = Notion.colors
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var divFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(rfis, severityFilter, divFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        rfis.filter { rfi ->
            val matchSev = severityFilter == "ALL" || rfi.severity == severityFilter
            val matchDiv = divFilter == "Semua" || rfi.divisi == divFilter
            val matchQ = q.isEmpty() ||
                rfi.id.lowercase().contains(q) ||
                rfi.topik.lowercase().contains(q) ||
                rfi.konflikA.lowercase().contains(q) ||
                rfi.konflikB.lowercase().contains(q)
            matchSev && matchDiv && matchQ
        }
    }

    val clearCount = remember(rfis, statuses) { rfis.count { statuses[it.id] == RfiStatus.CLEAR } }
    val submittedCount = remember(rfis, statuses) { rfis.count { statuses[it.id] == RfiStatus.DIAJUKAN } }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Matriks Konflik RFI (${rfis.size})", style = MaterialTheme.typography.headlineLarge, color = c.ink)
                NotionTagChip(
                    text = "$clearCount Clear · $submittedCount Proses",
                    background = c.tintMint,
                    textColor = c.brandGreen
                )
            }
            Spacer(Modifier.height(8.dp))
            NotionSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari kode RFI, topik konflik, atau pasal..."
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NotionPillTab("Semua (${rfis.size})", severityFilter == "ALL", { onSeverityChange("ALL") })
                NotionPillTab("HIGH (${rfis.count { it.severity == "HIGH" }})", severityFilter == "HIGH", { onSeverityChange("HIGH") })
                NotionPillTab("MEDIUM (${rfis.count { it.severity == "MEDIUM" }})", severityFilter == "MEDIUM", { onSeverityChange("MEDIUM") })
                NotionPillTab("LOW (${rfis.count { it.severity == "LOW" }})", severityFilter == "LOW", { onSeverityChange("LOW") })
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Semua", "Persiapan", "Struktur", "Arsitektur", "MEP", "Kawasan").forEach { d ->
                    NotionPillTab(d, divFilter == d, { divFilter = d })
                }
            }
        }
        HorizontalDivider(color = c.hairline)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NotionPrimaryButton(
                    text = "Salin Rekap ${filtered.size} Item RFI Terfilter",
                    onClick = {
                        val bulk = buildString {
                            appendLine("REKAP TEMUAN RFI — PROYEK SEKOLAH RAKYAT TAHAP IIIb NTT-1")
                            appendLine("Filter: Severity=$severityFilter | Divisi=$divFilter | Total=${filtered.size}")
                            appendLine("====================================================")
                            filtered.forEachIndexed { i, r ->
                                val st = statuses[r.id]?.label ?: RfiStatus.BELUM.label
                                appendLine("${i + 1}. [${r.id} | ${r.severity} | ${r.divisi} | Status: $st] ${r.topik}")
                                appendLine("   - Versi A: ${r.konflikA}")
                                appendLine("   - Versi B: ${r.konflikB}")
                                appendLine("   - Rekomendasi QC: ${r.rekomendasiQc}")
                            }
                        }
                        clipboard.setText(AnnotatedString(bulk))
                        Toast.makeText(context, "Rekap ${filtered.size} RFI disalin ke clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filtered, key = { it.id }) { rfi ->
                val currentStatus = statuses[rfi.id] ?: RfiStatus.BELUM
                val sevColor = when (rfi.severity) {
                    "HIGH" -> c.error
                    "MEDIUM" -> c.warning
                    else -> c.linkBlue
                }

                NotionCard(
                    padding = 14.dp,
                    onClick = { onInspectRfi(rfi) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NotionTagChip("${rfi.id} · ${rfi.severity}", sevColor.copy(alpha = 0.14f), sevColor)
                        Spacer(Modifier.width(6.dp))
                        NotionTagChip(rfi.divisi, c.surfaceSoft, c.slate)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(rfi.topik, style = MaterialTheme.typography.titleLarge, color = c.ink)
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotionRadius.md,
                        color = c.tintRose.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, c.error.copy(alpha = 0.22f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("VERSI A", style = MaterialTheme.typography.labelSmall, color = c.error)
                            Spacer(Modifier.height(4.dp))
                            SmartBulletList(rawText = rfi.konflikA, textColor = c.ink, bulletColor = c.error)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotionRadius.md,
                        color = c.tintSky.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, c.linkBlue.copy(alpha = 0.22f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("VERSI B / PEMBANDING", style = MaterialTheme.typography.labelSmall, color = c.linkBlue)
                            Spacer(Modifier.height(4.dp))
                            SmartBulletList(rawText = rfi.konflikB, textColor = c.ink, bulletColor = c.linkBlue)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotionRadius.md,
                        color = c.tintMint.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, c.success.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("REKOMENDASI QC", style = MaterialTheme.typography.labelSmall, color = c.success)
                            Spacer(Modifier.height(4.dp))
                            SmartBulletList(rawText = rfi.rekomendasiQc, textColor = c.ink, bulletColor = c.success)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status:", style = MaterialTheme.typography.labelMedium, color = c.steel)
                        RfiStatus.entries.forEach { st ->
                            NotionPillTab(
                                label = st.label,
                                selected = currentStatus == st,
                                onClick = { onUpdateStatus(rfi.id, st) }
                            )
                        }
                    }
                }
            }
        }
    }
}
