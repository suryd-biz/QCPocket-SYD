package com.syd.qcpocket.domain.calculator

import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sqrt

enum class ValidationLevel { PASS, WARNING, FAIL }

data class ValidationBanner(
    val level: ValidationLevel,
    val title: String,
    val detail: String,
    val rfiRef: String? = null
)

fun String.toCleanDouble(): Double? =
    this.trim().replace(',', '.').toDoubleOrNull()

fun Double.fmt(decimals: Int = 2): String =
    String.format(Locale.US, "%.${decimals}f", this)

// ================= K1: MUTU BETON & CEK UJI TEKAN =================
object ConcreteGradeCalculator {
    const val K_TO_FC_FACTOR = 0.083

    fun kToFc(kValue: Double): Double = kValue * K_TO_FC_FACTOR
    fun fcToK(fcValue: Double): Double = fcValue / K_TO_FC_FACTOR

    data class CylinderCheckResult(
        val avg3: Double,
        val minVal: Double,
        val minLimit: Double,
        val avgPassed: Boolean,
        val minPassed: Boolean
    ) {
        val passed: Boolean get() = avgPassed && minPassed
    }

    fun checkCylinders(targetFc: Double, c1: Double, c2: Double, c3: Double): CylinderCheckResult {
        val avg = (c1 + c2 + c3) / 3.0
        val minVal = minOf(c1, c2, c3)
        val minLimit = targetFc - 3.5
        return CylinderCheckResult(
            avg3 = avg,
            minVal = minVal,
            minLimit = minLimit,
            avgPassed = avg >= targetFc,
            minPassed = minVal >= minLimit
        )
    }

    data class CoreDrillCheckResult(
        val avg3: Double,
        val minVal: Double,
        val avgLimit: Double,
        val minLimit: Double,
        val avgPassed: Boolean,
        val minPassed: Boolean
    ) {
        val passed: Boolean get() = avgPassed && minPassed
    }

    fun checkCoreDrill(targetFc: Double, c1: Double, c2: Double, c3: Double): CoreDrillCheckResult {
        val avg = (c1 + c2 + c3) / 3.0
        val minVal = minOf(c1, c2, c3)
        val avgLimit = 0.85 * targetFc
        val minLimit = 0.75 * targetFc
        return CoreDrillCheckResult(
            avg3 = avg,
            minVal = minVal,
            avgLimit = avgLimit,
            minLimit = minLimit,
            avgPassed = avg >= avgLimit,
            minPassed = minVal >= minLimit
        )
    }
}

// ================= K2: BESI TULANGAN & RASIO =================
object RebarCalculator {
    fun weightPerMeter(dMm: Int): Double = 0.006165 * dMm * dMm
    fun areaMm2(dMm: Int): Double = (PI / 4.0) * dMm * dMm

    data class RebarWeightResult(
        val kgPerMeter: Double,
        val totalLengthM: Double,
        val netWeightKg: Double,
        val orderWeightKg: Double,
        val totalBars12m: Int,
        val tonase: Double,
        val labSamplesPer25Ton: Int,
        val labSamplesPer30Ton: Int
    )

    fun calculateWeight(dMm: Int, qty: Int, lengthPerBarM: Double, wastePct: Double): RebarWeightResult {
        val wpm = weightPerMeter(dMm)
        val totalLen = qty * lengthPerBarM
        val netKg = wpm * totalLen
        val factor = 1.0 + (wastePct / 100.0)
        val orderKg = netKg * factor
        val bars12 = ceil((totalLen * factor) / 12.0).toInt()
        val ton = orderKg / 1000.0
        val s25 = if (ton > 0) maxOf(1, ceil(ton / 25.0).toInt()) * 2 else 0
        val s30 = if (ton > 0) maxOf(1, ceil(ton / 30.0).toInt()) * 3 else 0
        return RebarWeightResult(wpm, totalLen, netKg, orderKg, bars12, ton, s25, s30)
    }

    data class RebarRatioResult(
        val asMm2: Double,
        val agMm2: Double,
        val rhoPercent: Double,
        val banners: List<ValidationBanner>
    )

