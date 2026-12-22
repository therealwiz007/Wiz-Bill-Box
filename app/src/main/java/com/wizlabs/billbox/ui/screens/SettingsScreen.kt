@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.wizlabs.billbox.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.NotificationManagerCompat
import com.wizlabs.billbox.AdSlot
import com.wizlabs.billbox.AdsSetup
import com.wizlabs.billbox.AppViewModel
import com.wizlabs.billbox.BuildConfigInfo
import com.wizlabs.billbox.R
import com.wizlabs.billbox.SyncState
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.engine.TallyBrain
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.ThemeMode
import com.wizlabs.billbox.ui.Icons
import com.wizlabs.billbox.ui.anim.WizBackHandler
import com.wizlabs.billbox.ui.anim.enterUp
import com.wizlabs.billbox.ui.motion.rememberWizFeel
import com.wizlabs.billbox.ui.motion.WizSettings
import com.wizlabs.billbox.ui.components.IconBadge
import com.wizlabs.billbox.ui.components.Overline
import com.wizlabs.billbox.ui.components.PrimaryButton
import com.wizlabs.billbox.ui.components.SmallChip
import com.wizlabs.billbox.ui.components.WizCard
import com.wizlabs.billbox.ui.mascot.Tally
import com.wizlabs.billbox.ui.mascot.tallyContext
import com.wizlabs.billbox.ui.theme.Numeric
import com.wizlabs.billbox.ui.theme.Wiz
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
private fun agoText(millis: Long): String {
    val s = (System.currentTimeMillis() - millis) / 1000
    return when {
        s < 60 -> stringResource(R.string.ago_now)
        s < 3600 -> stringResource(R.string.ago_min, (s / 60).toInt())
        s < 86400 -> stringResource(R.string.ago_h, (s / 3600).toInt())
        else -> stringResource(R.string.ago_d, (s / 86400).toInt())
    }
}

