package com.wizlabs.billbox.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.wizlabs.billbox.AppViewModel
import com.wizlabs.billbox.R
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.engine.Action
import com.wizlabs.billbox.engine.Expression
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.ui.components.PrimaryButton
import com.wizlabs.billbox.ui.mascot.TallyArt
import com.wizlabs.billbox.ui.mascot.TallyPose
import com.wizlabs.billbox.ui.mascot.drawTally
import com.wizlabs.billbox.ui.motion.rememberWizFeel
import com.wizlabs.billbox.ui.theme.Wiz
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * "Share warranty card" (S12): drawn in code, Tally proud on emerald, item + "Warranty until ...". Carries the amount and the
 * bill photo ONLY when the user ticks them. Offered from a bill with a warranty, never forced; no ads on it.
 */
object ShareCard {
    const val PACKAGE = "com.wizlabs.billbox"
    const val W = 1080
    const val H = 1350

    /** Play link with the install-referrer tag (read by Play Install Referrer; needs no permission). */
    fun playLink(pkg: String = PACKAGE, medium: String = "billbox"): String =
        "https://play.google.com/store/apps/details?id=$pkg&referrer=utm_source%3Dshare%26utm_medium%3D$medium"

    fun shareText(line: String, link: String = playLink()): String = "$line\n$link"

    fun shortText(s: String, max: Int = 40): String = if (s.length <= max) s else s.take(max - 1).trimEnd() + "\u2026"

    /** Draws the card. Call off the main thread. [amount] and [photo] are null unless the user chose to include them. */
    fun render(item: String, until: String, untilLabel: String, amount: String?, photo: Bitmap?, footer: String): Bitmap {
        val img = ImageBitmap(W, H)
        val bmp = img.asAndroidBitmap()
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, H.toFloat(), 0xFF0E9F6E.toInt(), 0xFF065F46.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W.toFloat(), H.toFloat(), p); p.shader = null
        p.style = Paint.Style.STROKE; p.strokeWidth = 4f; p.color = 0x22FFFFFF
        for (r in listOf(260f, 380f, 500f)) c.drawCircle(W / 2f, 430f, r, p)
        p.style = Paint.Style.FILL
        // Tally, proud
        val pose = TallyPose(); pose.update(Expression.PROUD, Action.STILL, 0f, 1f, false)
        val art = TallyArt()
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, ComposeCanvas(c), Size(W.toFloat(), H.toFloat())) {
            val s = 440f
            translate((W - s) / 2f, 430f - s / 2f) { scale(s / 100f, s / 100f, Offset.Zero) { drawTally(art, pose, null) } }
        }
        // item, warranty line
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); p.textAlign = Paint.Align.CENTER
        p.textSize = 68f
        var y = 770f
        for (line in wrap(item, p, W - 160f)) { c.drawText(line, W / 2f, y, p); y += 82f }
        p.typeface = Typeface.DEFAULT; p.textSize = 44f; p.color = 0xE6FFFFFF.toInt()
        c.drawText(untilLabel, W / 2f, y + 12f, p)
        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); p.textSize = 64f; p.color = Color.WHITE
        c.drawText(until, W / 2f, y + 96f, p)
        var bottomUsed = y + 120f
        if (amount != null) {
            p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL); p.textSize = 46f; p.color = 0xE6FFFFFF.toInt()
            c.drawText(amount, W / 2f, y + 170f, p); bottomUsed = y + 190f
        }
        if (photo != null) {
            val box = RectF(W / 2f - 130f, bottomUsed + 10f, W / 2f + 130f, bottomUsed + 10f + 160f)
            if (box.bottom < 1180f) {
                val path = Path().apply { addRoundRect(box, 24f, 24f, Path.Direction.CW) }
                c.save(); c.clipPath(path)
                val sc = maxOf(box.width() / photo.width, box.height() / photo.height)
                val dw = photo.width * sc; val dh = photo.height * sc
                c.drawBitmap(photo, null, RectF(box.centerX() - dw / 2, box.centerY() - dh / 2, box.centerX() + dw / 2, box.centerY() + dh / 2), null)
                c.restore()
            }
        }
        // footer pill
        p.typeface = Typeface.DEFAULT; p.color = 0x26FFFFFF; c.drawRoundRect(RectF(160f, 1220f, W - 160f, 1306f), 43f, 43f, p)
        p.color = Color.WHITE; p.textSize = 40f; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        c.drawText(footer, W / 2f, 1276f, p)
        return bmp
    }

    private fun wrap(text: String, p: Paint, max: Float): List<String> {
        val out = ArrayList<String>(); var cur = ""
        for (w in text.split(' ')) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(t) <= max || cur.isEmpty()) cur = t else { out += cur; cur = w }
        }
        if (cur.isNotEmpty()) out += cur
        return out.take(2)
    }

    /** Sends the card + the Play link through the share sheet (FileProvider, no permission). */
    fun share(ctx: Context, card: Bitmap, text: String, chooser: String) {
        val dir = File(ctx.cacheDir, "camera").apply { mkdirs() } // an existing FileProvider cache path
        val f = File(dir, "wiz_bill_box_warranty_card.png")
        f.outputStream().use { card.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); putExtra(Intent.EXTRA_TEXT, text); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(send, chooser))
    }
}

