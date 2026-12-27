package com.syd.qcpocket.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.data.model.OutlineSpecItem
import com.syd.qcpocket.data.model.QcParameter
import com.syd.qcpocket.data.model.RksMasterDatabase
import com.syd.qcpocket.data.model.TablesReference
import com.syd.qcpocket.ui.components.NotionCard
import com.syd.qcpocket.ui.components.NotionPillTab
import com.syd.qcpocket.ui.components.NotionSearchBar
import com.syd.qcpocket.ui.components.NotionTagChip
import com.syd.qcpocket.ui.components.SmartBulletList
import com.syd.qcpocket.ui.theme.Notion
import com.syd.qcpocket.ui.theme.NotionRadius

@Composable
fun ReferenceScreen(
    db: RksMasterDatabase,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenRfiId: (String) -> Unit
) {
    val c = Notion.colors
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.canvas)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("Referensi SNI & RKS SR NTT", style = MaterialTheme.typography.headlineLarge, color = c.ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionPillTab("SNI vs RKS (${db.qcParameters.size})", selectedSubTab == 0, { onSelectSubTab(0) })
                NotionPillTab("13 Tabel", selectedSubTab == 1, { onSelectSubTab(1) })
                NotionPillTab("Outline Spec", selectedSubTab == 2, { onSelectSubTab(2) })
            }
        }
        HorizontalDivider(color = c.hairline)

        when (selectedSubTab) {
            0 -> SniVsRksTabContent(
                params = db.qcParameters,
                selectedDivision = selectedDivision,
                onSelectDivision = onSelectDivision,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                bookmarkedIds = bookmarkedIds,
                onToggleBookmark = onToggleBookmark,
                onOpenRfiId = onOpenRfiId
            )
            1 -> TechnicalTablesTabContent(db.tablesReference)
            2 -> OutlineSpecTabContent(db)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SniVsRksTabContent(
    params: List<QcParameter>,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenRfiId: (String) -> Unit
) {
    val c = Notion.colors
    val divisions = listOf("Semua", "Persiapan", "Struktur", "Arsitektur", "MEP", "Kawasan")

    val filtered = remember(params, selectedDivision, searchQuery) {
        val q = searchQuery.trim().lowercase()
        params.filter { item ->
            val matchDiv = selectedDivision == "Semua" || item.divisi == selectedDivision
            val matchQ = q.isEmpty() ||
                item.id.lowercase().contains(q) ||
                item.pekerjaan.lowercase().contains(q) ||
                item.parameter.lowercase().contains(q) ||
                item.syaratRks.lowercase().contains(q) ||
                item.standarSni.lowercase().contains(q) ||
                item.catatanQc.lowercase().contains(q) ||
                item.tags.any { it.lowercase().contains(q) }
            matchDiv && matchQ
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NotionSearchBar(
                query = searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Filter pekerjaan, angka toleransi, atau tag..."
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                divisions.forEach { div ->
                    NotionPillTab(div, selectedDivision == div, { onSelectDivision(div) })
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Menampilkan ${filtered.size} dari ${params.size} modul spesifikasi.",
                style = MaterialTheme.typography.labelMedium,
                color = c.steel
            )
        }

        items(filtered, key = { it.id }) { param ->
            val isBookmarked = param.id in bookmarkedIds
            NotionCard(padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NotionTagChip(param.id, c.tintLavender, c.brandPurple800)
                    Spacer(Modifier.width(6.dp))
                    NotionTagChip(param.divisi, c.surfaceSoft, c.slate)
                    Spacer(Modifier.width(6.dp))
                    if (param.acuanUtama == "RFI_NEEDED") {
                        NotionTagChip("RFI NEEDED", c.error.copy(alpha = 0.14f), c.error)
                    } else {
                        NotionTagChip("RKS UTAMA", c.tintMint, c.brandGreen)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = { onToggleBookmark(param.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Simpan",
                            tint = if (isBookmarked) c.primary else c.steel,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(param.pekerjaan, style = MaterialTheme.typography.titleLarge, color = c.ink)
                Text(param.parameter, style = MaterialTheme.typography.labelMedium, color = c.linkBlue)
                Spacer(Modifier.height(10.dp))

                // Comparison Box 1: Standar SNI
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotionRadius.md,
                    color = c.surface,
                    border = BorderStroke(1.dp, c.hairlineSoft)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("STANDAR SNI / UMUM", style = MaterialTheme.typography.labelSmall, color = c.steel)
                        Spacer(Modifier.height(2.dp))
                        SmartBulletList(rawText = param.standarSni, textColor = c.charcoal, bulletColor = c.steel)
                    }
                }
                Spacer(Modifier.height(8.dp))

                // Comparison Box 2: Syarat RKS SR NTT
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotionRadius.md,
                    color = c.tintSky.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, c.linkBlue.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("SYARAT RKS PROYEK SR NTT", style = MaterialTheme.typography.labelSmall, color = c.linkBlue)
                        Spacer(Modifier.height(2.dp))
                        SmartBulletList(rawText = param.syaratRks, textColor = c.ink, bulletColor = c.linkBlue)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Rujukan: ${param.referensiRks}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.slate
                        )
                    }
                }

                // Red Flags / Catatan QC
                if (param.catatanQc.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotionRadius.md,
                        color = c.tintYellow.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, c.warning.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("CATATAN & RED FLAGS QC", style = MaterialTheme.typography.labelSmall, color = c.brandOrangeDeep)
                            Spacer(Modifier.height(2.dp))
                            SmartBulletList(rawText = param.catatanQc, textColor = c.ink, bulletColor = c.brandOrangeDeep)
                        }
                    }
                }

                // Clickable RFI chips
                if (param.rfiIds.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        param.rfiIds.forEach { rfiId ->
                            NotionTagChip(
                                text = "⚠ Konflik $rfiId",
                                background = c.tintRose,
                                textColor = c.error,
                                onClick = { onOpenRfiId(rfiId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicalTablesTabContent(tables: TablesReference) {
    val c = Notion.colors
    var expandedKey by remember { mutableStateOf("exposure") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ExpandableTableSection(
                title = "1. Kelas Paparan Beton (Sulfat, Air & Klorida Laut)",
                subtitle = "SNI 2847:2019 Tabel 19.3.2.1 · DOC-01 Hal. 11-12",
                expanded = expandedKey == "exposure",
                onToggle = { expandedKey = if (expandedKey == "exposure") "" else "exposure" }
            ) {
                NotionDataTable(
                    headers = listOf("Kelas" to 60.dp, "Kategori" to 96.dp, "WCR" to 58.dp, "fc' Min" to 68.dp, "Kondisi & Syarat Khusus" to 260.dp),
                    rows = tables.concreteExposureClasses.map {
                        listOf(it.kelas, it.kategori, it.wcmMax?.toString() ?: "T/A", "${it.fcMinMpa} MPa", "${it.kondisi} — ${it.syaratKhusus}")
                    }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "2. Gradasi Agregat Kasar & Halus",
                subtitle = "DOC-01 Psl 2.2.1.2 (Hal. 10) & Psl 2.5.4 (Hal. 36)",
                expanded = expandedKey == "gradation",
                onToggle = { expandedKey = if (expandedKey == "gradation") "" else "gradation" }
            ) {
                Text("Agregat Kasar (% Lolos Ayakan)", style = MaterialTheme.typography.labelMedium, color = c.slate)
                Spacer(Modifier.height(4.dp))
                NotionDataTable(
                    headers = listOf("Ayakan (mm)" to 110.dp, "Min (%)" to 80.dp, "Max (%)" to 80.dp),
                    rows = tables.aggregateGradation.coarsePassing.map { listOf("${it.sieveMm} mm", "${it.minPct}%", "${it.maxPct}%") }
                )
                Spacer(Modifier.height(10.dp))
                Text("Agregat Halus (% Lolos Ayakan)", style = MaterialTheme.typography.labelMedium, color = c.slate)
                Spacer(Modifier.height(4.dp))
                NotionDataTable(
                    headers = listOf("Ayakan (mm)" to 110.dp, "Min (%)" to 80.dp, "Max (%)" to 80.dp),
                    rows = tables.aggregateGradation.finePassing.map { listOf("${it.sieveMm} mm", "${it.minPct}%", "${it.maxPct}%") }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "3. Umur Minimum Pembongkaran Bekisting",
                subtitle = "DOC-01 Psl 2.3.19 (Hal. 31) · 15 kondisi elemen & bentang",
                expanded = expandedKey == "formwork",
                onToggle = { expandedKey = if (expandedKey == "formwork") "" else "formwork" }
            ) {
                NotionDataTable(
                    headers = listOf("Elemen Struktur" to 190.dp, "Bentang" to 85.dp, "Umur Min." to 85.dp),
                    rows = tables.formworkStrippingTimes.map { listOf(it.elemen, it.bentang, it.umurMinimum) }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "4. Spesifikasi Baut Mutu Tinggi HSFG (F10T)",
                subtitle = "DOC-01 Psl 4.6.4 Tabel 3-5 (Hal. 74-75)",
                expanded = expandedKey == "hsfg",
                onToggle = { expandedKey = if (expandedKey == "hsfg") "" else "hsfg" }
            ) {
                NotionDataTable(
                    headers = listOf("Dia." to 60.dp, "+Panjang" to 80.dp, "Gaya Tarik" to 90.dp, "+Lubang" to 80.dp, "Catatan" to 150.dp),
                    rows = tables.boltHsfgSpecs.map {
                        listOf(it.diameter, "+${it.tambahanPanjangMm} mm", "${it.gayaTarikF10tTon} ton", "+${it.tambahanLubangMm} mm", it.catatan ?: "-")
                    }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "5. Struktur Perkerasan Paving Block",
                subtitle = "DOC-02 Psl 12.2.5 (Hal. 51) · 5 kelas beban",
                expanded = expandedKey == "paving",
                onToggle = { expandedKey = if (expandedKey == "paving") "" else "paving" }
            ) {
                NotionDataTable(
                    headers = listOf("Kelas Area" to 160.dp, "Paving" to 65.dp, "Abu Batu" to 75.dp, "Split/Sirtu" to 80.dp, "Macadam" to 80.dp),
                    rows = tables.pavingPavementStructures.map {
                        listOf(it.kelas, "${it.pavingCm} cm", "${it.abuBatuCm} cm", "${it.splitSirtuCm} cm", "${it.macadamCm} cm")
                    }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "6. Sistem Pelapisan Pengecatan & DFT",
                subtitle = "DOC-02 Psl 22 (Hal. 91-95) & DOC-05 OS",
                expanded = expandedKey == "painting",
                onToggle = { expandedKey = if (expandedKey == "painting") "" else "painting" }
            ) {
                NotionDataTable(
                    headers = listOf("Bidang / Material" to 140.dp, "Urutan Lapisan, Ketebalan & Jeda" to 280.dp),
                    rows = tables.paintingSystems.map { listOf(it.bidang, it.lapisan) }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "7. Standar Hemat Air Sanitair (Konflik 3 Dokumen)",
                subtitle = "Bab A BGH vs Bab D Arsitektur vs OS Arsitektur",
                expanded = expandedKey == "sanitary",
                onToggle = { expandedKey = if (expandedKey == "sanitary") "" else "sanitary" }
            ) {
                NotionDataTable(
                    headers = listOf("Fixture" to 150.dp, "Bab A (BGH)" to 105.dp, "Bab D (Ars)" to 110.dp, "OS Ars" to 95.dp),
                    rows = tables.sanitaryWaterEfficiency.map { listOf(it.fixture, it.babABgh, it.babDArsitektur, it.osArsitektur) }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "8 & 9. Jarak Support Pipa Plambing & Fire Fighting",
                subtitle = "DOC-03 Psl 9.5.3 (Hal. 104) & Psl 11.5.1.d (Hal. 120)",
                expanded = expandedKey == "pipes",
                onToggle = { expandedKey = if (expandedKey == "pipes") "" else "pipes" }
            ) {
                Text("Pipa Plambing (Air Bersih/Kotor)", style = MaterialTheme.typography.labelMedium, color = c.slate)
                Spacer(Modifier.height(4.dp))
                NotionDataTable(
                    headers = listOf("Diameter Pipa" to 120.dp, "Mendatar (m)" to 105.dp, "Tegak (m)" to 100.dp),
                    rows = tables.plumbingPipeSupports.map { listOf("${it.diameterMm} mm", "${it.intervalMendatarM} m", "${it.intervalTegakM} m") }
                )
                Spacer(Modifier.height(10.dp))
                Text("Pipa Fire Hydrant / Sprinkler (Sch 40)", style = MaterialTheme.typography.labelMedium, color = c.slate)
                Spacer(Modifier.height(4.dp))
                NotionDataTable(
                    headers = listOf("Diameter Pipa" to 120.dp, "Mendatar (m)" to 105.dp, "Tegak (m)" to 100.dp),
                    rows = tables.firePipeSupports.map { listOf("${it.diameterMm} mm", "${it.intervalMendatarM} m", "${it.intervalTegakM} m") }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "10. 19 Parameter Baku Mutu Air (Permenkes 2/2023)",
                subtitle = "DOC-03 Bab 9 Psl 9.7 (Hal. 106)",
                expanded = expandedKey == "water",
                onToggle = { expandedKey = if (expandedKey == "water") "" else "water" }
            ) {
                NotionDataTable(
                    headers = listOf("Parameter" to 170.dp, "Batas Maks." to 110.dp, "Satuan" to 90.dp),
                    rows = tables.waterQualityPermenkes.map { listOf(it.parameter, it.batas, it.satuan) }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "11. Ketebalan Ducting BJLS (SII 0137-80)",
                subtitle = "DOC-03 Bab 16 Psl 16.6.1 (Hal. 129-130)",
                expanded = expandedKey == "bjls",
                onToggle = { expandedKey = if (expandedKey == "bjls") "" else "bjls" }
            ) {
                NotionDataTable(
                    headers = listOf("Sisi Terpanjang" to 115.dp, "Tebal" to 70.dp, "Kelas" to 95.dp, "Seng" to 90.dp),
                    rows = tables.hvacBjlsDucting.map { listOf(it.sisiTerpanjangInch, "${it.tebalMm} mm", it.kelasBjls, "${it.lapisanSengGm2} g/m²") }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "12. Tahapan Suhu & Pemadatan Aspal HRS-WC",
                subtitle = "DOC-04 Psl 1.6 (Hal. 29-31)",
                expanded = expandedKey == "hrswc",
                onToggle = { expandedKey = if (expandedKey == "hrswc") "" else "hrswc" }
            ) {
                NotionDataTable(
                    headers = listOf("Tahap" to 140.dp, "Suhu (°C)" to 120.dp, "Alat" to 135.dp, "Lintasan / Target" to 150.dp),
                    rows = tables.hrswcStages.map { listOf(it.tahap, it.suhuC, it.alat, it.passes) }
                )
            }
        }

        item {
            ExpandableTableSection(
                title = "13. Kapasitas Peralatan Utama Wajib Proyek",
                subtitle = "Rekapitulasi DOC-01 & DOC-04",
                expanded = expandedKey == "equip",
                onToggle = { expandedKey = if (expandedKey == "equip") "" else "equip" }
            ) {
                NotionDataTable(
                    headers = listOf("Pekerjaan" to 125.dp, "Spesifikasi Alat Minimum" to 270.dp),
                    rows = tables.mandatoryEquipment.map { listOf(it.pekerjaan, it.peralatan) }
                )
            }
        }
    }
}

@Composable
private fun ExpandableTableSection(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = Notion.colors
    NotionCard(padding = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.slate)
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = c.steel
            )
        }
        if (expanded) {
            HorizontalDivider(color = c.hairline)
            Column(modifier = Modifier.padding(12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun NotionDataTable(
    headers: List<Pair<String, Dp>>,
    rows: List<List<String>>
) {
    val c = Notion.colors
    Surface(
        shape = NotionRadius.md,
        color = c.canvas,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            // Header Row
            Row(
                modifier = Modifier
                    .background(c.surface)
                    .padding(vertical = 8.dp, horizontal = 8.dp)
            ) {
                headers.forEach { (title, width) ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.ink,
                        modifier = Modifier
                            .width(width)
                            .padding(end = 8.dp)
                    )
                }
            }
            HorizontalDivider(color = c.hairline)
            rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .background(if (rIdx % 2 == 1) c.surfaceSoft.copy(alpha = 0.45f) else c.canvas)
                        .padding(vertical = 8.dp, horizontal = 8.dp)
                ) {
                    headers.forEachIndexed { cIdx, (_, width) ->
                        Text(
                            text = row.getOrElse(cIdx) { "-" },
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = c.charcoal,
                            modifier = Modifier
                                .width(width)
                                .padding(end = 8.dp)
                        )
                    }
                }
                if (rIdx < rows.lastIndex) {
                    HorizontalDivider(color = c.hairlineSoft)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutlineSpecTabContent(db: RksMasterDatabase) {
    val c = Notion.colors
    var osTab by remember { mutableIntStateOf(0) } // 0: Struktur, 1: Arsitektur, 2: MEP
    var query by remember { mutableStateOf("") }

    val list: List<OutlineSpecItem> = when (osTab) {
        0 -> db.outlineSpecifications.struktur
        1 -> db.outlineSpecifications.arsitektur
        else -> db.outlineSpecifications.mep
    }
    val filtered = remember(list, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter {
            it.item.lowercase().contains(q) ||
                it.spec.lowercase().contains(q) ||
                it.merek.any { m -> m.lowercase().contains(q) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NotionSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Cari material atau merek (Jotun, Grundfos, KS...)"
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionPillTab("Struktur (${db.outlineSpecifications.struktur.size})", osTab == 0, { osTab = 0 })
                NotionPillTab("Arsitektur (${db.outlineSpecifications.arsitektur.size})", osTab == 1, { osTab = 1 })
                NotionPillTab("MEP (${db.outlineSpecifications.mep.size})", osTab == 2, { osTab = 2 })
            }
        }
        items(filtered) { item ->
            NotionCard(padding = 14.dp) {
                Text(item.item, style = MaterialTheme.typography.titleMedium, color = c.ink)
                Spacer(Modifier.height(4.dp))
                Text(item.spec, style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                Spacer(Modifier.height(10.dp))
                Text("Koridor Merek (Prioritas TKDN):", style = MaterialTheme.typography.labelSmall, color = c.steel)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.merek.forEach { brand ->
                        NotionTagChip(
                            text = brand,
                            background = c.surfaceSoft,
                            textColor = c.ink
                        )
                    }
                }
            }
        }
    }
}
