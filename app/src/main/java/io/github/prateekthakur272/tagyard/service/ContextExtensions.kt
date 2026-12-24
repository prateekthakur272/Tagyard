package io.github.prateekthakur272.tagyard.service

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** False when nothing on the device can handle [intent]. */
fun Context.startSafely(intent: Intent): Boolean = runCatching { startActivity(intent) }.isSuccess

fun Context.shareText(text: String): Boolean {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    return startSafely(Intent.createChooser(send, null))
}

/** Links come from repo metadata, so only web and mail links are followed. */
fun Context.openUrl(url: String): Boolean {
    val uri = url.toUri()
    if (uri.scheme !in listOf("https", "http", "mailto")) return false
    return startSafely(Intent(Intent.ACTION_VIEW, uri))
}
