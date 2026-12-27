package com.syd.qcpocket.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RksMasterDatabase(
    val metadata: Metadata = Metadata(),
    @SerialName("document_hierarchy") val documentHierarchy: DocumentHierarchy = DocumentHierarchy(),
    val divisions: List<DivisionInfo> = emptyList(),
    @SerialName("qc_parameters") val qcParameters: List<QcParameter> = emptyList(),
    @SerialName("tables_reference") val tablesReference: TablesReference = TablesReference(),
    @SerialName("outline_specifications") val outlineSpecifications: OutlineSpecifications = OutlineSpecifications(),
    @SerialName("sni_calculators_constants") val calculatorConstants: CalculatorConstants = CalculatorConstants(),
    @SerialName("rfi_conflicts") val rfiConflicts: List<RfiConflict> = emptyList(),
    val glossary: List<GlossaryItem> = emptyList()
)

@Serializable
data class Metadata(
    @SerialName("schema_version") val schemaVersion: String = "",
    @SerialName("project_name") val projectName: String = "",
    val locations: List<String> = emptyList(),
    @SerialName("total_source_pages") val totalSourcePages: Int = 518,
    @SerialName("source_documents") val sourceDocuments: List<SourceDocument> = emptyList(),
    @SerialName("target_app") val targetApp: String = "",
    val language: String = "id-ID",
    val notes: String = ""
)

@Serializable
data class SourceDocument(
    val code: String = "",
    val filename: String = "",
    val pages: Int = 0
)

@Serializable
data class DocumentHierarchy(
    @SerialName("rfi_warning") val rfiWarning: Boolean = false,
    @SerialName("rfi_id") val rfiId: String = "",
    @SerialName("versions_in_rks") val versionsInRks: List<HierarchyVersion> = emptyList(),
    @SerialName("mandatory_governance") val mandatoryGovernance: List<String> = emptyList()
)

@Serializable
data class HierarchyVersion(
    val sumber: String = "",
    val urutan: List<String> = emptyList(),
    val aturan: String = ""
)

@Serializable
data class DivisionInfo(
    val code: String = "",
    val name: String = "",
    val source: String = ""
)

