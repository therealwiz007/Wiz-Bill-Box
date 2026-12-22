@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.wizlabs.billbox.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.wizlabs.billbox.AppViewModel
import com.wizlabs.billbox.R
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.engine.Action
import com.wizlabs.billbox.engine.DueEngine
import com.wizlabs.billbox.engine.DueKind
import com.wizlabs.billbox.engine.Expression
import com.wizlabs.billbox.engine.Mood
import com.wizlabs.billbox.engine.Slot
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.DueBill
import com.wizlabs.billbox.model.Repeat
import com.wizlabs.billbox.ui.Icons
import com.wizlabs.billbox.ui.anim.WizBackHandler
import com.wizlabs.billbox.ui.anim.enterUp
import com.wizlabs.billbox.ui.components.EmptyState
import com.wizlabs.billbox.ui.components.IconBadge
import com.wizlabs.billbox.ui.components.InfoRow
import com.wizlabs.billbox.ui.components.Overline
import com.wizlabs.billbox.ui.components.Pill
import com.wizlabs.billbox.ui.components.PrimaryButton
import com.wizlabs.billbox.ui.components.SmallChip
import com.wizlabs.billbox.ui.components.WizCard
import com.wizlabs.billbox.ui.motion.rememberWizFeel
import com.wizlabs.billbox.ui.theme.Numeric
import com.wizlabs.billbox.ui.theme.Wiz
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
internal fun repeatLabel(r: Repeat): String = stringResource(
    when (r) { Repeat.NONE -> R.string.due_rep_none; Repeat.MONTHLY -> R.string.due_rep_monthly; Repeat.QUARTERLY -> R.string.due_rep_quarterly; Repeat.YEARLY -> R.string.due_rep_yearly },
)

/** "Overdue 3 days", "Due today", "Due tomorrow", "9 days": plural-free in every language (number + the shared "days" word). */
@Composable
internal fun dueWhenText(b: DueBill, today: LocalDate = LocalDate.now()): String {
    val st = DueEngine.status(b, today)
    val days = stringResource(R.string.days_short)
    return when (st.kind) {
        DueKind.PAID -> stringResource(R.string.due_sec_paid)
        DueKind.OVERDUE -> if (st.days == -1) stringResource(R.string.due_overdue_yday) else "${stringResource(R.string.due_overdue)} ${-st.days} $days"
        DueKind.TODAY -> stringResource(R.string.due_today_short)
        else -> if (st.days == 1) stringResource(R.string.due_tomorrow_short) else "${st.days} $days"
    }
}

@Composable
internal fun DueChip(b: DueBill, modifier: Modifier = Modifier) {
    val c = Wiz.c
    val st = DueEngine.status(b, LocalDate.now())
    val col = when (st.kind) { DueKind.OVERDUE -> c.bad; DueKind.TODAY, DueKind.SOON -> c.warn; DueKind.PAID -> c.muted; DueKind.LATER -> c.warrantyInk }
    Pill(dueWhenText(b), if (st.kind == DueKind.OVERDUE) Icons.Rounded.ErrorOutline else Icons.Rounded.CalendarMonth, color = col, bg = col.copy(alpha = 0.12f), modifier = modifier)
}

