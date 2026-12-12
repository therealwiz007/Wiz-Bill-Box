package com.wizlabs.billbox

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

/** Send feedback (PLAN §10): a mail draft with the app version, Android version and device model only. No IDs, no logs. */
object Contact {
    const val EMAIL = "valvetecho77@gmail.com"

    fun subject(version: String) = "Bill Box $version feedback"

    fun body(version: String) = "\n\n\n--\nBill Box $version · Android ${Build.VERSION.RELEASE} · ${Build.MANUFACTURER} ${Build.MODEL}"

    /** Opens the mail app. Returns false (after copying the address) when there is none. */
    fun sendFeedback(ctx: Context, version: String): Boolean {
        val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject(version))
            putExtra(Intent.EXTRA_TEXT, body(version))
        }
        return try { ctx.startActivity(i); true } catch (e: Exception) {
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText("email", EMAIL))
            false
        }
    }
}
