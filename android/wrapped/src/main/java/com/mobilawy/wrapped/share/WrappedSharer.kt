package com.mobilawy.wrapped.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** FileProvider subclass so the library never clashes with the host app's own provider. */
class WrappedFileProvider : FileProvider()

/**
 * Saving and sharing the Wrapped story image.
 *
 * The default flow (used by "Share My Wrapped") is the Android share sheet, which
 * lists Instagram, WhatsApp, Facebook, etc. [instagramStoriesIntent] opens the
 * Instagram Story composer directly if the product wants a dedicated button.
 */
object WrappedSharer {
    private const val INSTAGRAM_PACKAGE = "com.instagram.android"

    private fun authority(context: Context) = "${context.packageName}.mobilawy.wrapped.files"

    /** Writes the image to the app cache and returns a shareable content:// Uri. */
    suspend fun saveImage(context: Context, bitmap: Bitmap, year: Int): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "wrapped").apply { mkdirs() }
        val file = File(dir, "mobilawy_wrapped_$year.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileProvider.getUriForFile(context, authority(context), file)
    }

    /** System share sheet with the image, a caption and the deep link. */
    fun chooserIntent(image: Uri, text: String, link: String?): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, image)
            putExtra(Intent.EXTRA_TEXT, listOfNotNull(text, link).joinToString(" "))
            clipData = ClipData.newRawUri(null, image) // shows the image preview in the sheet
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, null)
    }

    /**
     * Opens the image as the background of a new Instagram Story.
     * Needs a Meta (Facebook) App ID. Returns null when Instagram cannot take it.
     */
    fun instagramStoriesIntent(context: Context, image: Uri, facebookAppId: String): Intent? {
        val intent = Intent("com.instagram.share.ADD_TO_STORY").apply {
            setDataAndType(image, "image/png")
            putExtra("source_application", facebookAppId)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setPackage(INSTAGRAM_PACKAGE)
        }
        if (intent.resolveActivity(context.packageManager) == null) return null
        context.grantUriPermission(INSTAGRAM_PACKAGE, image, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return intent
    }
}
