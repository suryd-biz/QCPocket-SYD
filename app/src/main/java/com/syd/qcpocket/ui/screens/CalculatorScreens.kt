package com.syd.qcpocket.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.data.model.RksMasterDatabase
import com.syd.qcpocket.domain.calculator.ConcreteGradeCalculator
import com.syd.qcpocket.domain.calculator.ConcreteVolumeCalculator
import com.syd.qcpocket.domain.calculator.DrainageCalculator
import com.syd.qcpocket.domain.calculator.MasonryFinishCalculator
import com.syd.qcpocket.domain.calculator.RebarCalculator
import com.syd.qcpocket.domain.calculator.RoadAsphaltCalculator
import com.syd.qcpocket.domain.calculator.ValidationBanner
import com.syd.qcpocket.domain.calculator.ValidationLevel
import com.syd.qcpocket.domain.calculator.fmt
import com.syd.qcpocket.domain.calculator.toCleanDouble
import com.syd.qcpocket.ui.components.CopySummaryButton
import com.syd.qcpocket.ui.components.NotionCard
import com.syd.qcpocket.ui.components.NotionNumberField
import com.syd.qcpocket.ui.components.NotionPastelCard
import com.syd.qcpocket.ui.components.NotionPillTab
import com.syd.qcpocket.ui.components.NotionTagChip
import com.syd.qcpocket.ui.components.ResultMetricRow
import com.syd.qcpocket.ui.components.ValidationBannerCard
import com.syd.qcpocket.ui.theme.Notion
import com.syd.qcpocket.ui.viewmodel.CalculatorType

