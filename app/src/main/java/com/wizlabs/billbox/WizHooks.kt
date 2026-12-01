package com.wizlabs.billbox

import android.app.Activity
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.billbox.ui.theme.DarkPalette
import com.wizlabs.billbox.ui.theme.LightPalette
import com.wizlabs.update.UpdatePalette
import com.wizlabs.update.WizUpdate

/** Screen state read outside Compose (set from the app composable). */
internal object BillUi {
    /** True unless the calm Home screen is showing: the update card appears on Home only (PLAN §10). */
    @Volatile var busy = false
    /** Set by MainActivity: hides the update card when the user leaves Home. */
    @Volatile var hideCard: (() -> Unit)? = null
    @Volatile var dark = false
}

/** Non-blocking Play update popup (flexible, always dismissible), coloured from this app's tokens. */
internal fun createWizUpdate(activity: Activity): WizUpdate = WizUpdate(activity, object : WizUpdate.Host {
    override fun palette(): UpdatePalette {
        val p = if (BillUi.dark) DarkPalette else LightPalette
        return UpdatePalette(p.surface.toArgb(), p.line.toArgb(), p.text.toArgb(), p.muted.toArgb(), p.accent.toArgb(), p.onAccent.toArgb(), 18)
    }
    override fun mayPromptNow(): Boolean {
        if (BillUi.busy) return false
        val i = activity.window.decorView.rootWindowInsets
        return !(i != null && android.os.Build.VERSION.SDK_INT >= 30 && i.isVisible(android.view.WindowInsets.Type.ime()))
    }
    override fun appName() = activity.getString(R.string.app_full_name)
    override fun restartNote(): String? = null
    /** Keeps the card and the restart bar clear of the Add bill button (56 dp + margin). */
    override fun barBottomOffsetPx() = (84 * activity.resources.displayMetrics.density).toInt()
}, BuildConfig.DEBUG)
