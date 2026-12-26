package com.callbackdev.passo.core.data.backup

import android.content.Context
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.DocumentsProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.backup.BackupFolder.Access
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import java.io.File
import java.io.FileNotFoundException

/** The automatic copy's folder against a document provider over files on disk (docs/adr/0017-automatic-copy.md). */
@RunWith(AndroidJUnit4::class)
class SafBackupFolderTest {
    /** The least a provider must do to hold a tree of documents; the document id is the path under [root]. */
    class DiskProvider : DocumentsProvider() {
        lateinit var root: File
        var truncates = false

        override fun onCreate() = true
        override fun queryRoots(projection: Array<out String>?): Cursor = MatrixCursor(arrayOf("root_id"))
        override fun queryChildDocuments(parent: String, projection: Array<out String>?, order: String?): Cursor =
            MatrixCursor(COLUMNS)

        override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor {
            val file = file(documentId)
            return MatrixCursor(COLUMNS).apply { addRow(arrayOf(documentId, file.name)) }
        }

        override fun isChildDocument(parent: String, child: String) = child.startsWith(parent)
        override fun createDocument(parent: String, mimeType: String, name: String): String =
            "$parent/$name".also { File(root, it).createNewFile() }

        override fun deleteDocument(documentId: String) {
            file(documentId).delete()
        }

        override fun openDocument(id: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor {
            // Reading back a file this provider keeps cutting short gives something else.
            if (truncates && mode == "r") file(id).writeText("half")
            return ParcelFileDescriptor.open(file(id), ParcelFileDescriptor.parseMode(mode))
        }

        private fun file(id: String) = File(root, id).takeIf { it.exists() } ?: throw FileNotFoundException(id)

        private companion object {
            val COLUMNS = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME)
        }
    }

    @get:Rule val disk = TemporaryFolder()

    private lateinit var provider: DiskProvider
    private lateinit var directory: File
    private val folders = SafBackupFolder(ApplicationProvider.getApplicationContext<Context>().contentResolver)

    private fun tree(authority: String = CLOUD) = DocumentsContract.buildTreeDocumentUri(authority, "Copies").toString()

    private fun install(authority: String) {
        provider = Robolectric.buildContentProvider(DiskProvider::class.java).create(
            ProviderInfo().apply {
                this.authority = authority
                exported = true
                grantUriPermissions = true
                readPermission = android.Manifest.permission.MANAGE_DOCUMENTS
                writePermission = android.Manifest.permission.MANAGE_DOCUMENTS
            },
        ).get().also { it.root = disk.root }
    }

    @Before
    fun setUp() {
        directory = disk.newFolder("Copies")
        install(CLOUD)
    }

    @Test
    fun `a folder is adopted, written, read back and thinned out`() = runTest {
        val folder = folders.adopt(tree())
        assertThat(folder.name).isEqualTo("Copies")
        assertThat(folder.onPhone).isFalse()
        assertThat(folders.access(folder)).isEqualTo(Access.READY)

        // Longer than one piece of the reading back.
        val content = "passo ".repeat(40_000).toByteArray()
        val copy = folders.write(folder, "passo-auto.json", content)
        assertThat(File(directory, "passo-auto.json").readBytes()).isEqualTo(content)
        assertThat(folders.exists(copy)).isTrue()
        assertThat(folders.delete(copy)).isTrue()
        assertThat(folders.exists(copy)).isFalse()
        // Already gone counts as deleted: the list must not keep it for ever.
        assertThat(folders.delete(copy)).isTrue()
    }

    @Test
    fun `a copy that does not read back whole is taken away`() = runTest {
        val folder = folders.adopt(tree())
        provider.truncates = true
        val failure = runCatching { folders.write(folder, "passo-auto.json", "a whole backup".toByteArray()) }
        assertThat(failure.isFailure).isTrue()
        assertThat(directory.list().orEmpty()).isEmpty()
    }

    @Test
    fun `without its permission a folder is lost, unanswering it is only away`() = runTest {
        val folder = folders.adopt(tree())
        directory.deleteRecursively()
        assertThat(folders.access(folder)).isEqualTo(Access.UNREACHABLE)
        folders.release(folder.uri)
        assertThat(folders.access(folder)).isEqualTo(Access.LOST)
    }

    @Test
    fun `a folder of the phone is told apart, and lost when deleted`() = runTest {
        install(PHONE)
        val folder = folders.adopt(tree(PHONE))
        assertThat(folder.onPhone).isTrue()
        assertThat(folders.access(folder)).isEqualTo(Access.READY)
        directory.deleteRecursively()
        assertThat(folders.access(folder)).isEqualTo(Access.LOST)
    }

    private companion object {
        const val CLOUD = "org.example.cloud.documents"
        const val PHONE = "com.android.externalstorage.documents"
    }
}