@Composable
fun SettingsScreen(
    vm: AppViewModel, data: AppData, sync: SyncState, signingIn: Boolean,
    onBack: () -> Unit, onSignIn: () -> Unit, onPrivacy: () -> Unit, onFamily: () -> Unit = {},
) {
    val c = Wiz.c
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmSignOut by remember { mutableStateOf(false) }
    val haptics = rememberWizFeel()
    WizBackHandler("settings", onBack = onBack)
    val exported = stringResource(R.string.export_done)
    val exportFailed = stringResource(R.string.export_failed)
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch { vm.toast(if (vm.exportCsv(uri)) exported else exportFailed) }
    }
    val bakSaved = stringResource(R.string.bak_saved)
    val bakFailed = stringResource(R.string.bak_failed)
    val bakRestored = stringResource(R.string.bak_restored)
    val bakBad = stringResource(R.string.bak_bad)
    var confirmRestore by remember { mutableStateOf<android.net.Uri?>(null) }
    val backupSave = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch { vm.toast(if (vm.exportBackup(uri) >= 0) bakSaved else bakFailed) }
    }
    val backupPick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) confirmRestore = uri }
    var canNotify by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    val askNotif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        canNotify = NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    Scaffold(
        containerColor = c.bg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.bg, titleContentColor = c.text, navigationIconContentColor = c.text),
            )
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ---- Account ----
            Overline(stringResource(R.string.sec_account))
            WizCard(Modifier.enterUp(1)) {
                val acc = data.account
                if (acc == null) {
                    Text(stringResource(R.string.not_signed_in), style = MaterialTheme.typography.titleMedium, color = c.text)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.not_signed_in_body), style = MaterialTheme.typography.bodyMedium, color = c.muted)
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(stringResource(R.string.sign_in_google), onSignIn, Modifier.fillMaxWidth(), loading = signingIn)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.AccountCircle, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            if (acc.name.isNotBlank()) Text(acc.name, style = MaterialTheme.typography.titleSmall, color = c.text)
                            Text(acc.email, style = MaterialTheme.typography.bodyMedium, color = c.muted)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = { confirmSignOut = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.sign_out_switch), color = c.bad)
                    }
                }
            }

            // ---- Backup ----
            if (data.account != null) {
                Overline(stringResource(R.string.sec_backup), Modifier.padding(top = 8.dp))
                WizCard(Modifier.enterUp(2)) {
                    val pending = data.bills.count { it.dirty }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tally(TallyBrain.decide(tallyContext(data, sync)), 48.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            val head = when (sync) {
                                SyncState.Running -> stringResource(R.string.syncing)
                                is SyncState.Failed -> stringResource(R.string.last_sync_failed)
                                SyncState.NeedsSignIn -> stringResource(R.string.sign_in_again)
                                else -> data.lastSyncAt?.let { stringResource(R.string.synced_ago, agoText(it)) } ?: stringResource(R.string.not_synced)
                            }
                            AnimatedContent(head, transitionSpec = { fadeIn(tween(200, 40)) togetherWith fadeOut(tween(120)) }, label = "syncHead") { h ->
                                Text(h, style = MaterialTheme.typography.titleSmall, color = c.text)
                            }
                            Text(
                                if (sync is SyncState.Failed) sync.message
                                else if (pending > 0) pluralStringResource(R.plurals.waiting_upload, pending, pending)
                                else pluralStringResource(R.plurals.bills_in_drive, data.bills.size, data.bills.size),
                                style = MaterialTheme.typography.bodySmall, color = c.muted,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { haptics.tap(); if (sync is SyncState.NeedsSignIn) onSignIn() else vm.requestSync() }, enabled = sync != SyncState.Running,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.sync_now), color = c.accentInk, fontWeight = FontWeight.Bold) }
                        data.rootFolderId?.let { root ->
                            OutlinedButton(
                                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://drive.google.com/drive/folders/$root"))) } },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, tint = c.accentInk, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.open_folder), color = c.text, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // ---- Reminders (N3) ----
            Overline(stringResource(R.string.sec_reminders), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(3)) {
                SwitchRow(stringResource(R.string.remind_master), data.remindersOn) { vm.setReminders(on = it) }
                if (data.remindersOn) {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = c.line)
                    SwitchRow(stringResource(R.string.remind_30), data.remind30) { vm.setReminders(r30 = it) }
                    SwitchRow(stringResource(R.string.remind_7), data.remind7) { vm.setReminders(r7 = it) }
                    SwitchRow(stringResource(R.string.remind_1), data.remind1) { vm.setReminders(r1 = it) }
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.remind_time), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = c.text)
                        Text("10:00", style = MaterialTheme.typography.bodyLarge.merge(Numeric), color = c.muted)
                    }
                    if (!canNotify) {
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.notif_blocked), style = MaterialTheme.typography.bodySmall, color = c.warn)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= 33) askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
                                runCatching {
                                    if (Build.VERSION.SDK_INT < 33 || !NotificationManagerCompat.from(context).areNotificationsEnabled())
                                        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.notif_allow), color = c.accentInk) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.remind_note), style = MaterialTheme.typography.labelMedium, color = c.muted)
                }
            }

            // ---- Bill due reminders + currency (2.4.0) ----
            Overline(stringResource(R.string.due_title), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(3)) {
                SwitchRow(stringResource(R.string.due_remind_switch), data.dueRemindersOn, stringResource(R.string.due_remind_sub)) { vm.setDueReminders(it) }
            }
            Overline(stringResource(R.string.cur_title), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(3)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Fmt.CURRENCIES.forEach { cur -> SmallChip(if (cur.symbol.trim() == cur.code) cur.code else "${cur.symbol.trim()} ${cur.code}", data.currency == cur.code, { haptics.tick(); vm.setCurrency(cur.code) }) }
                }
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.cur_body), style = MaterialTheme.typography.bodySmall, color = c.muted)
            }

            // ---- Warranty window ----
            Overline(stringResource(R.string.sec_window), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(4)) {
                var w by remember(data.warrantyReminderDays) { mutableFloatStateOf(data.warrantyReminderDays.toFloat()) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.window_body), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.text)
                    Text(stringResource(R.string.n_days, w.toInt()), style = MaterialTheme.typography.titleSmall.merge(Numeric), color = c.accentInk)
                }
                Slider(
                    value = w, onValueChange = { w = it }, valueRange = 7f..90f,
                    onValueChangeFinished = { vm.setReminderDays(w.toInt()) },
                    colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent, inactiveTrackColor = c.line),
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }

            // ---- Export (N6) ----
            Overline(stringResource(R.string.sec_export), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(5), onClick = {
                if (data.bills.isEmpty()) vm.toast(context.getString(R.string.export_empty)) else csv.launch("wiz-bill-box-${LocalDate.now()}.csv")
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Download, null, tint = c.accentInk)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.export_csv), style = MaterialTheme.typography.titleSmall, color = c.text)
                        Text(stringResource(R.string.export_body), style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
            }

            // ---- Backup file (2.4.0): offline, no sign-in ----
            Overline(stringResource(R.string.bak_title), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(5)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp)).clickable { backupSave.launch("wiz-bill-box-backup-${LocalDate.now()}.zip") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Download, null, tint = c.accentInk)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.bak_save), style = MaterialTheme.typography.titleSmall, color = c.text)
                        Text(stringResource(R.string.bak_save_sub), style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = c.line)
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp)).clickable { backupPick.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FolderOpen, null, tint = c.accentInk)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.bak_restore), style = MaterialTheme.typography.titleSmall, color = c.text)
                        Text(stringResource(R.string.bak_restore_sub), style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
            }

            // ---- Sound and touch ----
            Overline(stringResource(R.string.sec_feel), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(6)) {
                SwitchRow(stringResource(R.string.sounds_switch), WizSettings.sounds, stringResource(R.string.sounds_body)) { on ->
                    WizSettings.setSounds(context, on); if (on) haptics.toggle(true)
                }
                SwitchRow(stringResource(R.string.vibration_switch), WizSettings.vibration, stringResource(R.string.vibration_body)) { on ->
                    WizSettings.setVibration(context, on); if (on) haptics.haptic(com.wizlabs.billbox.engine.Hap.CLICK)
                }
                SwitchRow(stringResource(R.string.show_mascot), WizSettings.showMascot, stringResource(R.string.show_mascot_body)) { on ->
                    WizSettings.setShowMascot(context, on); haptics.tick()
                }
            }

            // ---- Appearance ----
            Overline(stringResource(R.string.sec_appearance), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(6)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallChip(stringResource(R.string.theme_system), data.theme == ThemeMode.SYSTEM, { vm.setTheme(ThemeMode.SYSTEM) })
                    SmallChip(stringResource(R.string.theme_light), data.theme == ThemeMode.LIGHT, { vm.setTheme(ThemeMode.LIGHT) })
                    SmallChip(stringResource(R.string.theme_dark), data.theme == ThemeMode.DARK, { vm.setTheme(ThemeMode.DARK) })
                }
            }

            // ---- About ----
            Overline(stringResource(R.string.sec_about), Modifier.padding(top = 8.dp))
            WizCard(Modifier.enterUp(7), onClick = {
                val pkg = context.packageName
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))) }
                    .recoverCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))) }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                    Icon(Icons.Rounded.Star, null, tint = c.accentInk)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.rate_app), style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f))
                }
            }
            val noMail = stringResource(R.string.feedback_no_mail)
            WizCard(Modifier.enterUp(7), onClick = {
                if (!com.wizlabs.billbox.Contact.sendFeedback(context, BuildConfigInfo.versionName(context))) vm.toast(noMail)
            }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                    Icon(Icons.Rounded.Edit, null, tint = c.accentInk)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.send_feedback), style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f))
                }
            }
            WizCard(Modifier.enterUp(7), onClick = onFamily) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                    Icon(Icons.Rounded.Devices, null, tint = c.accentInk)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.more_wiz_apps), style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, null, tint = c.muted)
                }
            }
            WizCard(Modifier.enterUp(7), onClick = onPrivacy) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                    Icon(Icons.Rounded.Policy, null, tint = c.accentInk)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.privacy_policy), style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f))
                }
            }
            Column(Modifier.padding(start = 4.dp, bottom = 8.dp)) {
                Text(Wordmark(18f), maxLines = 1)
                Text(stringResource(R.string.about_line, BuildConfigInfo.versionName(context)), style = MaterialTheme.typography.labelMedium.merge(Numeric), color = c.muted)
            }
            // Ad slots (ads OFF: both render nothing and take no space).
            if (AdsSetup.ENABLED) { AdSlot("settings"); AdSlot("adfree") }
            Spacer(Modifier.height(16.dp))
        }
        }
    }

    confirmRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { confirmRestore = null },
            title = { Text(stringResource(R.string.bak_restore_title)) }, text = { Text(stringResource(R.string.bak_restore_body)) },
            confirmButton = { TextButton(onClick = { confirmRestore = null; scope.launch { vm.toast(if (vm.restoreBackup(uri) != null) bakRestored else bakBad) } }) { Text(stringResource(R.string.bak_restore_go), color = c.accentInk) } },
            dismissButton = { TextButton(onClick = { confirmRestore = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (confirmSignOut) {
        val pending = data.bills.count { it.dirty }
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(stringResource(R.string.signout_title)) },
            text = { Text(if (pending > 0) pluralStringResource(R.plurals.signout_pending, pending, pending) else stringResource(R.string.signout_body)) },
            confirmButton = { TextButton(onClick = { haptics.play(com.wizlabs.billbox.engine.Slot.DELETE); confirmSignOut = false; vm.signOut() }) { Text(stringResource(R.string.sign_out), color = c.bad) } },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, body: String? = null, onChange: (Boolean) -> Unit) {
    val c = Wiz.c
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = c.text)
            if (body != null) Text(body, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = c.onAccent, uncheckedTrackColor = c.surface2, uncheckedBorderColor = c.line, uncheckedThumbColor = c.muted))
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val c = Wiz.c
    WizBackHandler("privacy", onBack = onBack)
    Scaffold(
        containerColor = c.bg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.privacy_policy)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.bg, titleContentColor = c.text, navigationIconContentColor = c.text),
            )
        },
    ) { pad ->
        AndroidView(
            factory = { ctx -> WebView(ctx).apply { settings.javaScriptEnabled = false; loadUrl("file:///android_asset/privacy-policy.html") } },
            modifier = Modifier.fillMaxSize().padding(pad),
        )
    }
}