@Composable
fun CalculatorHubScreen(
    onSelectCalculator: (CalculatorType) -> Unit
) {
    val c = Notion.colors
    val tints = listOf(c.tintLavender, c.tintPeach, c.tintSky, c.tintMint, c.tintYellow, c.tintRose)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Kalkulator QC Lapangan", style = MaterialTheme.typography.headlineLarge, color = c.ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "Seluruh konstanta dan validasi kelulusan mengacu langsung ke SNI & RKS SR NTT.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.slate
            )
            Spacer(Modifier.height(6.dp))
        }
        itemsIndexed(CalculatorType.entries) { idx, calc ->
            NotionPastelCard(
                tint = tints[idx % tints.size],
                onClick = { onSelectCalculator(calc) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        NotionTagChip(
                            text = "K${idx + 1} · ${calc.badge}",
                            background = c.canvas.copy(alpha = 0.78f),
                            textColor = c.ink
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(calc.title, style = MaterialTheme.typography.titleLarge, color = c.ink)
                        Spacer(Modifier.height(2.dp))
                        Text(calc.subtitle, style = MaterialTheme.typography.bodyMedium, color = c.charcoal)
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = c.charcoal
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorDetailScaffold(
    type: CalculatorType,
    db: RksMasterDatabase,
    onBack: () -> Unit,
    onOpenRfiId: (String) -> Unit
) {
    val c = Notion.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        // Editorial Sticky Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.canvas)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = c.ink
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(type.title, style = MaterialTheme.typography.titleLarge, color = c.ink)
                Text(type.badge, style = MaterialTheme.typography.labelMedium, color = c.slate)
            }
        }
        HorizontalDivider(color = c.hairline)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (type) {
                CalculatorType.CONCRETE_GRADE -> ConcreteGradeCalcContent(db)
                CalculatorType.REBAR -> RebarCalcContent(db, onOpenRfiId)
                CalculatorType.CONCRETE_VOLUME -> ConcreteVolumeCalcContent(onOpenRfiId)
                CalculatorType.MASONRY_FINISH -> MasonryFinishCalcContent(onOpenRfiId)
                CalculatorType.ROAD_ASPHALT -> RoadAsphaltCalcContent(db)
                CalculatorType.DRAINAGE -> DrainageCalcContent(onOpenRfiId)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ==================== K1: MUTU BETON & CEK UJI TEKAN ====================
@Composable
private fun ConcreteGradeCalcContent(db: RksMasterDatabase) {
    val c = Notion.colors
    var mode by remember { mutableIntStateOf(0) } // 0: Konversi, 1: Uji Silinder, 2: Core Drill
    var kInput by remember { mutableStateOf("300") }
    var fcInput by remember { mutableStateOf("25.0") }

    var targetFc by remember { mutableStateOf("25") }
    var s1 by remember { mutableStateOf("26.4") }
    var s2 by remember { mutableStateOf("24.8") }
    var s3 by remember { mutableStateOf("25.5") }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NotionPillTab("Konversi K <-> fc'", mode == 0, { mode = 0 })
        NotionPillTab("Cek Uji Silinder", mode == 1, { mode = 1 })
        NotionPillTab("Cek Core Drill", mode == 2, { mode = 2 })
    }

    when (mode) {
        0 -> {
            NotionCard {
                Text("Preset Mutu Beton SR NTT", style = MaterialTheme.typography.labelMedium, color = c.slate)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf("B0" to 7.4, "K-125" to 10.0, "K-225" to 18.68, "K-300" to 25.0, "K-350" to 30.0, "K-500" to 42.0, "K-600" to 52.0)
                    presets.forEach { (kLabel, fcVal) ->
                        NotionTagChip(
                            text = "$kLabel (${fcVal.fmt(if (fcVal % 1.0 == 0.0) 0 else 2)} MPa)",
                            background = c.tintLavender,
                            textColor = c.brandPurple800,
                            onClick = {
                                fcInput = fcVal.fmt(2)
                                kInput = ConcreteGradeCalculator.fcToK(fcVal).fmt(0)
                            }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NotionNumberField(
                        label = "Mutu Kubus (K)",
                        value = kInput,
                        onValueChange = {
                            kInput = it
                            it.toCleanDouble()?.let { k ->
                                fcInput = ConcreteGradeCalculator.kToFc(k).fmt(2)
                            }
                        },
                        unit = "kg/cm²",
                        modifier = Modifier.weight(1f)
                    )
                    NotionNumberField(
                        label = "Mutu Silinder (fc')",
                        value = fcInput,
                        onValueChange = {
                            fcInput = it
                            it.toCleanDouble()?.let { fc ->
                                kInput = ConcreteGradeCalculator.fcToK(fc).fmt(1)
                            }
                        },
                        unit = "MPa",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = db.calculatorConstants.concreteConversion.formulaNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.slate
                )
            }

            NotionCard(padding = 12.dp) {
                Text("Tabel Pemakaian Mutu di SR NTT", style = MaterialTheme.typography.titleMedium, color = c.ink)
                Spacer(Modifier.height(8.dp))
                db.calculatorConstants.concreteConversion.table.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${row.mutuK}  ≈  fc' ${row.fcMpa} MPa", style = MaterialTheme.typography.titleMedium, color = c.ink)
                            Text(row.penggunaanSrNtt, style = MaterialTheme.typography.bodyMedium, color = c.slate)
                        }
                    }
                    if (idx < db.calculatorConstants.concreteConversion.table.lastIndex) {
                        HorizontalDivider(color = c.hairlineSoft)
                    }
                }
            }

            CopySummaryButton(
                summaryText = "Konversi Mutu Beton (QCPocket SYD)\n• K = $kInput kg/cm²\n• fc' = $fcInput MPa\n• Faktor konversi = 0,083 (SNI/RKS SR NTT)"
            )
        }

        1 -> {
            NotionCard {
                NotionNumberField("Target Mutu Rencana (fc')", targetFc, { targetFc = it }, "MPa")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotionNumberField("Uji 1", s1, { s1 = it }, "MPa", Modifier.weight(1f))
                    NotionNumberField("Uji 2", s2, { s2 = it }, "MPa", Modifier.weight(1f))
                    NotionNumberField("Uji 3", s3, { s3 = it }, "MPa", Modifier.weight(1f))
                }
            }
            val res = ConcreteGradeCalculator.checkCylinders(
                targetFc.toCleanDouble() ?: 25.0,
                s1.toCleanDouble() ?: 0.0,
                s2.toCleanDouble() ?: 0.0,
                s3.toCleanDouble() ?: 0.0
            )
            NotionCard {
                ResultMetricRow("Rata-rata 3 Uji Berurutan", "${res.avg3.fmt(2)} MPa", highlight = true)
                ResultMetricRow("Nilai Uji Minimum Individu", "${res.minVal.fmt(2)} MPa")
                ResultMetricRow("Batas Minimum (fc' - 3,5 MPa)", "${res.minLimit.fmt(2)} MPa")
            }
            ValidationBannerCard(
                ValidationBanner(
                    level = if (res.passed) ValidationLevel.PASS else ValidationLevel.FAIL,
                    title = if (res.passed) "LULUS Kriteria SNI 2847 & RKS Psl 2.5.13.6" else "TIDAK LULUS — Perlu Evaluasi / Core Drill",
                    detail = if (res.passed) {
                        "Rata-rata >= fc' dan seluruh hasil individu >= fc' - 3,5 MPa."
                    } else {
                        "Salah satu syarat gagal (Rata-rata lulus: ${res.avgPassed}, Min individu lulus: ${res.minPassed}). Lanjutkan uji non-destruktif (Hammer/UPV) atau Core Drill."
                    }
                )
            )
            CopySummaryButton(
                summaryText = "Cek Uji Silinder Beton (SNI 2847 / RKS SR NTT)\n• Target fc': $targetFc MPa\n• Data 3 Uji: $s1, $s2, $s3 MPa\n• Rata-rata: ${res.avg3.fmt(2)} MPa | Min: ${res.minVal.fmt(2)} MPa (batas ${res.minLimit.fmt(2)} MPa)\n• Status: ${if (res.passed) "LULUS" else "TIDAK LULUS"}"
            )
        }

        2 -> {
            NotionCard {
                NotionNumberField("Target Mutu Rencana (fc')", targetFc, { targetFc = it }, "MPa")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotionNumberField("Core 1", s1, { s1 = it }, "MPa", Modifier.weight(1f))
                    NotionNumberField("Core 2", s2, { s2 = it }, "MPa", Modifier.weight(1f))
                    NotionNumberField("Core 3", s3, { s3 = it }, "MPa", Modifier.weight(1f))
                }
            }
            val res = ConcreteGradeCalculator.checkCoreDrill(
                targetFc.toCleanDouble() ?: 25.0,
                s1.toCleanDouble() ?: 0.0,
                s2.toCleanDouble() ?: 0.0,
                s3.toCleanDouble() ?: 0.0
            )
            NotionCard {
                ResultMetricRow("Rata-rata 3 Core (>=85% fc')", "${res.avg3.fmt(2)} / ${res.avgLimit.fmt(2)} MPa", highlight = true)
                ResultMetricRow("Minimum 1 Core (>=75% fc')", "${res.minVal.fmt(2)} / ${res.minLimit.fmt(2)} MPa")
            }
            ValidationBannerCard(
                ValidationBanner(
                    level = if (res.passed) ValidationLevel.PASS else ValidationLevel.FAIL,
                    title = if (res.passed) "LULUS Kriteria Core Drill (ASTM C42 & RKS Psl 2.5.13.8)" else "TIDAK LULUS Core Drill — Evaluasi Struktur",
                    detail = "Minimal 3 core diameter >=2 inch diambil pada lokasi yang ditentukan MK."
                )
            )
            CopySummaryButton(
                summaryText = "Cek Core Drill Beton (RKS Psl 2.5.13.8)\n• Target fc': $targetFc MPa\n• 3 Core: $s1, $s2, $s3 MPa\n• Rata-rata: ${res.avg3.fmt(2)} MPa (syarat >=${res.avgLimit.fmt(2)})\n• Minimum: ${res.minVal.fmt(2)} MPa (syarat >=${res.minLimit.fmt(2)})\n• Status: ${if (res.passed) "LULUS" else "TIDAK LULUS"}"
            )
        }
    }
}

