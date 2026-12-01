@file:OptIn(ExperimentalLayoutApi::class)

package com.wizlabs.billbox.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wizlabs.billbox.R
import com.wizlabs.billbox.model.Category
import com.wizlabs.billbox.model.DetailGroup
import com.wizlabs.billbox.model.DetailKey
import com.wizlabs.billbox.model.ItemDetails
import com.wizlabs.billbox.model.Metal
import com.wizlabs.billbox.model.PartType
import com.wizlabs.billbox.model.TyrePosition
import com.wizlabs.billbox.ui.components.SmallChip
import com.wizlabs.billbox.ui.theme.Wiz

@Composable
fun partLabel(p: PartType) = stringResource(when (p) { PartType.TYRE -> R.string.part_tyre; PartType.BATTERY -> R.string.part_battery; PartType.SERVICE -> R.string.part_service; PartType.OTHER -> R.string.part_other })

@Composable
fun positionLabel(p: TyrePosition) = stringResource(
    when (p) {
        TyrePosition.FRONT_LEFT -> R.string.pos_front_left; TyrePosition.FRONT_RIGHT -> R.string.pos_front_right
        TyrePosition.REAR_LEFT -> R.string.pos_rear_left; TyrePosition.REAR_RIGHT -> R.string.pos_rear_right
        TyrePosition.SPARE -> R.string.pos_spare; TyrePosition.ALL_FOUR -> R.string.pos_all_four
    },
)

@Composable
fun metalLabel(m: Metal) = stringResource(
    when (m) { Metal.GOLD -> R.string.metal_gold; Metal.SILVER -> R.string.metal_silver; Metal.PLATINUM -> R.string.metal_platinum; Metal.DIAMOND -> R.string.metal_diamond; Metal.OTHER -> R.string.metal_other },
)

@Composable
fun detailLabel(k: DetailKey) = stringResource(
    when (k) {
        DetailKey.VEHICLE_NO -> R.string.d_vehicle_no; DetailKey.PART_TYPE -> R.string.d_part_type; DetailKey.TYRE_POSITION -> R.string.d_tyre_position
        DetailKey.BRAND -> R.string.d_brand; DetailKey.SIZE -> R.string.d_size; DetailKey.ODOMETER -> R.string.d_odometer; DetailKey.FITTED_ON -> R.string.d_fitted_on
        DetailKey.MODEL -> R.string.d_model; DetailKey.SERIAL -> R.string.d_serial; DetailKey.ITEM -> R.string.d_item; DetailKey.METAL -> R.string.d_metal
        DetailKey.PURITY -> R.string.d_purity; DetailKey.WEIGHT_G -> R.string.d_weight; DetailKey.HUID -> R.string.d_huid
    },
)

/** The value of one detail as shown to people: chips and numbers get their display form, unknown text is shown as is. */
@Composable
fun detailValue(k: DetailKey, raw: String): String = when (k) {
    DetailKey.PART_TYPE -> PartType.entries.firstOrNull { it.name == raw }?.let { partLabel(it) } ?: raw
    DetailKey.TYRE_POSITION -> TyrePosition.entries.firstOrNull { it.name == raw }?.let { positionLabel(it) } ?: raw
    DetailKey.METAL -> Metal.entries.firstOrNull { it.name == raw }?.let { metalLabel(it) } ?: raw
    DetailKey.ODOMETER -> raw.toLongOrNull()?.let { ItemDetails.groupKm(it) + " km" } ?: raw
    DetailKey.WEIGHT_G -> raw.toDoubleOrNull()?.let { ItemDetails.weightText(it) + " g" } ?: raw
    DetailKey.FITTED_ON -> runCatching { com.wizlabs.billbox.data.Fmt.date(java.time.LocalDate.parse(raw)) }.getOrDefault(raw)
    else -> raw
}