    fun calculateRatio(isColumn: Boolean, widthMm: Double, heightMm: Double, count: Int, dMm: Int): RebarRatioResult {
        val asTotal = count * areaMm2(dMm)
        val ag = widthMm * heightMm
        val rho = if (ag > 0) (asTotal / ag) * 100.0 else 0.0
        val banners = mutableListOf<ValidationBanner>()

        if (isColumn) {
            if (rho < 1.0) {
                banners += ValidationBanner(
                    ValidationLevel.FAIL,
                    "Rasio Kolom < 1,0% (SNI 2847)",
                    "Rasio tulangan longitudinal kolom minimum menurut SNI 2847:2019 adalah 1,0%."
                )
            } else if (rho > 8.0) {
                banners += ValidationBanner(
                    ValidationLevel.FAIL,
                    "Rasio Kolom > 8,0% (SNI 2847)",
                    "Melebihi batas maksimum SNI 2847 (8%, atau 6% pada zona sambungan lewatan)."
                )
            } else if (rho > 3.0) {
                banners += ValidationBanner(
                    ValidationLevel.WARNING,
                    "WAJIB Coupler Tipe 2 (RKS Psl 2.2.2.f)",
                    "Rasio tulangan kolom > 3,0%. RKS SR NTT mewajibkan sambungan mekanis Tipe 2 (>=125% fy & >=100% fu) secara staggered."
                )
            } else {
                banners += ValidationBanner(
                    ValidationLevel.PASS,
                    "Rasio Kolom Memenuhi SNI & RKS",
                    "Berada di rentang aman 1,0% - 3,0% (sambungan lewatan staggered di tengah bentang diizinkan)."
                )
            }
        } else {
            val rhoMinBeam = (1.4 / 420.0) * 100.0 // ~0.33% untuk BJTS 420
            if (rho < rhoMinBeam) {
                banners += ValidationBanner(
                    ValidationLevel.WARNING,
                    "Rasio Balok < 0,33% (SNI 2847)",
                    "Cek ulang tulangan minimum balok lentur BJTS 420 (rho_min ≈ 0,33% terhadap b×d)."
                )
            } else if (rho > 2.5) {
                banners += ValidationBanner(
                    ValidationLevel.WARNING,
                    "Rasio Balok > 2,5% (Rangka Pemikul Momen Khusus)",
                    "SNI 2847:2019 membatasi rasio tulangan tarik balok SRPMK maksimum 2,5%."
                )
            } else {
                banners += ValidationBanner(
                    ValidationLevel.PASS,
                    "Rasio Balok Dalam Rentang Wajar",
                    "Pastikan jarak bersih tulangan paralel >= 1,2× ukuran agregat kasar maksimum (RKS Psl 2.4.7)."
                )
            }
        }
        return RebarRatioResult(asTotal, ag, rho, banners)
    }
}

// ================= K3: VOLUME BETON & KUOTA SILINDER =================
object ConcreteVolumeCalculator {
    data class ConcreteVolumeResult(
        val netVolumeM3: Double,
        val orderVolumeM3: Double,
        val readyMixTrucks7m3: Int,
        val carmixBatches35m3: Int,
        val cementMin320Kg: Double,
        val cementMin390Kg: Double,
        val flyAshLower15Kg: Double,
        val flyAshUpper10Kg: Double,
        val sampleSets: Int,
        val totalCylinders: Int,
        val banners: List<ValidationBanner>
    )

    fun calculate(
        isCylinder: Boolean,
        dimA: Double, // panjang (m) atau diameter (m)
        dimB: Double, // lebar (m) atau kedalaman/tinggi (m)
        dimC: Double, // tinggi/tebal (m) - hanya persegi
        qty: Int,
        wastePct: Double,
        isCriticalElement: Boolean
    ): ConcreteVolumeResult {
        val unitVol = if (isCylinder) {
            (PI / 4.0) * dimA * dimA * dimB
        } else {
            dimA * dimB * dimC
        }
        val netVol = unitVol * qty
        val orderVol = netVol * (1.0 + wastePct / 100.0)
        val trucks7 = if (orderVol > 0) ceil(orderVol / 7.0).toInt() else 0
        val carmix = if (orderVol > 0) ceil(orderVol / 3.5).toInt() else 0

        val threshold = if (isCriticalElement) 100.0 else 150.0
        val sets = if (orderVol > 0) maxOf(1, ceil(orderVol / threshold).toInt()) else 0
        val cylinders = sets * 10

        val banners = listOf(
            ValidationBanner(
                ValidationLevel.PASS,
                "Kuota Benda Uji RKS: $sets Sampel ($cylinders Silinder Ø15×30 cm)",
                "Rincian: ${sets * 3} uji 7 hr, ${sets * 3} uji 14 hr, ${sets * 3} uji 28 hr + $sets cadangan. Min. 1 sampel/hari/mutu (DOC-01 Psl 2.5.13.5)."
            ),
            ValidationBanner(
                ValidationLevel.WARNING,
                "Cek Konflik Kadar Semen & Suhu Cor",
                "RKS Psl 2.2.3 mensyaratkan semen >=320 kg/m3 sedangkan Psl 2.5.11 >=390 kg/m3. WCR maks. 0,40 (wajib plasticizer).",
                rfiRef = "RFI-002"
            )
        )

        return ConcreteVolumeResult(
            netVolumeM3 = netVol,
            orderVolumeM3 = orderVol,
            readyMixTrucks7m3 = trucks7,
            carmixBatches35m3 = carmix,
            cementMin320Kg = orderVol * 320.0,
            cementMin390Kg = orderVol * 390.0,
            flyAshLower15Kg = orderVol * 390.0 * 0.15,
            flyAshUpper10Kg = orderVol * 390.0 * 0.10,
            sampleSets = sets,
            totalCylinders = cylinders,
            banners = banners
        )
    }
}