// ==================== K2: BESI TULANGAN & RASIO ====================
@Composable
private fun RebarCalcContent(
    db: RksMasterDatabase,
    onOpenRfiId: (String) -> Unit
) {
    val c = Notion.colors
    var subTab by remember { mutableIntStateOf(0) } // 0: Berat & Batang, 1: Rasio Tulangan
    val diameters = listOf(6, 8, 10, 12, 13, 16, 19, 22, 25, 29, 32)
    var selectedD by remember { mutableIntStateOf(16) }
    var qtyStr by remember { mutableStateOf("24") }
    var lenStr by remember { mutableStateOf("6.0") }
    var wasteStr by remember { mutableStateOf("5") }

    var isColumn by remember { mutableStateOf(true) }
    var widthMm by remember { mutableStateOf("400") }
    var heightMm by remember { mutableStateOf("400") }
    var barCount by remember { mutableStateOf("12") }
    var ratioD by remember { mutableIntStateOf(19) }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NotionPillTab("Berat & Batang (12 m)", subTab == 0, { subTab = 0 })
        NotionPillTab("Rasio Tulangan (ρ)", subTab == 1, { subTab = 1 })
    }

    if (subTab == 0) {
        NotionCard {
            Text("Pilih Diameter Tulangan (SNI 2052)", style = MaterialTheme.typography.labelMedium, color = c.slate)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                diameters.forEach { d ->
                    val prefix = if (d <= 8) "P$d" else "D$d"
                    NotionPillTab(prefix, selectedD == d, { selectedD = d })
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionNumberField("Jumlah Batang", qtyStr, { qtyStr = it }, "bh", Modifier.weight(1f), isDecimal = false)
                NotionNumberField("Panjang / Potong", lenStr, { lenStr = it }, "m", Modifier.weight(1f))
                NotionNumberField("Waste", wasteStr, { wasteStr = it }, "%", Modifier.weight(0.8f))
            }
        }
        val res = RebarCalculator.calculateWeight(
            dMm = selectedD,
            qty = qtyStr.toIntOrNull() ?: 0,
            lengthPerBarM = lenStr.toCleanDouble() ?: 0.0,
            wastePct = wasteStr.toCleanDouble() ?: 0.0
        )
        NotionCard {
            ResultMetricRow("Berat Satuan (SNI 2052)", "${res.kgPerMeter.fmt(3)} kg/m")
            ResultMetricRow("Total Panjang Bersih", "${res.totalLengthM.fmt(1)} m'")
            ResultMetricRow("Berat Bersih", "${res.netWeightKg.fmt(2)} kg")
            ResultMetricRow("Berat Pesan (+$wasteStr% waste)", "${res.orderWeightKg.fmt(2)} kg (${res.tonase.fmt(3)} ton)", highlight = true)
            ResultMetricRow("Kebutuhan Batang Standar 12 m", "${res.totalBars12m} batang", highlight = true)
            HorizontalDivider(color = c.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
            ResultMetricRow("Uji Lab (RKS Psl 2.4.5: 2/25 ton)", "${res.labSamplesPer25Ton} sampel")
            ResultMetricRow("Uji Lab (RKS Psl 2.2.2: 3/30 ton)", "${res.labSamplesPer30Ton} sampel")
        }
        ValidationBannerCard(
            ValidationBanner(
                level = ValidationLevel.WARNING,
                title = "Cek Mutu BJTS 420B & Konflik Frekuensi Uji Lab",
                detail = "Wajib BJTS 420B (fy>=420 MPa, fu>=525 MPa) untuk >=D10 dari 1 pabrikan + Mill Certificate. Uji lab boleh disaksikan daring jika lab lokal tidak ada (Psl 2.4.5.4).",
                rfiRef = "RFI-004"
            ),
            onRfiClick = onOpenRfiId
        )
        CopySummaryButton(
            summaryText = "Hitung Besi Tulangan SNI 2052 (QCPocket SYD)\n• Diameter: D$selectedD (${res.kgPerMeter.fmt(3)} kg/m)\n• $qtyStr bh × $lenStr m = ${res.totalLengthM.fmt(1)} m'\n• Berat Bersih: ${res.netWeightKg.fmt(2)} kg\n• Berat Pesan (+$wasteStr%): ${res.orderWeightKg.fmt(2)} kg (${res.totalBars12m} btg @12m)"
        )
    } else {
        NotionCard {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionPillTab("Kolom", isColumn, { isColumn = true })
                NotionPillTab("Balok", !isColumn, { isColumn = false })
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotionNumberField("Lebar (b)", widthMm, { widthMm = it }, "mm", Modifier.weight(1f))
                NotionNumberField("Tinggi (h)", heightMm, { heightMm = it }, "mm", Modifier.weight(1f))
                NotionNumberField("Jml Besi (n)", barCount, { barCount = it }, "bh", Modifier.weight(0.9f), isDecimal = false)
            }
            Spacer(Modifier.height(10.dp))
            Text("Diameter Tulangan Utama", style = MaterialTheme.typography.labelMedium, color = c.slate)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 12, 13, 16, 19, 22, 25, 29, 32).forEach { d ->
                    NotionPillTab("D$d", ratioD == d, { ratioD = d })
                }
            }
        }
        val res = RebarCalculator.calculateRatio(
            isColumn = isColumn,
            widthMm = widthMm.toCleanDouble() ?: 0.0,
            heightMm = heightMm.toCleanDouble() ?: 0.0,
            count = barCount.toIntOrNull() ?: 0,
            dMm = ratioD
        )
        NotionCard {
            ResultMetricRow("Luas Penampang Beton (Ag)", "${res.agMm2.fmt(0)} mm²")
            ResultMetricRow("Total Luas Tulangan (As)", "${res.asMm2.fmt(1)} mm²")
            ResultMetricRow("Rasio Tulangan (ρ = As/Ag)", "${res.rhoPercent.fmt(2)} %", highlight = true)
        }
        res.banners.forEach { ValidationBannerCard(it, onRfiClick = onOpenRfiId) }
        CopySummaryButton(
            summaryText = "Cek Rasio Tulangan ${if (isColumn) "Kolom" else "Balok"} (QCPocket SYD)\n• Penampang: ${widthMm}×${heightMm} mm (Ag = ${res.agMm2.fmt(0)} mm²)\n• Tulangan: ${barCount}D$ratioD (As = ${res.asMm2.fmt(1)} mm²)\n• Rasio ρ = ${res.rhoPercent.fmt(2)}%\n• Status: ${res.banners.firstOrNull()?.title.orEmpty()}"
        )
    }
}

