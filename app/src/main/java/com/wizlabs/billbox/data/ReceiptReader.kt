package com.wizlabs.billbox.data

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Reads the text on a stored bill photo with ML Kit's bundled on-device recognizer (the model ships inside the app, so it works offline and
 * on the very first scan). Nothing is uploaded; the user confirms any result.
 */
object ReceiptReader {
    /** The recognised text, or null when the photo is missing or reading failed. */
    suspend fun read(photos: Photos, name: String): String? = withContext(Dispatchers.IO) {
        val bitmap = photos.load(name, 1800) ?: return@withContext null
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            runCatching { recognizer.process(InputImage.fromBitmap(bitmap, 0)).await().text }.getOrNull()
        } finally {
            recognizer.close()
        }
    }
}
