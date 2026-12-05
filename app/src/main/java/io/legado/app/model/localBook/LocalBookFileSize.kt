package io.legado.app.model.localBook

import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.net.toUri
import kotlinx.coroutines.CancellationException
import splitties.init.appCtx
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.nio.file.attribute.BasicFileAttributes

internal suspend fun localBookFileSize(bookUrl: String): Long? = try {
    if (bookUrl.startsWith("content://")) {
        contentByteSize(bookUrl.toUri())
    } else {
        localFileByteSize(localFile(bookUrl))
    }
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (_: Exception) {
    null
}

internal fun localFile(url: String): File =
    if (url.startsWith("file:", ignoreCase = true)) File(URI(url)) else File(url)

internal fun localFileByteSize(file: File): Long? {
    if (!file.canRead()) return null
    val attributes = Files.readAttributes(file.toPath(), BasicFileAttributes::class.java)
    return attributes.size().takeIf { attributes.isRegularFile }
}

private suspend fun contentByteSize(uri: Uri): Long? {
    val resolver = appCtx.contentResolver
    val metadataSize = try {
        resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (column < 0 || !cursor.moveToFirst() || cursor.isNull(column)) null
            else cursor.getLong(column).takeIf { it >= 0L }
        }
    } catch (_: IllegalArgumentException) {
        null
    }
    return metadataSize ?: contentDescriptorByteSize(uri)
}

internal fun contentDescriptorByteSize(uri: Uri): Long? = appCtx.contentResolver
    .openAssetFileDescriptor(uri, "r")?.use { it.length.takeIf { length -> length >= 0L } }