/** The bills-due list: overdue, coming up, paid one-offs. Each row has its own Mark paid button. */
@Composable
fun DueScreen(vm: AppViewModel, data: AppData, onOpen: (DueBill) -> Unit, onAdd: () -> Unit, onPaid: (DueBill) -> Unit, onBack: () -> Unit) {
    val today = LocalDate.now()
    val open = remember(data.dueBills) { DueEngine.open(data.dueBills) }
    val paid = remember(data.dueBills) { DueEngine.paidOneOffs(data.dueBills) }
    val overdue = open.filter { it.dueDate.isBefore(today) }
    val upcoming = open.filter { !it.dueDate.isBefore(today) }
    val haptics = rememberWizFeel()
    InsightScaffold(
        stringResource(R.string.due_title), "due", onBack,
        floating = {
            if (open.isNotEmpty() || paid.isNotEmpty()) ExtendedFloatingActionButton(
                onClick = { haptics.tap(); onAdd() }, containerColor = Wiz.c.accent, contentColor = Wiz.c.onAccent,
                icon = { Icon(Icons.Rounded.Add, null) }, text = { Text(stringResource(R.string.due_add), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            )
        },
    ) {
        if (open.isEmpty() && paid.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Mood(Expression.HAPPY, Action.STILL, null), stringResource(R.string.due_empty_title), stringResource(R.string.due_empty_body),
                    action = stringResource(R.string.due_add), onAction = onAdd,
                )
            }
        } else LazyColumn(
            Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 104.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val total = DueEngine.totalOpen(data.dueBills)
            if (total > 0) item(key = "total", contentType = "total") {
                Text(stringResource(R.string.due_to_pay, "\u2066" + Fmt.amount(total, data.currency) + "\u2069"), style = MaterialTheme.typography.titleMedium.merge(Numeric), color = Wiz.c.text) // amount isolated (LRI..PDI): keeps its order inside an RTL sentence
            }
            section(overdue, R.string.due_overdue, data, vm, onOpen, onPaid, "o")
            section(upcoming, R.string.due_sec_upcoming, data, vm, onOpen, onPaid, "u")
            section(paid, R.string.due_sec_paid, data, vm, onOpen, onPaid, "p")
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    list: List<DueBill>, title: Int, data: AppData, vm: AppViewModel, onOpen: (DueBill) -> Unit, onPaid: (DueBill) -> Unit, tag: String,
) {
    if (list.isEmpty()) return
    item(key = "h-$tag", contentType = "head") { Overline(stringResource(title), Modifier.padding(top = 6.dp)) }
    items(list, key = { "$tag-${it.id}" }, contentType = { "due" }) { b -> DueCard(b, data.currency, onOpen = { onOpen(b) }, onPaid = { onPaid(b) }) }
}

@Composable
internal fun DueCard(b: DueBill, currency: String, onOpen: () -> Unit, onPaid: (() -> Unit)?, modifier: Modifier = Modifier) {
    val c = Wiz.c
    // Large fonts: the amount drops under the name so neither the name nor the date is cut short.
    val stacked = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.4f
    WizCard(modifier, onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.CalendarMonth, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(b.name, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = if (stacked) 2 else 1, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(R.string.due_due_on, Fmt.date(b.dueDate)) + if (b.repeat != Repeat.NONE) " · " + repeatLabel(b.repeat) else "",
                    style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = if (stacked) 2 else 1, overflow = TextOverflow.Ellipsis,
                )
            }
            if (!stacked) b.amount?.let { Text(Fmt.amount(it, currency), style = MaterialTheme.typography.titleSmall.merge(Numeric), color = c.text, maxLines = 1, softWrap = false) }
        }
        if (stacked) b.amount?.let { Text(Fmt.amount(it, currency), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.titleMedium.merge(Numeric), color = c.text, maxLines = 1, softWrap = false) }
        Spacer(Modifier.height(8.dp))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            DueChip(b)
            if (onPaid != null && !b.done) {
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onPaid, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Check, null, tint = c.accentInk, modifier = Modifier.width(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.due_mark_paid), color = c.accentInk, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

/** Compact "Due soon" block for Home: up to 3 rows, "See all" opens the list. */
@Composable
fun DueStrip(soon: List<DueBill>, currency: String, onOpen: (DueBill) -> Unit, onAll: () -> Unit, modifier: Modifier = Modifier) {
    val c = Wiz.c
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.due_strip), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = c.text)
            TextButton(onClick = onAll, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.warr_see_all), color = c.accentInk) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            soon.take(3).forEach { b -> DueCard(b, currency, onOpen = { onOpen(b) }, onPaid = null) }
        }
    }
}

