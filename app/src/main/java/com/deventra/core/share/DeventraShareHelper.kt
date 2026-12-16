package com.deventra.core.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

/**
 * Helper native untuk membagikan informasi acara, tiket, atau laporan melalui Android Share Sheet.
 */
object DeventraShareHelper {

    fun sharePlainText(
        context: Context,
        chooserTitle: String,
        subject: String,
        text: String
    ): Boolean {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
