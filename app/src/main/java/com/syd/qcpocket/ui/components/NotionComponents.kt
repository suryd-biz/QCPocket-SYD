package com.syd.qcpocket.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syd.qcpocket.data.model.GlossaryItem
import com.syd.qcpocket.data.model.RfiConflict
import com.syd.qcpocket.domain.calculator.ValidationBanner
import com.syd.qcpocket.domain.calculator.ValidationLevel
import com.syd.qcpocket.ui.theme.Notion
import com.syd.qcpocket.ui.theme.NotionRadius

/**
 * Signature Notion Deep Navy Hero Band decorated with scattered sticky-note dots
 * and mesh wire arcs.
 */
@Composable
fun NotionHeroBand(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = Notion.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(c.brandNavy)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // Mesh wire arcs
            val wireColor = Color(0xFF283752)
            val path1 = Path().apply {
                moveTo(-w * 0.08f, h * 0.72f)
                quadraticTo(w * 0.45f, h * 0.14f, w * 1.08f, h * 0.56f)
            }
            val path2 = Path().apply {
                moveTo(w * 0.12f, -h * 0.06f)
                quadraticTo(w * 0.62f, h * 0.50f, w * 0.92f, h * 1.08f)
            }
            drawPath(path1, color = wireColor, style = Stroke(width = 2.2f))
            drawPath(path2, color = wireColor.copy(alpha = 0.7f), style = Stroke(width = 1.6f))

            // Scattered brand-colored sticky-note dots
            drawCircle(color = Color(0xFFFDE047), radius = 10f, center = Offset(w * 0.10f, h * 0.18f))
            drawCircle(color = Color(0xFFFB923C), radius = 8f, center = Offset(w * 0.89f, h * 0.22f))
            drawCircle(color = Color(0xFFEC4899), radius = 7f, center = Offset(w * 0.82f, h * 0.64f))
            drawCircle(color = Color(0xFF34D399), radius = 9f, center = Offset(w * 0.14f, h * 0.68f))
            drawCircle(color = Color(0xFF60A5FA), radius = 6f, center = Offset(w * 0.28f, h * 0.12f))
            drawCircle(color = Color(0xFFA78BFA), radius = 7f, center = Offset(w * 0.72f, h * 0.14f))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            content = content
        )
    }
}

/**
 * Signature Notion Purple rectangular CTA button (8dp rounded, NOT pill).
 */