/** Preview of the card with two opt-in ticks (amount, photo), "Share" and "Not now". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardSheet(vm: AppViewModel, bill: Bill, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val feel = rememberWizFeel()
    val c = Wiz.c
    val until = bill.warrantyUntil ?: return
    var withAmount by remember { mutableStateOf(false) }
    var withPhoto by remember { mutableStateOf(false) }
    val untilLabel = stringResource(R.string.card_until)
    val footer = stringResource(R.string.card_footer)
    val item = ShareCard.shortText(bill.product.ifBlank { bill.store })
    val dateText = Fmt.date(until)
    val amountText = bill.amount?.let { Fmt.rupees(it) }
    val photoName = bill.photos.firstOrNull()?.localName
    val card by produceState<Bitmap?>(null, withAmount, withPhoto) {
        value = withContext(Dispatchers.Default) {
            val thumb = if (withPhoto && photoName != null) vm.photos.load(photoName, 360) else null
            ShareCard.render(item, dateText, untilLabel, if (withAmount) amountText else null, thumb, footer)
        }
    }
    val text = stringResource(R.string.card_share_text, item, dateText, ShareCard.playLink())
    val chooser = stringResource(R.string.card_title)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface, contentColor = c.text) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.card_title), color = c.text, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.card_note), color = c.muted, style = MaterialTheme.typography.bodyMedium)
            card?.let {
                val img = remember(it) { it.asImageBitmap() }
                Image(img, null, Modifier.fillMaxWidth(0.5f).aspectRatio(ShareCard.W.toFloat() / ShareCard.H).clip(RoundedCornerShape(16.dp)).align(Alignment.CenterHorizontally))
            } ?: Spacer(Modifier.height(200.dp))
            if (amountText != null) TickRow(stringResource(R.string.card_with_amount), withAmount) { withAmount = it }
            if (photoName != null) TickRow(stringResource(R.string.card_with_photo), withPhoto) { withPhoto = it }
            PrimaryButton(stringResource(R.string.share), { feel.tap(); card?.let { ShareCard.share(ctx, it, text, chooser) }; onDismiss() }, Modifier.fillMaxWidth(), enabled = card != null)
            TextButton(onClick = onDismiss, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.not_now), color = c.muted) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TickRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = Wiz.c
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, null, colors = CheckboxDefaults.colors(checkedColor = c.accent, checkmarkColor = c.onAccent, uncheckedColor = c.muted))
        Text(label, Modifier.padding(start = 8.dp), color = c.text, style = MaterialTheme.typography.bodyLarge)
    }
}