// ================= K4: DINDING, PLESTER, ACIAN & HT =================
object MasonryFinishCalculator {
    enum class WallZone(val label: String, val maxAreaKp: Double) {
        INTERIOR("Interior (KP / 12 m²)", 12.0),
        EKSTERIOR("Eksterior (KP / 8-9 m²)", 8.0),
        BASAH("Area Basah / Toilet (Trasram 1:2)", 12.0)
    }

    data class MasonryResult(
        val netWallAreaM2: Double,
        val plasterAreaM2: Double,
        val aacBlocksCount: Int,
        val thinbedSacks40kg: Int,
        val instantPlasterSacks50kg: Int,
        val convPlasterVolM3: Double,
        val convCementSacks40kg: Double,
        val convSandM3: Double,
        val waterproofAdditiveKg: Double,
        val htBoxCount: Int,
        val htAtticStock5PctM2: Double,
        val tileAdhesiveSacks40kg: Int,
        val banners: List<ValidationBanner>
    )

    fun calculate(
        lengthM: Double,
        heightM: Double,
        openingM2: Double,
        plasterSides: Int,
        plasterThicknessMm: Double,
        zone: WallZone
    ): MasonryResult {
        val netArea = maxOf(0.0, (lengthM * heightM) - openingM2)
        val plasterArea = netArea * plasterSides
        val aacCount = ceil(netArea * 8.333 * 1.05).toInt()
        val thinbed = if (netArea > 0) ceil(netArea / 12.0).toInt() else 0 // 11-13 m2/zak 40 kg
        val instPlaster = if (plasterArea > 0) ceil(plasterArea / 2.5).toInt() else 0 // 2,5 m2/zak 50 kg bata ringan

        val plasterVol = plasterArea * (plasterThicknessMm / 1000.0) * 1.15 // 15% faktor susut/waste
        val isWaterproofMix = (zone != WallZone.INTERIOR)
        // Estimasi kebutuhan semen & pasir konvensional: 1:2 (~10,2 zak 40kg/m3, 0,85 m3 pasir) | 1:4 (~6,5 zak 40kg/m3, 1,05 m3 pasir)
        val cementSacks = if (isWaterproofMix) plasterVol * 10.2 else plasterVol * 6.5
        val sandM3 = if (isWaterproofMix) plasterVol * 0.85 else plasterVol * 1.05
        val wpAdditiveKg = if (isWaterproofMix) cementSacks * 0.225 else 0.0 // 200-250 gr per 40 kg semen

        // HT 60x60 cm (1 dus = 4 keping = 1,44 m2) + 5% waste + 5% attic stock wajib RKS
        val htAtticM2 = netArea * 0.05
        val htBoxes = if (netArea > 0) ceil((netArea * 1.10) / 1.44).toInt() else 0
        val tileAdh = if (netArea > 0) ceil(netArea / 7.5).toInt() else 0 // 7-8 m2 / 40 kg

        val banners = mutableListOf<ValidationBanner>()
        if (netArea > zone.maxAreaKp || heightM > 3.0) {
            banners += ValidationBanner(
                ValidationLevel.WARNING,
                "WAJIB Kolom Praktis & Ring Balok (RKS Psl 2.3.3)",
                "Luas bidang (${netArea.fmt(1)} m²) atau tinggi (${heightM.fmt(1)} m) melampaui batas (Int <=12 m², Eks <=8-9 m², H <=3 m). Pasang KP 10×10 (4D10, D8-20) + angkur D10 @1 m.",
                rfiRef = "RFI-023"
            )
        }
        if (plasterThicknessMm > 20.0) {
            banners += ValidationBanner(
                ValidationLevel.WARNING,
                "Tebal Plester > 20 mm — WAJIB Kawat Ayam",
                "Sesuai DOC-02 Psl 3.3.4.14, ketebalan plesteran melebihi 2 cm wajib diperkuat kawat ayam."
            )
        }
        banners += ValidationBanner(
            ValidationLevel.PASS,
            "Jadwal Curing & Tunggu Finishing RKS",
            "Acian tunggu plester >=8 hari; siram 2×/hari selama 7 hari; pengecatan tunggu plester >14 hari. Cadangan HT 5% (${htAtticM2.fmt(2)} m²) wajib diserahkan ke Owner."
        )

        return MasonryResult(
            netWallAreaM2 = netArea,
            plasterAreaM2 = plasterArea,
            aacBlocksCount = aacCount,
            thinbedSacks40kg = thinbed,
            instantPlasterSacks50kg = instPlaster,
            convPlasterVolM3 = plasterVol,
            convCementSacks40kg = cementSacks,
            convSandM3 = sandM3,
            waterproofAdditiveKg = wpAdditiveKg,
            htBoxCount = htBoxes,
            htAtticStock5PctM2 = htAtticM2,
            tileAdhesiveSacks40kg = tileAdh,
            banners = banners
        )
    }
}