/** Whether the detail values in [d] pass their checks for [category]. */
fun detailsValid(category: Category?, d: Map<String, String>): Boolean = when (ItemDetails.groupOf(category)) {
    DetailGroup.DEVICE -> ItemDetails.imeiValid(d[DetailKey.SERIAL.key].orEmpty())
    DetailGroup.JEWELLERY -> ItemDetails.huidValid(d[DetailKey.HUID.key].orEmpty()) && ItemDetails.weightValid(d[DetailKey.WEIGHT_G.key].orEmpty())
    else -> true
}

/**
 * The fields of the "Item details" section for [category]. [d] holds the current values by [DetailKey.key];
 * [set] stores one (an empty string removes it). Everything is optional.
 */
@Composable
fun ItemDetailsFields(
    category: Category?, d: Map<String, String>, set: (DetailKey, String) -> Unit, showErrors: Boolean,
    fittedText: String, onPickFitted: () -> Unit,
) {
    val g = ItemDetails.groupOf(category)
    fun v(k: DetailKey) = d[k.key].orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (g) {
            DetailGroup.VEHICLE -> {
                Field(v(DetailKey.VEHICLE_NO), { set(DetailKey.VEHICLE_NO, it.uppercase().take(16)) }, detailLabel(DetailKey.VEHICLE_NO), cap = KeyboardCapitalization.Characters, mono = true)
                Text(detailLabel(DetailKey.PART_TYPE), style = MaterialTheme.typography.labelLarge, color = Wiz.c.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PartType.entries.forEach { p -> SmallChip(partLabel(p), v(DetailKey.PART_TYPE) == p.name, { set(DetailKey.PART_TYPE, if (v(DetailKey.PART_TYPE) == p.name) "" else p.name) }) }
                }
                if (v(DetailKey.PART_TYPE) == PartType.TYRE.name) {
                    Text(detailLabel(DetailKey.TYRE_POSITION), style = MaterialTheme.typography.labelLarge, color = Wiz.c.muted)
                    TyreDiagram(TyrePosition.entries.firstOrNull { it.name == v(DetailKey.TYRE_POSITION) })
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TyrePosition.entries.forEach { p -> SmallChip(positionLabel(p), v(DetailKey.TYRE_POSITION) == p.name, { set(DetailKey.TYRE_POSITION, if (v(DetailKey.TYRE_POSITION) == p.name) "" else p.name) }) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(v(DetailKey.BRAND), { set(DetailKey.BRAND, it.take(40)) }, detailLabel(DetailKey.BRAND), Modifier.weight(1f), cap = KeyboardCapitalization.Words)
                    Field(v(DetailKey.SIZE), { set(DetailKey.SIZE, it.take(30)) }, detailLabel(DetailKey.SIZE), Modifier.weight(1f), mono = true, cap = KeyboardCapitalization.Characters)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(
                        v(DetailKey.ODOMETER).toLongOrNull()?.let { ItemDetails.groupKm(it) } ?: v(DetailKey.ODOMETER),
                        { set(DetailKey.ODOMETER, ItemDetails.parseOdometer(it)?.toString().orEmpty()) }, detailLabel(DetailKey.ODOMETER), Modifier.weight(1f),
                        keyboard = KeyboardType.Number, mono = true,
                    )
                    Box(Modifier.weight(1f)) { DateBox(detailLabel(DetailKey.FITTED_ON), fittedText, onPickFitted) }
                }
            }
            DetailGroup.DEVICE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(v(DetailKey.BRAND), { set(DetailKey.BRAND, it.take(40)) }, detailLabel(DetailKey.BRAND), Modifier.weight(1f), cap = KeyboardCapitalization.Words)
                    Field(v(DetailKey.MODEL), { set(DetailKey.MODEL, it.take(40)) }, detailLabel(DetailKey.MODEL), Modifier.weight(1f), cap = KeyboardCapitalization.Words)
                }
                val bad = !ItemDetails.imeiValid(v(DetailKey.SERIAL))
                Field(
                    v(DetailKey.SERIAL), { set(DetailKey.SERIAL, it.filter { ch -> ch.isLetterOrDigit() || ch in "-/ " }.take(32).uppercase()) }, detailLabel(DetailKey.SERIAL),
                    error = bad && (showErrors || v(DetailKey.SERIAL).length > 15), errorText = stringResource(R.string.err_imei), mono = true, cap = KeyboardCapitalization.Characters,
                    keyboard = KeyboardType.Text,
                )
            }
            DetailGroup.JEWELLERY -> {
                Field(v(DetailKey.ITEM), { set(DetailKey.ITEM, it.take(60)) }, detailLabel(DetailKey.ITEM), cap = KeyboardCapitalization.Sentences)
                Text(detailLabel(DetailKey.METAL), style = MaterialTheme.typography.labelLarge, color = Wiz.c.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Metal.entries.forEach { m -> SmallChip(metalLabel(m), v(DetailKey.METAL) == m.name, { set(DetailKey.METAL, if (v(DetailKey.METAL) == m.name) "" else m.name) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(v(DetailKey.PURITY), { set(DetailKey.PURITY, it.uppercase().take(10)) }, detailLabel(DetailKey.PURITY), Modifier.weight(1f), mono = true, cap = KeyboardCapitalization.Characters)
                    val wBad = !ItemDetails.weightValid(v(DetailKey.WEIGHT_G))
                    Field(
                        v(DetailKey.WEIGHT_G), { set(DetailKey.WEIGHT_G, it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(10)) }, detailLabel(DetailKey.WEIGHT_G), Modifier.weight(1f),
                        error = wBad, errorText = stringResource(R.string.err_weight), keyboard = KeyboardType.Decimal, mono = true,
                    )
                }
                val h = v(DetailKey.HUID)
                Field(
                    h, { set(DetailKey.HUID, ItemDetails.cleanHuid(it)) }, detailLabel(DetailKey.HUID),
                    error = !ItemDetails.huidValid(h) && (showErrors || h.length > 6), errorText = stringResource(R.string.err_huid), mono = true, cap = KeyboardCapitalization.Characters,
                    support = if (h.isNotEmpty() && h.length < 6) "${h.length}/6" else null,
                )
            }
            DetailGroup.NONE -> Unit
        }
    }
}

/**
 * A small car seen from above with the four wheels; the chosen wheel (or wheels) is filled emerald.
 * Drawn once into cached paths; no animation. Decorative: the chips below carry the same information as text.
 */
@Composable
fun TyreDiagram(selected: TyrePosition?, modifier: Modifier = Modifier) {
    val c = Wiz.c
    val label = selected?.let { positionLabel(it) } ?: ""
    val body = remember {
        Path().apply {
            addRoundRect(RoundRect(Rect(30f, 10f, 70f, 90f), CornerRadius(14f)))
        }
    }
    val glass = remember { Path().apply { addRoundRect(RoundRect(Rect(36f, 28f, 64f, 40f), CornerRadius(5f))); addRoundRect(RoundRect(Rect(36f, 62f, 64f, 72f), CornerRadius(5f))) } }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Canvas(Modifier.size(width = 112.dp, height = 120.dp).semantics { contentDescription = "" }) {
            val s = size.width / 100f
            fun wheel(x: Float, y: Float, on: Boolean) {
                val r = RoundRect(Rect(x * s, y * s, (x + 12f) * s, (y + 22f) * s), CornerRadius(4f * s))
                val p = Path().apply { addRoundRect(r) }
                drawPath(p, if (on) c.accent else c.surface2)
                drawPath(p, if (on) c.accentInk else c.line, style = Stroke(1.2f * s))
            }
            val all = selected == TyrePosition.ALL_FOUR
            wheel(16f, 16f, all || selected == TyrePosition.FRONT_LEFT); wheel(72f, 16f, all || selected == TyrePosition.FRONT_RIGHT)
            wheel(16f, 62f, all || selected == TyrePosition.REAR_LEFT); wheel(72f, 62f, all || selected == TyrePosition.REAR_RIGHT)
            scale(s, s, pivot = Offset.Zero) {
                drawPath(body, c.surface); drawPath(body, c.line, style = Stroke(1.4f))
                drawPath(glass, c.surface2)
            }
            if (selected == TyrePosition.SPARE) drawCircle(c.accent, 7f * s, Offset(50f * s, 82f * s))
        }
    }
}
