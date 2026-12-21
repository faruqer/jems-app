package com.example.lostitemreport

import android.content.Context
import android.graphics.ImageDecoder
import android.net.Uri
import android.view.View
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.IOException
import java.text.DateFormat
import java.util.Date

// Shows a date in the language the app is using
fun formatDate(context: Context, date: Long): String {
    val locale = context.resources.configuration.locales[0]
    return DateFormat.getDateInstance(DateFormat.LONG, locale).format(Date(date))
}

// Copies the picked photo into the app's own folder. Permission to read a
// gallery Uri is temporary, but our own copy can always be opened.
fun copyPhoto(context: Context, uri: Uri): String? {
    val file = File(context.filesDir, "photo_${System.currentTimeMillis()}.jpg")
    try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { from ->
            file.outputStream().use { to -> from.copyTo(to) }
        }
        return file.path
    } catch (e: IOException) {
        return null
    } catch (e: SecurityException) {
        return null
    }
}

// Shows the photo, or a placeholder icon if there is none
fun showPhoto(view: ImageView, path: String?) {
    view.setImageResource(R.drawable.ic_photo)
    if (path == null) return
    try {
        val source = ImageDecoder.createSource(File(path))
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // Shrink big camera photos so they do not use too much memory
            val longestSide = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(maxOf(1, longestSide / 1000))
        }
        view.setImageBitmap(bitmap)
    } catch (e: IOException) {
        // The file is not a readable image, so the placeholder stays
    }
}

// Keeps the layout clear of the status bar, navigation bar and keyboard
fun addSystemBarPadding(view: View) {
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
    }
}
