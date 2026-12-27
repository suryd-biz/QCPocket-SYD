package com.syd.qcpocket.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.data.model.GlossaryItem
import com.syd.qcpocket.data.model.QcParameter
import com.syd.qcpocket.data.model.RfiConflict
import com.syd.qcpocket.data.model.RksMasterDatabase
import com.syd.qcpocket.ui.components.NotionCard
import com.syd.qcpocket.ui.components.NotionHeroBand
import com.syd.qcpocket.ui.components.NotionPastelCard
import com.syd.qcpocket.ui.components.NotionPrimaryButton
import com.syd.qcpocket.ui.components.NotionSearchBar
import com.syd.qcpocket.ui.components.NotionSecondaryButton
import com.syd.qcpocket.ui.components.NotionTagChip
import com.syd.qcpocket.ui.theme.Notion
import com.syd.qcpocket.ui.theme.NotionRadius
import com.syd.qcpocket.ui.viewmodel.CalculatorType

@Composable
fun HomeScreen(
    db: RksMasterDatabase,
    bookmarkedIds: Set<String>,
    onOpenCalculator: (CalculatorType) -> Unit,
    onOpenCalcHub: () -> Unit,
    onOpenDivision: (String) -> Unit,
    onOpenTables: () -> Unit,
    onOpenRfi: (String) -> Unit,
    onInspectRfi: (RfiConflict) -> Unit,
    onInspectGlossary: (GlossaryItem) -> Unit
) {
    val c = Notion.colors
    var searchQuery by remember { mutableStateOf("") }

    val highRfiCount = remember(db) { db.rfiConflicts.count { it.severity == "HIGH" } }
    val medRfiCount = remember(db) { db.rfiConflicts.count { it.severity == "MEDIUM" } }
    val lowRfiCount = remember(db) { db.rfiConflicts.count { it.severity == "LOW" } }

    val searchParams = remember(db, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else db.qcParameters.filter {
            it.pekerjaan.lowercase().contains(q) ||
                it.parameter.lowercase().contains(q) ||
                it.syaratRks.lowercase().contains(q) ||
                it.standarSni.lowercase().contains(q) ||
                it.tags.any { t -> t.lowercase().contains(q) }
        }.take(8)
    }

    val searchRfis = remember(db, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else db.rfiConflicts.filter {
            it.id.lowercase().contains(q) ||
                it.topik.lowercase().contains(q) ||
                it.konflikA.lowercase().contains(q) ||
                it.konflikB.lowercase().contains(q)
        }.take(5)
    }

    val searchGlossary = remember(db, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else db.glossary.filter {
            it.istilah.lowercase().contains(q) || it.arti.lowercase().contains(q)
        }.take(5)
    }

    val bookmarkedParams = remember(db, bookmarkedIds) {
        db.qcParameters.filter { it.id in bookmarkedIds }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. SIGNATURE NOTION DEEP NAVY HERO BAND + EMBEDDED WORKSPACE CARD
        item {
            NotionHeroBand {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    NotionTagChip(
                        text = "OFFLINE · 518 HALAMAN RKS SR NTT",
                        background = Color(0x33FFFFFF),
                        textColor = c.onDark
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "QCPocket SYD",
                    style = MaterialTheme.typography.displaySmall,
                    color = c.onDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Kalkulator QC lapangan & acuan toleransi SNI vs RKS Proyek Sekolah Rakyat Tahap IIIb NTT-1.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onDarkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    NotionPrimaryButton(
                        text = "Buka Kalkulator",
                        onClick = onOpenCalcHub,
                        modifier = Modifier.weight(1f)
                    )
                    NotionSecondaryButton(
                        text = "${db.rfiConflicts.size} Konflik RFI",
                        onClick = { onOpenRfi("ALL") },
                        onDark = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(18.dp))

                // Embedded Notion Workspace Mockup Card (deep shadow against navy band)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotionRadius.lg,
                    color = c.canvas,
                    border = BorderStroke(1.dp, c.hairline),
                    shadowElevation = 10.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Workspace QC · Sikka · Nagekeo · Sumba Tengah",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.slate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            NotionTagChip(
                                text = "100% Offline",
                                background = c.tintMint,
                                textColor = c.brandGreen
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        NotionSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Cari slump, selimut, HRS-WC, megger, WCR..."
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WorkspaceStatCell("${db.qcParameters.size}", "Modul QC", c.tintLavender, c.brandPurple800)
                            WorkspaceStatCell("13", "Tabel", c.tintSky, c.linkBlue, onClick = onOpenTables)
                            WorkspaceStatCell("${db.rfiConflicts.size}", "RFI", c.tintRose, c.error, onClick = { onOpenRfi("ALL") })
                            WorkspaceStatCell("${db.glossary.size}", "Istilah", c.tintMint, c.brandGreen)
                        }
                    }
                }
            }
        }

        // GLOBAL SEARCH RESULTS (if query >= 2 chars)
        if (searchQuery.trim().length >= 2) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "Hasil Pencarian \"${searchQuery.trim()}\"",
                        style = MaterialTheme.typography.titleLarge,
                        color = c.ink
                    )
                    if (searchParams.isEmpty() && searchRfis.isEmpty() && searchGlossary.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        NotionCard {
                            Text(
                                "Tidak ditemukan kecocokan. Coba kata kunci seperti 'slump', 'BJTS', 'paving', 'megger', atau 'U-Ditch'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.slate
                            )
                        }
                    }
                }
            }
            if (searchParams.isNotEmpty()) {
                items(searchParams, key = { "sp_${it.id}" }) { param ->
                    SearchParamRow(
                        param = param,
                        onClick = { onOpenDivision(param.divisi) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
            if (searchRfis.isNotEmpty()) {
                items(searchRfis, key = { "sr_${it.id}" }) { rfi ->
                    NotionCard(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        backgroundColor = c.tintRose.copy(alpha = 0.45f),
                        padding = 12.dp,
                        onClick = { onInspectRfi(rfi) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NotionTagChip("${rfi.id} · ${rfi.severity}", c.error.copy(alpha = 0.16f), c.error)
                            Spacer(Modifier.width(8.dp))
                            Text(rfi.topik, style = MaterialTheme.typography.titleMedium, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            if (searchGlossary.isNotEmpty()) {
                items(searchGlossary, key = { "sg_${it.istilah}" }) { item ->
                    NotionCard(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        backgroundColor = c.tintMint.copy(alpha = 0.45f),
                        padding = 12.dp,
                        onClick = { onInspectGlossary(item) }
                    ) {
                        Text(item.istilah, style = MaterialTheme.typography.titleMedium, color = c.ink)
                        Text(item.arti, style = MaterialTheme.typography.bodyMedium, color = c.charcoal, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }

        // 2. BOLD YELLOW HIGH-EMPHASIS FEATURE BANNER (RFI KRITIS)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(NotionRadius.lg)
                        .clickable { onOpenRfi("HIGH") },
                    shape = NotionRadius.lg,
                    color = c.tintYellowBold
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = Color(0xFF191919),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$highRfiCount Konflik RKS Prioritas HIGH",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF191919)
                            )
                            Text(
                                text = "Total ${db.rfiConflicts.size} temuan ($highRfiCount HIGH · $medRfiCount MED · $lowRfiCount LOW). Ketuk untuk cek & salin draf RFI.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF37352F)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF191919)
                        )
                    }
                }
            }
        }

        // 3. PASTEL 5-DIVISION GRID (IN SECTION CONTAINER)
        item {
            NotionCard(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                backgroundColor = c.surface,
                borderColor = c.hairline,
                padding = 14.dp
            ) {
                Text(
                    text = "Acuan SNI vs. RKS per Divisi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pilih disiplin untuk melihat batas toleransi, larangan lapangan, dan rujukan pasal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.slate
                )
                Spacer(Modifier.height(12.dp))

                val divTints = listOf(
                    Triple("Persiapan", "Administrasi, Approval & BM", c.tintCream),
                    Triple("Struktur", "Beton, Besi, Baja & Pondasi", c.tintLavender),
                    Triple("Arsitektur", "Bata, Plester, HT, WP & Cat", c.tintPeach),
                    Triple("MEP", "LAK, Petir, Genset, Plambing, AC", c.tintSky),
                    Triple("Kawasan", "Jalan MDP 2024 & U-Ditch", c.tintMint)
                )

                divTints.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (divName, desc, tint) ->
                            val count = db.qcParameters.count { it.divisi == divName }
                            NotionPastelCard(
                                tint = tint,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenDivision(divName) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = divName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.ink
                                    )
                                    NotionTagChip(
                                        text = "$count",
                                        background = c.canvas.copy(alpha = 0.7f),
                                        textColor = c.ink
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.charcoal,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        // 4. QUICK CALCULATORS GRID (IN SECTION CONTAINER)
        item {
            NotionCard(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                backgroundColor = c.surface,
                borderColor = c.hairline,
                padding = 14.dp
            ) {
                Text(
                    text = "Kalkulator QC Cepat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Hitung cepat konversi mutu, besi, volume beton, plesteran, aspal & drainase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.slate
                )
                Spacer(Modifier.height(12.dp))
                val calcs = CalculatorType.entries
                val calcTints = listOf(c.tintLavender, c.tintPeach, c.tintSky, c.tintMint, c.tintYellow, c.tintRose)
                calcs.chunked(2).forEachIndexed { rIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { cIdx, calcType ->
                            val tint = calcTints[(rIdx * 2 + cIdx) % calcTints.size]
                            NotionCard(
                                modifier = Modifier.weight(1f),
                                padding = 12.dp,
                                onClick = { onOpenCalculator(calcType) }
                            ) {
                                NotionTagChip(
                                    text = calcType.badge,
                                    background = tint,
                                    textColor = c.ink
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = calcType.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.ink,
                                    maxLines = 2
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = calcType.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.slate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        // 5. BOOKMARKED QC PARAMETERS (IN SECTION CONTAINER)
        if (bookmarkedParams.isNotEmpty()) {
            item {
                NotionCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    backgroundColor = c.surface,
                    borderColor = c.hairline,
                    padding = 14.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = c.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Pasal Tersimpan (${bookmarkedParams.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.ink
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    NotionCard(padding = 0.dp) {
                        bookmarkedParams.forEachIndexed { idx, param ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenDivision(param.divisi) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${param.id} · ${param.pekerjaan}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.ink
                                    )
                                    Text(
                                        text = param.referensiRks,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.slate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = c.steel)
                            }
                            if (idx < bookmarkedParams.lastIndex) {
                                HorizontalDivider(color = c.hairlineSoft)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceStatCell(
    value: String,
    label: String,
    tint: Color,
    accent: Color,
    onClick: (() -> Unit)? = null
) {
    val mod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = Modifier
            .clip(NotionRadius.md)
            .background(tint)
            .then(mod)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Notion.colors.charcoal
        )
    }
}

@Composable
private fun SearchParamRow(
    param: QcParameter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = Notion.colors
    NotionCard(modifier = modifier, padding = 12.dp, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NotionTagChip(param.id, c.tintLavender, c.brandPurple800)
            Spacer(Modifier.width(6.dp))
            NotionTagChip(param.divisi, c.surfaceSoft, c.slate)
        }
        Spacer(Modifier.height(6.dp))
        Text(param.pekerjaan, style = MaterialTheme.typography.titleMedium, color = c.ink)
        Text(
            param.syaratRks,
            style = MaterialTheme.typography.bodyMedium,
            color = c.charcoal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