/** One due bill: amount, date, repeat, Mark paid, payment history, edit, delete. */
@Composable
fun DueDetail(vm: AppViewModel, bill: DueBill, data: AppData, onPaid: (DueBill) -> Unit, onEdit: () -> Unit, onBack: () -> Unit) {
    val c = Wiz.c
    var confirmDelete by remember { mutableStateOf(false) }
    val haptics = rememberWizFeel()
    InsightScaffold(bill.name, "duedetail:${bill.id}", onBack) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WizCard(Modifier.enterUp(0)) {
                bill.amount?.let { Text(Fmt.amount(it, data.currency), style = MaterialTheme.typography.displaySmall.merge(Numeric), color = c.text) }
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) { DueChip(bill) }
                Spacer(Modifier.height(8.dp))
                InfoRow(stringResource(R.string.due_f_date), Fmt.date(bill.dueDate), Icons.Rounded.CalendarMonth, mono = true)
                InfoRow(stringResource(R.string.due_f_repeat), repeatLabel(bill.repeat), Icons.Rounded.Bell)
                if (bill.notes.isNotBlank()) InfoRow(stringResource(R.string.f_notes_short), bill.notes, Icons.Rounded.Edit)
            }
            if (!bill.done) PrimaryButton(stringResource(R.string.due_mark_paid), { onPaid(bill) }, Modifier.fillMaxWidth().enterUp(1))

            Overline(stringResource(R.string.due_history), Modifier.padding(top = 4.dp))
            if (bill.history.isEmpty()) Text(stringResource(R.string.due_history_none), style = MaterialTheme.typography.bodyMedium, color = c.muted)
            else WizCard {
                bill.history.asReversed().forEachIndexed { i, p ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.due_paid_on, Fmt.date(p.paidOn), Fmt.date(p.dueWas)), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.text)
                        (p.amount)?.let { Text(Fmt.amount(it, data.currency), style = MaterialTheme.typography.bodyMedium.merge(Numeric), color = c.muted) }
                    }
                }
                TextButton(onClick = { haptics.tick(); vm.undoPaid(bill) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.due_undo), color = c.accentInk) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(stringResource(R.string.edit), color = c.accentInk, fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(stringResource(R.string.delete), color = c.bad, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(R.string.due_delete_title)) }, text = { Text(stringResource(R.string.due_delete_body)) },
        confirmButton = { TextButton(onClick = { confirmDelete = false; haptics.play(Slot.DELETE); vm.deleteDue(bill.id); onBack() }) { Text(stringResource(R.string.delete), color = c.bad) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

/** New or edited due bill: name, amount, due date, repeat, notes. */
@Composable
fun DueEditor(vm: AppViewModel, existing: DueBill?, data: AppData, onDone: (DueBill?) -> Unit) {
    val c = Wiz.c
    val context = LocalContext.current
    val haptics = rememberWizFeel()
    var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
    var amount by rememberSaveable { mutableStateOf(existing?.amount?.let { Fmt.money(it).replace(",", "") }.orEmpty()) }
    var due by rememberSaveable { mutableStateOf(existing?.dueDate ?: LocalDate.now().plusDays(7)) }
    var repeat by rememberSaveable { mutableStateOf(existing?.repeat ?: Repeat.MONTHLY) }
    var notes by rememberSaveable { mutableStateOf(existing?.notes.orEmpty()) }
    var showErrors by remember { mutableStateOf(false) }
    var picker by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val amountValue = Fmt.parseAmount(amount)
    val amountBad = amount.isNotBlank() && amountValue == null
    val valid = name.isNotBlank() && !amountBad
    val changed = name.isNotBlank() || amount.isNotBlank() || notes.isNotBlank() ||
        (existing != null && (name != existing.name || due != existing.dueDate || repeat != existing.repeat))

    fun save() {
        if (!valid) { showErrors = true; haptics.reject(); return }
        val base = existing ?: DueBill(name = "", dueDate = due)
        // Changing the date of a bill resets its anchor day, so "the 31st" follows what the user chose.
        val anchor = if (existing != null && existing.dueDate == due) existing.anchorDay else due.dayOfMonth
        val b = base.copy(name = name.trim(), amount = amountValue, dueDate = due, repeat = repeat, anchorDay = anchor, notes = notes.trim(), done = if (existing != null && existing.dueDate != due) false else base.done)
        vm.saveDue(b)
        haptics.play(Slot.BILL_SAVED)
        if (!data.notifAsked) {
            vm.notifAsked()
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        onDone(b)
    }
    BackHandler { if (changed && existing == null) confirmDiscard = true else onDone(null) }

    Scaffold(
        containerColor = c.bg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (existing == null) R.string.due_new else R.string.due_edit)) },
                navigationIcon = { IconButton(onClick = { if (changed && existing == null) confirmDiscard = true else onDone(null) }) { Icon(Icons.Rounded.Close, stringResource(R.string.close)) } },
                actions = {
                    TextButton(onClick = ::save, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.save), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (valid) c.accentInk else c.muted)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.bg, titleContentColor = c.text, navigationIconContentColor = c.text),
            )
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Field(
                    name, { name = it }, stringResource(R.string.due_f_name), error = showErrors && name.isBlank(), errorText = stringResource(R.string.required),
                    cap = KeyboardCapitalization.Sentences, modifier = Modifier.enterUp(0),
                )
                Field(
                    amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } }, stringResource(R.string.f_amount).replace("₹", Fmt.cur().symbol.trim()),
                    error = amountBad, errorText = stringResource(R.string.enter_number), keyboard = KeyboardType.Decimal, mono = true,
                )
                DateBox(stringResource(R.string.due_f_date), Fmt.date(due)) { picker = true }
                Text(stringResource(R.string.due_f_repeat), style = MaterialTheme.typography.labelLarge, color = c.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Repeat.entries.forEach { r -> SmallChip(repeatLabel(r), repeat == r, { repeat = r }) }
                }
                Field(notes, { notes = it }, stringResource(R.string.f_notes_short), singleLine = false, cap = KeyboardCapitalization.Sentences)
                Spacer(Modifier.height(24.dp).navigationBarsPadding())
            }
        }
    }

    if (picker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = due.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { picker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { due = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    picker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { picker = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state) }
    }
    if (confirmDiscard) AlertDialog(
        onDismissRequest = { confirmDiscard = false },
        title = { Text(stringResource(R.string.discard_title)) }, text = { Text(stringResource(R.string.discard_body)) },
        confirmButton = { TextButton(onClick = { confirmDiscard = false; onDone(null) }) { Text(stringResource(R.string.discard), color = c.bad) } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text(stringResource(R.string.keep_editing)) } },
    )
}