@Composable
fun NotionPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = Notion.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = NotionRadius.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.hairline,
            disabledContentColor = c.steel
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier.height(42.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Outlined secondary button (8dp rounded). Supports on-light and on-dark variants.
 */
@Composable
fun NotionSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    val c = Notion.colors
    OutlinedButton(
        onClick = onClick,
        shape = NotionRadius.md,
        border = BorderStroke(1.dp, if (onDark) c.onDarkMuted else c.hairlineStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (onDark) c.onDark else c.ink
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier.height(42.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Flat Notion editorial card (12dp rounded, 1dp hairline border).
 */
@Composable
fun NotionCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = Notion.colors
    val bg = backgroundColor ?: c.canvas
    val brd = borderColor ?: c.hairline
    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(NotionRadius.lg)
            .then(clickableMod),
        shape = NotionRadius.lg,
        color = bg,
        border = BorderStroke(1.dp, brd),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Pastel feature card (12dp rounded, tint background, charcoal text).
 */
@Composable
fun NotionPastelCard(
    tint: Color,
    modifier: Modifier = Modifier,
    padding: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .clip(NotionRadius.lg)
            .then(clickableMod),
        shape = NotionRadius.lg,
        color = tint,
        border = BorderStroke(1.dp, Notion.colors.hairline.copy(alpha = 0.5f)),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Pill tab for top-level / category switching (rounded full ONLY for tabs & status badges).
 */
@Composable
fun NotionPillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = Notion.colors
    Surface(
        modifier = modifier
            .clip(NotionRadius.full)
            .clickable(onClick = onClick),
        shape = NotionRadius.full,
        color = if (selected) c.inkDeep else c.canvas,
        border = if (selected) null else BorderStroke(1.dp, c.hairline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) (if (c.isDark) Color(0xFF111111) else Color.White) else c.steel,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

/**
 * Soft tag chip (6dp rounded).
 */
@Composable
fun NotionTagChip(
    text: String,
    background: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(NotionRadius.sm)
            .background(background)
            .then(clickMod)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}

/**
 * Rectangular 8dp Notion search field.
 */
@Composable
fun NotionSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val c = Notion.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(NotionRadius.md)
            .background(c.surface)
            .border(1.dp, c.hairlineStrong, NotionRadius.md)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Cari",
            tint = c.steel,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.stone,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.ink),
                cursorBrush = SolidColor(c.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus",
                    tint = c.steel,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Rectangular 8dp Notion numeric input with label and suffix unit.
 */
@Composable
fun NotionNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String = "",
    modifier: Modifier = Modifier,
    isDecimal: Boolean = true
) {
    val c = Notion.colors
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = c.slate
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(NotionRadius.md)
                .background(c.canvas)
                .border(1.dp, c.hairlineStrong, NotionRadius.md)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = value,
                onValueChange = { raw ->
                    val filtered = raw.filter { ch ->
                        ch.isDigit() || (isDecimal && (ch == '.' || ch == ',' || ch == '-'))
                    }
                    onValueChange(filtered)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = c.ink,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(c.primary),
                modifier = Modifier.weight(1f)
            )
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.steel
                )
            }
        }
    }
}

@Composable
fun ValidationBannerCard(
    banner: ValidationBanner,
    onRfiClick: ((String) -> Unit)? = null
) {
    val c = Notion.colors
    val (bg, accent, icon) = when (banner.level) {
        ValidationLevel.PASS -> Triple(c.tintMint, c.success, Icons.Rounded.CheckCircle)
        ValidationLevel.WARNING -> Triple(c.tintPeach, c.warning, Icons.Rounded.Warning)
        ValidationLevel.FAIL -> Triple(c.tintRose, c.error, Icons.Rounded.Error)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotionRadius.lg,
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = banner.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.charcoal
                )
                if (banner.rfiRef != null && onRfiClick != null) {
                    Spacer(Modifier.height(6.dp))
                    NotionTagChip(
                        text = "Lihat Konflik ${banner.rfiRef}",
                        background = accent.copy(alpha = 0.16f),
                        textColor = accent,
                        onClick = { onRfiClick(banner.rfiRef) }
                    )
                }
            }
        }
    }
}

