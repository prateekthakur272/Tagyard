package io.github.prateekthakur272.tagyard.service

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.service.FileExporter
import java.io.File
import java.io.IOException
import javax.inject.Inject

private const val APK_TYPE = "application/vnd.android.package-archive"
const val DEFAULT_SAVE_FOLDER = "Download/Tagyard"

/** Writes through MediaStore or the folder the user picked, so no storage permission is needed. */
class AndroidFileExporter @Inject constructor(
    @ApplicationContext private val context: Context,
) : FileExporter {
    private val resolver get() = context.contentResolver

    override val hasDefaultFolder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override fun saveApk(source: File, fileName: String, folder: String?) {
        try {
            when {
                folder != null -> saveToFolder(source, fileName, folder.toUri())
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> saveToDownloads(source, fileName)
                else -> throw IOException("Choose a folder first")
            }
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            // Providers throw all sorts: revoked access, a deleted folder, a removed card.
            throw IOException(e)
        }
    }

    private fun saveToFolder(source: File, fileName: String, tree: Uri) {
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val target = DocumentsContract.createDocument(resolver, parent, APK_TYPE, fileName)
            ?: throw IOException("Couldn't create the file")
        try {
            write(source, target)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, target) }
            throw e
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveToDownloads(source: File, fileName: String) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, APK_TYPE)
            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Tagyard")
            put(MediaStore.Downloads.IS_PENDING, 1) // hidden until complete
        }
        val target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Couldn't create the file")
        try {
            write(source, target)
            resolver.update(target, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(target, null, null) }
            throw e
        }
    }

    private fun write(source: File, target: Uri) {
        val output = resolver.openOutputStream(target) ?: throw IOException("Couldn't open the file")
        output.use { out -> source.inputStream().use { it.copyTo(out) } }
    }
}
