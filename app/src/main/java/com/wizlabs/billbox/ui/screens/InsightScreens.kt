@file:OptIn(ExperimentalMaterial3Api::class)

package com.wizlabs.billbox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wizlabs.billbox.AppViewModel
import com.wizlabs.billbox.R
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.engine.Action
import com.wizlabs.billbox.engine.Bucket
import com.wizlabs.billbox.engine.Expression
import com.wizlabs.billbox.engine.ExpiringList
import com.wizlabs.billbox.engine.Mood
import com.wizlabs.billbox.engine.MonthStat
import com.wizlabs.billbox.engine.MonthlySummary
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.ui.Icons
import com.wizlabs.billbox.ui.anim.WizBackHandler
import com.wizlabs.billbox.ui.anim.enterUp
import com.wizlabs.billbox.ui.components.CategoryTile
import com.wizlabs.billbox.ui.components.EmptyState
import com.wizlabs.billbox.ui.components.Overline
import com.wizlabs.billbox.ui.components.WizCard
import com.wizlabs.billbox.ui.components.label
import com.wizlabs.billbox.ui.theme.Numeric
import com.wizlabs.billbox.ui.theme.Wiz
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun YearMonth.title(): String = format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

/** The "This month" card on the list: total spent, number of bills, top category. Tap opens the month picker. */
@Composable
fun ThisMonthCard(bills: List<Bill>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Wiz.c
    val stat = remember(bills) { MonthlySummary.thisMonth(bills) }
    val feel = com.wizlabs.billbox.ui.motion.rememberWizFeel()
    WizCard(modifier, onClick = { feel.tick(); onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Overline(stringResource(R.string.this_month))
                Spacer(Modifier.height(2.dp))
                if (stat.count == 0) {
                    Text(stringResource(R.string.month_none), style = MaterialTheme.typography.bodyMedium, color = c.muted)
                } else {
                    Text(if (stat.total > 0) Fmt.amount(stat.total) else "—", style = MaterialTheme.typography.titleLarge.merge(Numeric), color = c.text)
                    Text(
                        pluralStringResource(R.plurals.month_bills, stat.count, stat.count) +
                            (stat.top?.let { " · " + stringResource(R.string.month_top, it.category.label()) } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(Icons.Rounded.ChevronRight, stringResource(R.string.month_open), tint = c.muted)
        }
    }
}

@Composable
internal fun InsightScaffold(title: String, route: String, onBack: () -> Unit, floating: @Composable () -> Unit = {}, content: @Composable (PaddingValues) -> Unit) {
    val c = Wiz.c
    WizBackHandler(route, onBack = onBack)
    Scaffold(
        containerColor = c.bg,
        floatingActionButton = floating,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.bg, titleContentColor = c.text, navigationIconContentColor = c.text),
            )
        },
    ) { pad -> Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) { content(pad) } }
}

/** Month picker: the last 12 months as bars; the chosen month shows its total per category. */
@Composable
fun MonthlyScreen(data: AppData, onBack: () -> Unit) {
    val c = Wiz.c
    val months = remember(data.bills) { MonthlySummary.last(data.bills, 12) }
    var picked by rememberSaveable { mutableStateOf(0) }
    val sel = months[picked.coerceIn(0, months.lastIndex)]
    InsightScaffold(stringResource(R.string.summary_title), "summary", onBack) {
        LazyColumn(
            Modifier.widthIn(max = 640.dp).fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "sel") {
                WizCard(Modifier.enterUp(0)) {
                    Overline(sel.month.title())
                    Spacer(Modifier.height(2.dp))
                    Text(if (sel.total > 0) Fmt.amount(sel.total) else "—", style = MaterialTheme.typography.headlineSmall.merge(Numeric), color = c.text)
                    Text(pluralStringResource(R.plurals.month_bills, sel.count, sel.count), style = MaterialTheme.typography.bodyMedium, color = c.muted)
                }
            }
            if (sel.byCategory.isNotEmpty()) {
                item(key = "catsH") { Overline(stringResource(R.string.summary_by_category), Modifier.padding(top = 6.dp)) }
                items(sel.byCategory, key = { "cat-${it.category?.name}" }, contentType = { "cat" }) { cs ->
                    WizCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CategoryTile(cs.category, 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (cs.category == null) stringResource(R.string.summary_uncat) else cs.category.label(), style = MaterialTheme.typography.titleSmall, color = c.text)
                                Text(pluralStringResource(R.plurals.month_bills, cs.count, cs.count), style = MaterialTheme.typography.labelMedium, color = c.muted)
                            }
                            Text(if (cs.total > 0) Fmt.amount(cs.total) else "—", style = MaterialTheme.typography.titleSmall.merge(Numeric), color = c.text)
                        }
                    }
                }
            }
            item(key = "monthsH") { Overline(stringResource(R.string.summary_last12), Modifier.padding(top = 6.dp)) }
            items(months.size, key = { "m-${months[it].month}" }, contentType = { "month" }) { i ->
                val m = months[i]
                MonthRow(m, MonthlySummary.fraction(m, months), selected = i == picked, onClick = { picked = i })
            }
        }
    }
}

@Composable
private fun MonthRow(m: MonthStat, fraction: Float, selected: Boolean, onClick: () -> Unit) {
    val c = Wiz.c
    WizCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.month.title(), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = if (selected) c.accentInk else c.text, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
            Text(if (m.total > 0) Fmt.amount(m.total) else "—", style = MaterialTheme.typography.labelLarge.merge(Numeric), color = c.text)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.surface2)) {
            if (fraction > 0f) Box(Modifier.fillMaxWidth(fraction).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (selected) c.accent else c.accent.copy(alpha = 0.45f)))
        }
        Spacer(Modifier.height(4.dp))
        Text(pluralStringResource(R.plurals.month_bills, m.count, m.count), style = MaterialTheme.typography.labelSmall, color = c.muted)
    }
}

/** "Warranties ending soon": within 30 days, 31 to 90 days, recently ended; each sorted by end date. */
@Composable
fun ExpiringScreen(vm: AppViewModel, data: AppData, onOpen: (Bill) -> Unit, onBack: () -> Unit) {
    val c = Wiz.c
    val groups = remember(data.bills) { ExpiringList.group(data.bills) }
    val any = groups.values.any { it.isNotEmpty() }
    InsightScaffold(stringResource(R.string.warr_title), "warranties", onBack) {
        if (!any) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(Mood(Expression.HAPPY, Action.STILL, null), stringResource(R.string.warr_empty_title), stringResource(R.string.warr_empty_body))
            }
        } else LazyColumn(
            Modifier.widthIn(max = 640.dp).fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            var idx = 0
            groups.forEach { (bucket, list) ->
                if (list.isEmpty()) return@forEach
                item(key = "h-$bucket", contentType = "head") {
                    Overline(stringResource(when (bucket) { Bucket.WITHIN_30 -> R.string.warr_b30; Bucket.WITHIN_90 -> R.string.warr_b90; Bucket.EXPIRED -> R.string.warr_expired }), Modifier.padding(top = 6.dp))
                }
                items(list, key = { it.id }, contentType = { "bill" }) { b ->
                    BillCard(vm, b, signedIn = data.account != null, selected = false, window = data.warrantyReminderDays, modifier = Modifier.enterUp((idx++).coerceAtMost(6))) { onOpen(b) }
                }
            }
        }
    }
}
