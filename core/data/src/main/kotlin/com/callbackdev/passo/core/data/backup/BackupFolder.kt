package com.callbackdev.passo.core.data.backup

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.net.toUri
import com.callbackdev.passo.core.domain.backup.CopyFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream

/** The folder of the automatic copies, as the copy uses it. */
interface BackupFolder {
    enum class Access { READY, LOST, UNREACHABLE }

    /** Keeps the permission on the folder just picked, and says what it is. */
    suspend fun adopt(uri: String): CopyFolder

    /** Gives the permission back; the files stay. */
    suspend fun release(uri: String)

    suspend fun access(folder: CopyFolder): Access

    /** Writes a new file and reads it back; throws, leaving nothing behind, when it is not whole. */
    suspend fun write(folder: CopyFolder, name: String, content: ByteArray): String

    suspend fun exists(uri: String): Boolean

    /** Deletes a copy; true when it is no longer there. */
    suspend fun delete(uri: String): Boolean
}

/**
 * [BackupFolder] on the Storage Access Framework: a tree the reader picked, with the permission
 * kept across restarts, so no storage permission is needed. Each provider answers a failure in
 * its own way: here any exception is taken for the one thing it means.
 */
class SafBackupFolder(private val resolver: ContentResolver) : BackupFolder {
    override suspend fun adopt(uri: String): CopyFolder = withContext(Dispatchers.IO) {
        val tree = uri.toUri()
        resolver.takePersistableUriPermission(tree, PERMISSIONS)
        CopyFolder(
            uri = uri,
            name = nameOf(tree.asDocument())
                ?: tree.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':').orEmpty(),
            onPhone = tree.authority in ON_PHONE,
        )
    }

    override suspend fun release(uri: String) {
        withContext(Dispatchers.IO) {
            runCatching { resolver.releasePersistableUriPermission(uri.toUri(), PERMISSIONS) }
        }
    }

    override suspend fun access(folder: CopyFolder): BackupFolder.Access = withContext(Dispatchers.IO) {
        val tree = folder.uri.toUri()
        val granted = resolver.persistedUriPermissions.any { it.uri == tree && it.isWritePermission }
        when {
            granted && nameOf(tree.asDocument()) != null -> BackupFolder.Access.READY

            // A folder of the phone that does not answer was deleted or moved; one of a service
            // may only be offline.
            !granted || folder.onPhone -> BackupFolder.Access.LOST

            else -> BackupFolder.Access.UNREACHABLE
        }
    }

    override suspend fun write(folder: CopyFolder, name: String, content: ByteArray): String =
        withContext(Dispatchers.IO) {
            val file = DocumentsContract.createDocument(resolver, folder.uri.toUri().asDocument(), JSON, name)
                ?: throw IOException("The folder would not take a new file")
            val whole = runCatching {
                val out = resolver.openOutputStream(file, "w") ?: throw IOException("The copy cannot be opened")
                out.use { it.write(content) }
                resolver.openInputStream(file)?.use { it.holds(content) } == true
            }
            if (whole.getOrDefault(false)) return@withContext file.toString()
            // Half a copy is worse than none: it would be trusted on the wrong day.
            runCatching { DocumentsContract.deleteDocument(resolver, file) }
            throw IOException("The copy was not written whole", whole.exceptionOrNull())
        }

    override suspend fun exists(uri: String): Boolean = withContext(Dispatchers.IO) { nameOf(uri.toUri()) != null }

    override suspend fun delete(uri: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { DocumentsContract.deleteDocument(resolver, uri.toUri()) }.getOrDefault(false) ||
            nameOf(uri.toUri()) == null
    }

    private fun Uri.asDocument(): Uri =
        DocumentsContract.buildDocumentUriUsingTree(this, DocumentsContract.getTreeDocumentId(this))

    /** The name of a document, null when it is not there. */
    private fun nameOf(document: Uri): String? = runCatching {
        resolver.query(document, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else null }
    }.getOrNull()

    /** Whether the stream is [content] to the byte, read a piece at a time: years are many megabytes. */
    private fun InputStream.holds(content: ByteArray): Boolean {
        val piece = ByteArray(PIECE_BYTES)
        var at = 0
        while (true) {
            val read = read(piece)
            if (read < 0) return at == content.size
            if (at + read > content.size) return false
            for (index in 0 until read) if (piece[index] != content[at + index]) return false
            at += read
        }
    }

    private companion object {
        const val PERMISSIONS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        const val JSON = "application/json"
        const val PIECE_BYTES = 64 * 1024

        /** The system's own providers: the phone's storage, its SD card with it, and the downloads. */
        val ON_PHONE = setOf(
            "com.android.externalstorage.documents",
            "com.android.providers.downloads.documents",
        )
    }
}