@Serializable
data class QcParameter(
    val id: String = "",
    val divisi: String = "",
    @SerialName("sub_divisi") val subDivisi: String = "",
    val pekerjaan: String = "",
    val parameter: String = "",
    @SerialName("standar_sni") val standarSni: String = "",
    @SerialName("syarat_rks") val syaratRks: String = "",
    @SerialName("acuan_utama") val acuanUtama: String = "RKS",
    @SerialName("referensi_rks") val referensiRks: String = "",
    @SerialName("catatan_qc") val catatanQc: String = "",
    @SerialName("has_rfi_conflict") val hasRfiConflict: Boolean = false,
    @SerialName("rfi_ids") val rfiIds: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

@Serializable
data class TablesReference(
    @SerialName("concrete_exposure_classes") val concreteExposureClasses: List<ExposureClassRow> = emptyList(),
    @SerialName("aggregate_gradation") val aggregateGradation: AggregateGradation = AggregateGradation(),
    @SerialName("formwork_stripping_times") val formworkStrippingTimes: List<FormworkStrippingRow> = emptyList(),
    @SerialName("bolt_hsfg_specs") val boltHsfgSpecs: List<BoltHsfgRow> = emptyList(),
    @SerialName("paving_pavement_structures") val pavingPavementStructures: List<PavingStructureRow> = emptyList(),
    @SerialName("painting_systems") val paintingSystems: List<PaintingSystemRow> = emptyList(),
    @SerialName("sanitary_water_efficiency") val sanitaryWaterEfficiency: List<SanitaryEfficiencyRow> = emptyList(),
    @SerialName("plumbing_pipe_supports") val plumbingPipeSupports: List<PipeSupportRow> = emptyList(),
    @SerialName("fire_pipe_supports") val firePipeSupports: List<PipeSupportRow> = emptyList(),
    @SerialName("water_quality_permenkes_2_2023") val waterQualityPermenkes: List<WaterQualityRow> = emptyList(),
    @SerialName("hvac_bjls_ducting") val hvacBjlsDucting: List<BjlsDuctingRow> = emptyList(),
    @SerialName("hrswc_temperature_rolling_stages") val hrswcStages: List<HrswcStageRow> = emptyList(),
    @SerialName("mandatory_equipment_specs") val mandatoryEquipment: List<MandatoryEquipmentRow> = emptyList()
)

@Serializable
data class ExposureClassRow(
    val kelas: String = "",
    val kategori: String = "",
    val kondisi: String = "",
    @SerialName("wcm_max") val wcmMax: Double? = null,
    @SerialName("fc_min_mpa") val fcMinMpa: Int = 0,
    @SerialName("syarat_khusus") val syaratKhusus: String = ""
)

@Serializable
data class AggregateGradation(
    @SerialName("coarse_percent_passing_p10") val coarsePassing: List<SieveMmRow> = emptyList(),
    @SerialName("fine_percent_passing_p10") val finePassing: List<SieveMmRow> = emptyList(),
    @SerialName("fine_percent_retained_p36") val fineRetained: List<SieveNoRow> = emptyList()
)

@Serializable
data class SieveMmRow(
    @SerialName("sieve_mm") val sieveMm: Double = 0.0,
    @SerialName("min_pct") val minPct: Int = 0,
    @SerialName("max_pct") val maxPct: Int = 0
)

@Serializable
data class SieveNoRow(
    @SerialName("sieve_no") val sieveNo: String = "",
    @SerialName("min_pct") val minPct: Int = 0,
    @SerialName("max_pct") val maxPct: Int = 0
)

@Serializable
data class FormworkStrippingRow(
    val elemen: String = "",
    val bentang: String = "",
    @SerialName("umur_minimum") val umurMinimum: String = ""
)

@Serializable
data class BoltHsfgRow(
    val diameter: String = "",
    @SerialName("tambahan_panjang_mm") val tambahanPanjangMm: Int = 0,
    @SerialName("gaya_tarik_f10t_ton") val gayaTarikF10tTon: Double = 0.0,
    @SerialName("tambahan_lubang_mm") val tambahanLubangMm: Double = 0.0,
    val catatan: String? = null
)

@Serializable
data class PavingStructureRow(
    val kelas: String = "",
    @SerialName("paving_cm") val pavingCm: String = "",
    @SerialName("abu_batu_cm") val abuBatuCm: Int = 0,
    @SerialName("split_sirtu_cm") val splitSirtuCm: Int = 0,
    @SerialName("macadam_cm") val macadamCm: Int = 0
)

@Serializable
data class PaintingSystemRow(
    val bidang: String = "",
    val lapisan: String = ""
)

@Serializable
data class SanitaryEfficiencyRow(
    val fixture: String = "",
    @SerialName("bab_a_bgh") val babABgh: String = "",
    @SerialName("bab_d_arsitektur") val babDArsitektur: String = "",
    @SerialName("os_arsitektur") val osArsitektur: String = ""
)

@Serializable
data class PipeSupportRow(
    @SerialName("diameter_mm") val diameterMm: String = "",
    @SerialName("interval_mendatar_m") val intervalMendatarM: Double = 0.0,
    @SerialName("interval_tegak_m") val intervalTegakM: Double = 0.0
)

@Serializable
data class WaterQualityRow(
    val parameter: String = "",
    val batas: String = "",
    val satuan: String = ""
)

@Serializable
data class BjlsDuctingRow(
    @SerialName("sisi_terpanjang_inch") val sisiTerpanjangInch: String = "",
    @SerialName("tebal_mm") val tebalMm: Double = 0.0,
    @SerialName("kelas_bjls") val kelasBjls: String = "",
    @SerialName("lapisan_seng_g_m2") val lapisanSengGm2: Int = 0
)

@Serializable
data class HrswcStageRow(
    val tahap: String = "",
    @SerialName("suhu_c") val suhuC: String = "",
    val alat: String = "",
    val passes: String = ""
)

@Serializable
data class MandatoryEquipmentRow(
    val pekerjaan: String = "",
    val peralatan: String = ""
)

@Serializable
data class OutlineSpecifications(
    val struktur: List<OutlineSpecItem> = emptyList(),
    val arsitektur: List<OutlineSpecItem> = emptyList(),
    val mep: List<OutlineSpecItem> = emptyList()
)

@Serializable
data class OutlineSpecItem(
    val item: String = "",
    val spec: String = "",
    val merek: List<String> = emptyList()
)

@Serializable
data class CalculatorConstants(
    @SerialName("concrete_k_to_fc_conversion") val concreteConversion: ConcreteConversionConfig = ConcreteConversionConfig(),
    @SerialName("rebar_unit_weights_sni_2052") val rebarUnitWeights: RebarWeightsConfig = RebarWeightsConfig(),
    @SerialName("material_coverages_from_rks") val materialCoverages: List<MaterialCoverageRow> = emptyList()
)

@Serializable
data class ConcreteConversionConfig(
    @SerialName("formula_note") val formulaNote: String = "",
    val table: List<ConcreteGradeRow> = emptyList()
)

@Serializable
data class ConcreteGradeRow(
    @SerialName("mutu_k") val mutuK: String = "",
    @SerialName("fc_mpa") val fcMpa: Double = 0.0,
    @SerialName("penggunaan_sr_ntt") val penggunaanSrNtt: String = ""
)

@Serializable
data class RebarWeightsConfig(
    @SerialName("formula_kg_per_m") val formulaKgPerM: String = "",
    @SerialName("standard_bar_length_m") val standardBarLengthM: Double = 12.0,
    val diameters: List<RebarDiameterRow> = emptyList()
)

@Serializable
data class RebarDiameterRow(
    val kode: String = "",
    @SerialName("d_mm") val dMm: Int = 0,
    @SerialName("kg_per_m") val kgPerM: Double = 0.0,
    @SerialName("kg_per_12m") val kgPer12m: Double = 0.0,
    @SerialName("area_mm2") val areaMm2: Double = 0.0
)

@Serializable
data class MaterialCoverageRow(
    val item: String = "",
    @SerialName("daya_sebar") val dayaSebar: String = "",
    @SerialName("air_liter") val airLiter: String = ""
)

@Serializable
data class RfiConflict(
    val id: String = "",
    val divisi: String = "",
    val severity: String = "MEDIUM",
    val topik: String = "",
    @SerialName("konflik_a") val konflikA: String = "",
    @SerialName("konflik_b") val konflikB: String = "",
    @SerialName("rekomendasi_qc") val rekomendasiQc: String = ""
)

@Serializable
data class GlossaryItem(
    val istilah: String = "",
    val kategori: String = "",
    val arti: String = ""
)