// ==================== K3: VOLUME BETON & KUOTA SILINDER ====================
@Composable
private fun ConcreteVolumeCalcContent(onOpenRfiId: (String) -> Unit) {
    var isCylinder by remember { mutableStateOf(false) }
    var isCritical by remember { mutableStateOf(true) }
    var dimA by remember { mutableStateOf("0.40") }
    var dimB by remember { mutableStateOf("0.40") }
    var dimC by remember { mutableStateOf("4.00") }
    var qtyStr by remember { mutableStateOf("20") }
    var wasteStr by remember { mutableStateOf("5") }

    NotionCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionPillTab("Persegi (Kolom/Balok/Pelat)", !isCylinder, {
                isCylinder = false
                dimA = "0.40"; dimB = "0.40"; dimC = "4.00"
            })
            NotionPillTab("Silinder / Bore Pile", isCylinder, {
                isCylinder = true
                dimA = "0.50"; dimB = "12.0"; dimC = "1.0"
            })
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionPillTab("Elemen Kritis (1/100 m³)", isCritical, { isCritical = true })
            NotionPillTab("Elemen Umum (1/150 m³)", !isCritical, { isCritical = false })
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField(
                label = if (isCylinder) "Diameter (D)" else "Panjang (P)",
                value = dimA, onValueChange = { dimA = it }, unit = "m", modifier = Modifier.weight(1f)
            )
            NotionNumberField(
                label = if (isCylinder) "Kedalaman (L)" else "Lebar (L)",
                value = dimB, onValueChange = { dimB = it }, unit = "m", modifier = Modifier.weight(1f)
            )
            if (!isCylinder) {
                NotionNumberField(
                    label = "Tinggi/Tebal",
                    value = dimC, onValueChange = { dimC = it }, unit = "m", modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Jumlah Elemen", qtyStr, { qtyStr = it }, "unit", Modifier.weight(1f), isDecimal = false)
            NotionNumberField("Waste", wasteStr, { wasteStr = it }, "%", Modifier.weight(1f))
        }
    }

    val res = ConcreteVolumeCalculator.calculate(
        isCylinder = isCylinder,
        dimA = dimA.toCleanDouble() ?: 0.0,
        dimB = dimB.toCleanDouble() ?: 0.0,
        dimC = dimC.toCleanDouble() ?: 0.0,
        qty = qtyStr.toIntOrNull() ?: 0,
        wastePct = wasteStr.toCleanDouble() ?: 0.0,
        isCriticalElement = isCritical
    )

    NotionCard {
        ResultMetricRow("Volume Bersih", "${res.netVolumeM3.fmt(2)} m³")
        ResultMetricRow("Volume Pesan (+$wasteStr%)", "${res.orderVolumeM3.fmt(2)} m³", highlight = true)
        ResultMetricRow("Truk Ready-Mix (7 m³)", "${res.readyMixTrucks7m3} truk")
        ResultMetricRow("Batch Carmix (3,5 m³)", "${res.carmixBatches35m3} batch")
        HorizontalDivider(color = Notion.colors.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Kuota Benda Uji RKS", "${res.sampleSets} sampel (${res.totalCylinders} silinder)", highlight = true)
        ResultMetricRow("Est. Semen (320 - 390 kg/m³)", "${res.cementMin320Kg.fmt(0)} - ${res.cementMin390Kg.fmt(0)} kg")
        ResultMetricRow("Est. Fly Ash 15% (Str. Bawah)", "${res.flyAshLower15Kg.fmt(0)} kg")
        ResultMetricRow("Est. Fly Ash 10% (Str. Atas)", "${res.flyAshUpper10Kg.fmt(0)} kg")
    }
    res.banners.forEach { ValidationBannerCard(it, onRfiClick = onOpenRfiId) }

    CopySummaryButton(
        summaryText = "Volume Beton & Kuota Silinder (QCPocket SYD)\n• Volume Bersih: ${res.netVolumeM3.fmt(2)} m³ | Pesan (+$wasteStr%): ${res.orderVolumeM3.fmt(2)} m³\n• Mixer 7 m³: ${res.readyMixTrucks7m3} truk | Carmix 3,5 m³: ${res.carmixBatches35m3} batch\n• Wajib Benda Uji: ${res.sampleSets} sampel = ${res.totalCylinders} silinder Ø15×30 cm"
    )
}

// ==================== K4: DINDING, PLESTER, ACIAN & HT ====================
@Composable
private fun MasonryFinishCalcContent(onOpenRfiId: (String) -> Unit) {
    var lengthStr by remember { mutableStateOf("8.0") }
    var heightStr by remember { mutableStateOf("3.5") }
    var openingStr by remember { mutableStateOf("3.6") }
    var sides by remember { mutableIntStateOf(2) }
    var plasterMm by remember { mutableStateOf("20") }
    var zone by remember { mutableStateOf(MasonryFinishCalculator.WallZone.INTERIOR) }

    NotionCard {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MasonryFinishCalculator.WallZone.entries.forEach { z ->
                NotionPillTab(z.label, zone == z, { zone = z })
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Panjang", lengthStr, { lengthStr = it }, "m", Modifier.weight(1f))
            NotionNumberField("Tinggi", heightStr, { heightStr = it }, "m", Modifier.weight(1f))
            NotionNumberField("Bukaan", openingStr, { openingStr = it }, "m²", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            NotionNumberField("Tebal Plester", plasterMm, { plasterMm = it }, "mm", Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NotionPillTab("1 Sisi", sides == 1, { sides = 1 })
                NotionPillTab("2 Sisi", sides == 2, { sides = 2 })
            }
        }
    }

    val res = MasonryFinishCalculator.calculate(
        lengthM = lengthStr.toCleanDouble() ?: 0.0,
        heightM = heightStr.toCleanDouble() ?: 0.0,
        openingM2 = openingStr.toCleanDouble() ?: 0.0,
        plasterSides = sides,
        plasterThicknessMm = plasterMm.toCleanDouble() ?: 20.0,
        zone = zone
    )

    NotionCard {
        ResultMetricRow("Luas Dinding Bersih", "${res.netWallAreaM2.fmt(2)} m²", highlight = true)
        ResultMetricRow("Luas Plesteran ($sides sisi)", "${res.plasterAreaM2.fmt(2)} m²")
        HorizontalDivider(color = Notion.colors.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Bata Ringan 60×20×10 (+5%)", "${res.aacBlocksCount} buah")
        ResultMetricRow("Thinbed 40 kg (t=3 mm)", "${res.thinbedSacks40kg} zak")
        ResultMetricRow("Plester Instan 50 kg (t=10 mm)", "${res.instantPlasterSacks50kg} zak")
        HorizontalDivider(color = Notion.colors.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Plester Konv. (${if (zone == MasonryFinishCalculator.WallZone.INTERIOR) "1:4" else "1:2 Kedap Air"})", "${res.convPlasterVolM3.fmt(2)} m³")
        ResultMetricRow("Est. Semen 40 kg / Pasir", "${res.convCementSacks40kg.fmt(1)} zak / ${res.convSandM3.fmt(2)} m³")
        if (res.waterproofAdditiveKg > 0) {
            ResultMetricRow("Aditif Kedap Air (200-250 g/zak)", "${res.waterproofAdditiveKg.fmt(2)} kg")
        }
        HorizontalDivider(color = Notion.colors.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Jika Lapis HT 60×60 (+5% waste +5% cad.)", "${res.htBoxCount} dus (cad. ${res.htAtticStock5PctM2.fmt(2)} m²)")
        ResultMetricRow("Tile Adhesive 40 kg (t=3 mm)", "${res.tileAdhesiveSacks40kg} zak")
    }
    res.banners.forEach { ValidationBannerCard(it, onRfiClick = onOpenRfiId) }

    CopySummaryButton(
        summaryText = "Kebutuhan Dinding & Plester (${zone.label})\n• Luas Bersih: ${res.netWallAreaM2.fmt(2)} m² | Plester ($sides sisi): ${res.plasterAreaM2.fmt(2)} m²\n• Bata Ringan: ${res.aacBlocksCount} bh | Thinbed 40kg: ${res.thinbedSacks40kg} zak\n• Plester Instan 50kg: ${res.instantPlasterSacks50kg} zak | Konv. (${plasterMm}mm): ${res.convCementSacks40kg.fmt(1)} zak PC + ${res.convSandM3.fmt(2)} m³ pasir"
    )
}

// ==================== K5: JALAN KAWASAN (MDP 2024 & HRS-WC) ====================
@Composable
private fun RoadAsphaltCalcContent(db: RksMasterDatabase) {
    val c = Notion.colors
    var lenStr by remember { mutableStateOf("100") }
    var widthStr by remember { mutableStateOf("4.5") }
    var lfaBStr by remember { mutableStateOf("150") }
    var lfaAStr by remember { mutableStateOf("150") }
    var primeStr by remember { mutableStateOf("0.8") }
    var hrsStr by remember { mutableStateOf("50") }
    var bjStr by remember { mutableStateOf("2.25") }

    NotionCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Panjang Jalan", lenStr, { lenStr = it }, "m", Modifier.weight(1f))
            NotionNumberField("Lebar Perkerasan", widthStr, { widthStr = it }, "m", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Tebal LFA B", lfaBStr, { lfaBStr = it }, "mm", Modifier.weight(1f))
            NotionNumberField("Tebal LFA A", lfaAStr, { lfaAStr = it }, "mm", Modifier.weight(1f))
            NotionNumberField("Prime Coat", primeStr, { primeStr = it }, "L/m²", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Tebal HRS-WC", hrsStr, { hrsStr = it }, "mm", Modifier.weight(1f))
            NotionNumberField("BJ Aspal Padat", bjStr, { bjStr = it }, "t/m³", Modifier.weight(1f))
        }
    }

    val res = RoadAsphaltCalculator.calculate(
        lengthM = lenStr.toCleanDouble() ?: 0.0,
        widthM = widthStr.toCleanDouble() ?: 0.0,
        lfaBMm = lfaBStr.toCleanDouble() ?: 150.0,
        lfaAMm = lfaAStr.toCleanDouble() ?: 150.0,
        primeRateLPerM2 = primeStr.toCleanDouble() ?: 0.8,
        hrswcMm = hrsStr.toCleanDouble() ?: 50.0,
        asphaltDensityTonPerM3 = bjStr.toCleanDouble() ?: 2.25
    )

    NotionCard {
        ResultMetricRow("Luas Hamparan Jalan", "${res.areaM2.fmt(1)} m²")
        ResultMetricRow("LFA Kelas B (Padat / Gembur)", "${res.lfaBSolidM3.fmt(1)} / ${res.lfaBLooseM3.fmt(1)} m³")
        ResultMetricRow("LFA Kelas A (Padat / Gembur)", "${res.lfaASolidM3.fmt(1)} / ${res.lfaALooseM3.fmt(1)} m³")
        ResultMetricRow("Prime Coat (Curing 24-48 jam)", "${res.primeCoatLiters.fmt(0)} L (${res.primeCoatDrums200L.fmt(1)} drum)")
        HorizontalDivider(color = c.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Tonase Aspal HRS-WC", "${res.hrswcTonase.fmt(2)} Ton", highlight = true)
        ResultMetricRow("Kuota Sand Cone / Core Drill", "${res.sandConePerLayerPoints} titik/lapis / ${res.coreDrillPoints} core")
    }
    res.banners.forEach { ValidationBannerCard(it) }

    // Quick HRS-WC Temperature Cheat Sheet
    NotionCard(backgroundColor = c.tintYellow.copy(alpha = 0.6f), padding = 12.dp) {
        Text("Kontrol Suhu & Gilasan HRS-WC (DOC-04 Psl 1.6)", style = MaterialTheme.typography.titleMedium, color = c.ink)
        Spacer(Modifier.height(6.dp))
        db.tablesReference.hrswcStages.forEach { stage ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stage.tahap, style = MaterialTheme.typography.bodyMedium, color = c.charcoal, modifier = Modifier.weight(1.1f))
                Text("${stage.suhuC} °C", style = MaterialTheme.typography.labelMedium, color = c.ink)
            }
        }
    }

    CopySummaryButton(
        summaryText = "Kebutuhan Jalan Kawasan MDP 2024 (${lenStr}m × ${widthStr}m = ${res.areaM2.fmt(1)} m²)\n• LFA B (${lfaBStr}mm): ${res.lfaBSolidM3.fmt(1)} m³ padat (${res.lfaBLooseM3.fmt(1)} m³ gembur)\n• LFA A (${lfaAStr}mm): ${res.lfaASolidM3.fmt(1)} m³ padat (${res.lfaALooseM3.fmt(1)} m³ gembur)\n• Prime Coat (${primeStr} L/m²): ${res.primeCoatLiters.fmt(0)} L (${res.primeCoatDrums200L.fmt(1)} drum)\n• HRS-WC (${hrsStr}mm, BJ ${bjStr}): ${res.hrswcTonase.fmt(2)} Ton\n• Uji Wajib: Sand Cone ${res.sandConePerLayerPoints} titik/lapis | Core Drill ${res.coreDrillPoints} titik"
    )
}

// ==================== K6: DRAINASE U-DITCH & SLOPE INVERT ====================
@Composable
private fun DrainageCalcContent(onOpenRfiId: (String) -> Unit) {
    var size by remember { mutableStateOf(DrainageCalculator.UditchSize.U40X60) }
    var lenStr by remember { mutableStateOf("60") }
    var zUpStr by remember { mutableStateOf("10.500") }
    var zDownStr by remember { mutableStateOf("10.050") }

    NotionCard {
        Text("Dimensi Bersih U-Ditch Pracetak (K-350)", style = MaterialTheme.typography.labelMedium, color = Notion.colors.slate)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DrainageCalculator.UditchSize.entries.forEach { opt ->
                NotionPillTab(opt.label, size == opt, { size = opt })
            }
        }
        Spacer(Modifier.height(12.dp))
        NotionNumberField("Panjang Jalur Saluran", lenStr, { lenStr = it }, "m")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NotionNumberField("Elevasi Invert Hulu (Z1)", zUpStr, { zUpStr = it }, "m", Modifier.weight(1f))
            NotionNumberField("Elevasi Invert Hilir (Z2)", zDownStr, { zDownStr = it }, "m", Modifier.weight(1f))
        }
    }

    val res = DrainageCalculator.calculate(
        size = size,
        lengthM = lenStr.toCleanDouble() ?: 0.0,
        upstreamElevM = zUpStr.toCleanDouble() ?: 0.0,
        downstreamElevM = zDownStr.toCleanDouble() ?: 0.0
    )

    NotionCard {
        ResultMetricRow("Kemiringan Dasar (Slope)", "${res.slopePercent.fmt(2)} %", highlight = true)
        ResultMetricRow("Beda Tinggi (Z1 - Z2)", "${res.elevationDiffM.fmt(3)} m")
        ResultMetricRow("Batas Error Optis (E <= 8√K)", "+- ${res.maxOpticalErrorMm.fmt(2)} mm")
        HorizontalDivider(color = Notion.colors.hairlineSoft, modifier = Modifier.padding(vertical = 6.dp))
        ResultMetricRow("Kebutuhan U-Ditch & Cover (@1,2 m)", "${res.unitsCount} unit", highlight = true)
        ResultMetricRow("Lebar Galian Wajib (+60 cm)", "${res.trenchWidthM.fmt(2)} m")
        ResultMetricRow("Pasir Alas Padat (10 cm) / Gembur", "${res.sandBeddingSolidM3.fmt(2)} / ${res.sandBeddingLooseM3.fmt(2)} m³")
    }
    res.banners.forEach { ValidationBannerCard(it, onRfiClick = onOpenRfiId) }

    CopySummaryButton(
        summaryText = "Cek Drainase U-Ditch ${size.label} (DOC-04)\n• Panjang: $lenStr m (${res.unitsCount} unit @1,2 m)\n• Invert Hulu $zUpStr m -> Hilir $zDownStr m | Slope = ${res.slopePercent.fmt(2)}%\n• Lebar Galian Wajib: ${res.trenchWidthM.fmt(2)} m | Pasir Alas Padat: ${res.sandBeddingSolidM3.fmt(2)} m³\n• Batas Error Leveling Optis: +- ${res.maxOpticalErrorMm.fmt(2)} mm"
    )
}