@Composable
fun CopySummaryButton(
    summaryText: String,
    label: String = "Salin Hasil ke Clipboard",
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val c = Notion.colors

    OutlinedButton(
        onClick = {
            clipboard.setText(AnnotatedString(summaryText))
            Toast.makeText(context, "Hasil disalin ke clipboard", Toast.LENGTH_SHORT).show()
        },
        shape = NotionRadius.md,
        border = BorderStroke(1.dp, c.hairlineStrong),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ResultMetricRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    val c = Notion.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = c.slate,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (highlight) 16.sp else 14.5.sp
            ),
            color = if (highlight) c.primary else c.ink
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RfiDetailBottomSheet(
    rfi: RfiConflict,
    onDismiss: () -> Unit,
    onCopyDraft: (String) -> Unit
) {
    val c = Notion.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.canvas,
        contentColor = c.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val sevColor = when (rfi.severity) {
                    "HIGH" -> c.error
                    "MEDIUM" -> c.warning
                    else -> c.linkBlue
                }
                NotionTagChip(
                    text = "${rfi.id} · ${rfi.severity}",
                    background = sevColor.copy(alpha = 0.14f),
                    textColor = sevColor
                )
                Spacer(Modifier.width(8.dp))
                NotionTagChip(
                    text = rfi.divisi,
                    background = c.surfaceSoft,
                    textColor = c.slate
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = rfi.topik,
                style = MaterialTheme.typography.headlineMedium,
                color = c.ink
            )
            Spacer(Modifier.height(14.dp))
            NotionCard(backgroundColor = c.tintRose.copy(alpha = 0.55f), padding = 12.dp) {
                Text("Ketentuan A", style = MaterialTheme.typography.labelMedium, color = c.error)
                Spacer(Modifier.height(2.dp))
                Text(rfi.konflikA, style = MaterialTheme.typography.bodyMedium, color = c.ink)
            }
            Spacer(Modifier.height(8.dp))
            NotionCard(backgroundColor = c.tintSky.copy(alpha = 0.55f), padding = 12.dp) {
                Text("Ketentuan B / Pembanding", style = MaterialTheme.typography.labelMedium, color = c.linkBlue)
                Spacer(Modifier.height(2.dp))
                Text(rfi.konflikB, style = MaterialTheme.typography.bodyMedium, color = c.ink)
            }
            Spacer(Modifier.height(8.dp))
            NotionCard(backgroundColor = c.tintMint.copy(alpha = 0.65f), padding = 12.dp) {
                Text("Rekomendasi QC", style = MaterialTheme.typography.labelMedium, color = c.success)
                Spacer(Modifier.height(2.dp))
                Text(rfi.rekomendasiQc, style = MaterialTheme.typography.bodyMedium, color = c.ink)
            }
            Spacer(Modifier.height(16.dp))
            NotionPrimaryButton(
                text = "Salin Draf RFI Ini",
                onClick = {
                    val draft = buildString {
                        appendLine("[${rfi.id} - ${rfi.severity}] ${rfi.topik} (${rfi.divisi})")
                        appendLine("• Versi A: ${rfi.konflikA}")
                        appendLine("• Versi B: ${rfi.konflikB}")
                        appendLine("• Usulan/Rekomendasi QC: ${rfi.rekomendasiQc}")
                    }
                    onCopyDraft(draft)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryBottomSheet(
    item: GlossaryItem,
    onDismiss: () -> Unit
) {
    val c = Notion.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.canvas,
        contentColor = c.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            NotionTagChip(
                text = item.kategori,
                background = c.tintLavender,
                textColor = c.brandPurple800
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.istilah,
                style = MaterialTheme.typography.headlineMedium,
                color = c.ink
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = c.hairline)
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.arti,
                style = MaterialTheme.typography.bodyLarge,
                color = c.charcoal
            )
        }
    }
}


/**
 * Memecah teks spesifikasi RKS/SNI/RFI yang padat menjadi daftar poin yang mudah dipindai cepat di lapangan.
 * Otomatis menebalkan label sebelum tanda titik dua (:) jika ada.
 */
fun splitIntoQcBullets(raw: String): List<String> {
    val normalized = raw.trim()
    if (normalized.isEmpty()) return emptyList()

    // Lindungi singkatan umum agar tidak terpotong di tengah kalimat
    val protected = normalized
        .replace("Psl. ", "Psl__DOT__ ")
        .replace("Hal. ", "Hal__DOT__ ")
        .replace("No. ", "No__DOT__ ")
        .replace("min. ", "min__DOT__ ")
        .replace("Min. ", "Min__DOT__ ")
        .replace("maks. ", "maks__DOT__ ")
        .replace("Maks. ", "Maks__DOT__ ")
        .replace("hr. ", "hr__DOT__ ")
        .replace("mnt. ", "mnt__DOT__ ")
        .replace("th. ", "th__DOT__ ")
        .replace("bln. ", "bln__DOT__ ")
        .replace("dtk. ", "dtk__DOT__ ")
        .replace("dia. ", "dia__DOT__ ")
        .replace("dll. ", "dll__DOT__ ")
        .replace("dsb. ", "dsb__DOT__ ")
        .replace("vs. ", "vs__DOT__ ")

    // Pisah berdasarkan "; " atau ". " yang diikuti huruf kapital / angka / tanda kurung
    val rawParts = protected
        .split(Regex(""";\s+|\.\s+(?=[A-Z0-9(≥≤<>=+-])"""))
        .map { part ->
            part.replace("__DOT__", ".")
                .trim()
                .removeSuffix(".")
                .trim()
        }
        .filter { it.isNotBlank() }

    return if (rawParts.isEmpty()) listOf(normalized) else rawParts
}

@Composable
fun SmartBulletList(
    rawText: String,
    textColor: Color = Notion.colors.ink,
    bulletColor: Color = Notion.colors.primary,
    modifier: Modifier = Modifier
) {
    val points = splitIntoQcBullets(rawText)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        points.forEach { point ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = bulletColor,
                    modifier = Modifier.padding(end = 7.dp)
                )
                val colonIdx = point.indexOf(':')
                val annotated = if (colonIdx in 2..46 && !point.substring(0, colonIdx).contains("http")) {
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = textColor)) {
                            append(point.substring(0, colonIdx + 1))
                        }
                        append(point.substring(colonIdx + 1))
                    }
                } else {
                    AnnotatedString(point)
                }
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