// ================= K5: JALAN KAWASAN (MDP 2024 & HRS-WC) =================
object RoadAsphaltCalculator {
    data class RoadResult(
        val areaM2: Double,
        val lfaBSolidM3: Double,
        val lfaBLooseM3: Double,
        val lfaASolidM3: Double,
        val lfaALooseM3: Double,
        val primeCoatLiters: Double,
        val primeCoatDrums200L: Double,
        val hrswcSolidM3: Double,
        val hrswcTonase: Double,
        val sandConePerLayerPoints: Int,
        val coreDrillPoints: Int,
        val banners: List<ValidationBanner>
    )

    fun calculate(
        lengthM: Double,
        widthM: Double,
        lfaBMm: Double,
        lfaAMm: Double,
        primeRateLPerM2: Double,
        hrswcMm: Double,
        asphaltDensityTonPerM3: Double
    ): RoadResult {
        val area = lengthM * widthM
        val lfaBSolid = area * (lfaBMm / 1000.0)
        val lfaBLoose = lfaBSolid * 1.25
        val lfaASolid = area * (lfaAMm / 1000.0)
        val lfaALoose = lfaASolid * 1.25
        val primeL = area * primeRateLPerM2
        val primeDrums = primeL / 200.0
        val hrsVol = area * (hrswcMm / 1000.0)
        val hrsTon = hrsVol * asphaltDensityTonPerM3

        val sandCone = if (lengthM > 0) maxOf(1, ceil(lengthM / 50.0).toInt()) else 0
        val coreDrill = sandCone * 2

        val banners = mutableListOf<ValidationBanner>()
        if (primeRateLPerM2 < 0.4 || primeRateLPerM2 > 1.3) {
            banners += ValidationBanner(
                ValidationLevel.FAIL,
                "Takaran Prime Coat di Luar Spesifikasi",
                "RKS DOC-04 Psl 1.5 menetapkan rentang takaran Prime Coat 0,4 - 1,3 L/m² (toleransi +-5% JMF)."
            )
        }
        if (hrswcMm < 50.0) {
            banners += ValidationBanner(
                ValidationLevel.FAIL,
                "Tebal HRS-WC < 50 mm (MDP 2024)",
                "Tebal padat nominal wajib >=50 mm (gembur 60-63 mm, toleransi +-3 mm)."
            )
        }
        banners += ValidationBanner(
            ValidationLevel.PASS,
            "Kuota Uji Wajib MDP 2024 (Panjang ${lengthM.fmt(0)} m)",
            "Sand Cone & DCP: min. $sandCone titik/lapis (LFA >=100% MDD, Subgrade >=95% MDD). Tray Test: >=3 titik/hari (penetrasi >=10 mm). Core Drill HRS-WC: min. $coreDrill titik (kepadatan >=97% JMF)."
        )

        return RoadResult(
            areaM2 = area,
            lfaBSolidM3 = lfaBSolid,
            lfaBLooseM3 = lfaBLoose,
            lfaASolidM3 = lfaASolid,
            lfaALooseM3 = lfaALoose,
            primeCoatLiters = primeL,
            primeCoatDrums200L = primeDrums,
            hrswcSolidM3 = hrsVol,
            hrswcTonase = hrsTon,
            sandConePerLayerPoints = sandCone,
            coreDrillPoints = coreDrill,
            banners = banners
        )
    }
}

