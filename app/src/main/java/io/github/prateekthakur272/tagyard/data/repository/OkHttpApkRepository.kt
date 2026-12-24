package io.github.prateekthakur272.tagyard.data.repository

import io.github.prateekthakur272.tagyard.domain.model.Apk
import io.github.prateekthakur272.tagyard.domain.repository.ApkRepository
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class OkHttpApkRepository @Inject constructor(private val client: OkHttpClient) : ApkRepository {

    override suspend fun download(apk: Apk, target: File, onProgress: (Float?) -> Unit) {
        withContext(Dispatchers.IO) {
            val call = client.newCall(Request.Builder().url(apk.url).build())
            // Cancelling the coroutine also aborts a blocked read.
            val handle = coroutineContext[Job]?.invokeOnCompletion { call.cancel() }
            try {
                call.execute().use { response ->
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    val total = apk.size.takeIf { it > 0 } ?: response.body.contentLength()
                    var done = 0L
                    var shown: Int? = null
                    response.body.byteStream().use { input ->
                        target.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                ensureActive()
                                val read = input.read(buffer)
                                if (read < 0) break
                                output.write(buffer, 0, read)
                                done += read
                                val percent = if (total > 0) (done * 100 / total).toInt() else -1
                                if (percent != shown) {
                                    shown = percent
                                    ensureActive()
                                    onProgress(if (percent < 0) null else percent / 100f)
                                }
                            }
                        }
                    }
                    if (apk.size > 0 && done != apk.size) throw IOException("The download is incomplete")
                }
            } catch (e: IOException) {
                ensureActive() // a cancelled call is not a failed download
                throw e
            } finally {
                handle?.dispose()
            }
        }
    }
}
