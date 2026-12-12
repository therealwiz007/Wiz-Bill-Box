package com.wizlabs.billbox.ui.family

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wizlabs.billbox.R
import com.wizlabs.billbox.ui.Icons
import com.wizlabs.billbox.ui.anim.WizBackHandler
import com.wizlabs.billbox.ui.anim.enterUp
import com.wizlabs.billbox.ui.components.WizCard
import com.wizlabs.billbox.ui.theme.Wiz

/** A live Wiz Labs app (house link, not an ad). Bill Box itself is never listed. Own packages only. */
data class WizApp(val pkg: String, val name: String, @StringRes val line: Int, @DrawableRes val icon: Int)

object WizFamily {
    val apps = listOf(
        WizApp("com.wizlabs.wizdipcharts", "Wiz Dip Charts", R.string.fam_dip, R.drawable.family_dip),
        WizApp("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel),
        WizApp("com.wizlabs.gpscamera", "Wiz GPS Camera", R.string.fam_gpscam, R.drawable.family_gpscam),
        WizApp("com.wizlabs.pdfmaster", "Wiz PDF Master", R.string.fam_pdf, R.drawable.family_pdf),
        WizApp("com.wizlabs.photofit", "Wiz Photo Fit", R.string.fam_photofit, R.drawable.family_photofit),
    )

    fun marketUri(pkg: String) = "market://details?id=$pkg"
    fun webUri(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    /** Opens the app's Play page: the Play app first, the browser if there is none. */
    fun open(ctx: Context, pkg: String) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(marketUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }
}

/** "More Wiz apps": icon, name, one line, opens Play. No ads on this screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreWizAppsScreen(onBack: () -> Unit) {
    val c = Wiz.c
    val ctx = LocalContext.current
    WizBackHandler("family", onBack = onBack)
    Scaffold(
        containerColor = c.bg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.more_wiz_apps)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.bg, titleContentColor = c.text, navigationIconContentColor = c.text),
            )
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.more_wiz_sub), style = MaterialTheme.typography.bodyMedium, color = c.muted)
                WizFamily.apps.forEachIndexed { i, a ->
                    WizCard(Modifier.enterUp(i), onClick = { WizFamily.open(ctx, a.pkg) }) {
                        Row(Modifier.heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(a.icon), null, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, c.line, RoundedCornerShape(12.dp)))
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(a.name, color = c.text, style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(a.line), color = c.muted, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(stringResource(R.string.open_play), color = c.accentInk, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.size(12.dp))
            }
        }
    }
}