// ================= K6: DRAINASE U-DITCH & SLOPE INVERT =================
object DrainageCalculator {
    enum class UditchSize(val label: String, val outerWidthM: Double, val outerHeightM: Double) {
        U40X40("40 × 40 cm", 0.54, 0.48),
        U40X60("40 × 60 cm", 0.54, 0.68),
        U60X80("60 × 80 cm", 0.76, 0.89)
    }

    data class DrainageResult(
        val unitsCount: Int,
        val trenchWidthM: Double,
        val sandBeddingSolidM3: Double,
        val sandBeddingLooseM3: Double,
        val slopePercent: Double,
        val elevationDiffM: Double,
        val maxOpticalErrorMm: Double,
        val banners: List<ValidationBanner>
    )

    fun calculate(
        size: UditchSize,
        lengthM: Double,
        upstreamElevM: Double,
        downstreamElevM: Double
    ): DrainageResult {
        val units = if (lengthM > 0) ceil(lengthM / 1.2).toInt() else 0
        val trenchWidth = size.outerWidthM + 0.60 // ruang kerja 30 cm kiri + 30 cm kanan
        val sandSolid = trenchWidth * lengthM * 0.10 // tebal padat mutlak 10 cm
        val sandLoose = trenchWidth * lengthM * 0.125 // gembur 12-13 cm
        val diff = upstreamElevM - downstreamElevM
        val slopePct = if (lengthM > 0) (diff / lengthM) * 100.0 else 0.0
        val maxErrMm = if (lengthM > 0) 8.0 * sqrt(lengthM / 1000.0) else 0.0

        val banners = mutableListOf<ValidationBanner>()
        when {
            slopePct <= 0.0 -> banners += ValidationBanner(
                ValidationLevel.FAIL,
                "BAHAYA BACKWATER (Slope <= 0%)",
                "Elevasi hilir lebih tinggi atau sama dengan hulu! RKS melarang keras deviasi positif yang menghambat aliran gravitasi."
            )
            slopePct < 0.5 -> banners += ValidationBanner(
                ValidationLevel.WARNING,
                "Slope < 0,5% (Rawan Sedimentasi)",
                "RKS DOC-04 Psl 2.1-2.2 menetapkan kemiringan invert level minimal 0,5% - 1,0% konstan ke hilir."
            )
            slopePct <= 1.0 -> banners += ValidationBanner(
                ValidationLevel.PASS,
                "Slope Invert Ideal (${slopePct.fmt(2)}%)",
                "Memenuhi syarat hidrolis RKS 0,5% - 1,0%. Pasang U-Ditch mutlak dari HILIR ke HULU."
            )
            else -> banners += ValidationBanner(
                ValidationLevel.WARNING,
                "Slope > 1,0% (${slopePct.fmt(2)}%)",
                "Pastikan kecepatan aliran & transisi elevasi di bak kontrol sesuai gambar DED untuk mencegah turbulensi."
            )
        }
        banners += ValidationBanner(
            ValidationLevel.PASS,
            "Hold Point Mutu & Backfill U-Ditch",
            "Batas kesalahan leveling optis E <= +-${maxErrMm.fmt(2)} mm (kalibrasi alat <=6 bln). Mortar sambungan 1:2 curing >=3 hari sebelum backfill simetris kanan-kiri (lapis <=15 cm). Uji alir umur 7 hari.",
            rfiRef = "RFI-022_DRN"
        )

        return DrainageResult(
            unitsCount = units,
            trenchWidthM = trenchWidth,
            sandBeddingSolidM3 = sandSolid,
            sandBeddingLooseM3 = sandLoose,
            slopePercent = slopePct,
            elevationDiffM = diff,
            maxOpticalErrorMm = maxErrMm,
            banners = banners
        )
    }
}
