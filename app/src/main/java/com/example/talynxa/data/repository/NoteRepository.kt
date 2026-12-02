package com.example.talynxa.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.talynxa.data.model.NoteFile
import com.example.talynxa.data.model.NoteItem
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class NoteRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = false
    }
) {

    fun getDefaultNote(): NoteFile {
        return NoteFile(
            name = "Untitled Note",
            content = emptyList()
        )
    }

    fun getExampleNote(): NoteFile {
        return NoteFile(
            name = "Example",
            content = listOf(
                NoteItem(
                    id = "0",
                    text = "Normalization. 1NF: atomic values in each cell. 2NF: no partial dependencies on a composite key. 3NF: no transitive dependencies (non-key fields depend only on the key). Denormalization is justified when reads far outnumber writes and JOINs become the bottleneck.",
                    tags = listOf("theory", "design"),
                    links = listOf("3")
                ),
                NoteItem(
                    id = "1",
                    text = "B-tree indexes speed up =, <, >, BETWEEN and ORDER BY. A composite index (a, b) helps queries on a and on (a, b), but barely helps queries on b alone. The cost: INSERT and UPDATE get slower and storage use grows.",
                    tags = listOf("theory", "indexes", "performance"),
                    links = listOf("4", "3")
                ),
                NoteItem(
                    id = "2",
                    text = "ACID: Atomicity, Consistency, Isolation, Durability. Isolation levels: Read Uncommitted, Read Committed, Repeatable Read, Serializable. Anomalies each level allows or prevents: dirty read, non-repeatable read, phantom read. PostgreSQL uses Read Committed by default.",
                    tags = listOf("theory", "transactions"),
                    links = listOf("5")
                ),
                NoteItem(
                    id = "3",
                    text = "Task from practice: the monthly customer order report takes 4 seconds on the orders table, which has about 2 million rows. The query plan shows a Seq Scan. Steps: run EXPLAIN (ANALYZE, BUFFERS), then add an index on (customer_id, created_at), and check that the plan changed. Compare the timings before and after.",
                    tags = listOf("practice", "performance", "todo"),
                    links = listOf("1", "0")
                ),
                NoteItem(
                    id = "4",
                    text = "Question to myself: why does the planner often ignore an index on a low-selectivity column (for example, is_active with two values)? Check on a test table and compare with a partial index WHERE is_active = true.",
                    tags = listOf("questions", "indexes", "todo"),
                    links = listOf("1")
                ),
                NoteItem(
                    id = "5",
                    text = "Locks in PostgreSQL: row-level locks are taken by UPDATE, and SELECT ... FOR UPDATE locks rows explicitly. A deadlock happens when two transactions wait for each other. PostgreSQL detects it and rolls back one of the transactions. To reduce the risk, always lock rows in the same order.",
                    tags = listOf("transactions", "practice"),
                    links = listOf("2")
                )
            )
        )
    }

    fun parseJsonString(jsonString: String): Result<NoteFile> {
        return runCatching {
            json.decodeFromString(NoteFile.serializer(), jsonString)
        }
    }

    fun encodeJsonString(noteFile: NoteFile): String {
        return json.encodeToString(NoteFile.serializer(), noteFile)
    }

    fun readNoteFromInputStream(inputStream: InputStream): Result<NoteFile> {
        return runCatching {
            val jsonText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            json.decodeFromString(NoteFile.serializer(), jsonText)
        }
    }

    fun writeNoteToOutputStream(outputStream: OutputStream, noteFile: NoteFile): Result<Unit> {
        return runCatching {
            val jsonText = encodeJsonString(noteFile)
            outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(jsonText) }
        }
    }

    fun readNoteFromFile(file: File): Result<NoteFile> {
        return runCatching {
            val jsonText = file.readText(Charsets.UTF_8)
            json.decodeFromString(NoteFile.serializer(), jsonText)
        }
    }

    fun writeNoteToFile(file: File, noteFile: NoteFile): Result<Unit> {
        return runCatching {
            val jsonText = encodeJsonString(noteFile)
            file.writeText(jsonText, Charsets.UTF_8)
        }
    }

    fun readNoteFromUri(context: Context, uri: Uri): Result<NoteFile> {
        return runCatching {
            if (uri.scheme == "file") {
                val path = uri.path
                if (path != null) {
                    val file = File(path)
                    if (file.exists()) {
                        return readNoteFromFile(file)
                    }
                }
            }
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Cannot open input stream for URI: $uri")
            readNoteFromInputStream(inputStream).getOrThrow()
        }
    }

    fun writeNoteToUri(context: Context, uri: Uri, noteFile: NoteFile): Result<Unit> {
        return runCatching {
            if (uri.scheme == "file") {
                val path = uri.path
                if (path != null) {
                    val file = File(path)
                    return writeNoteToFile(file, noteFile)
                }
            }
            val outputStream = context.contentResolver.openOutputStream(uri, "wt")
                ?: context.contentResolver.openOutputStream(uri)
                ?: throw IllegalArgumentException("Cannot open output stream for URI: $uri")
            writeNoteToOutputStream(outputStream, noteFile).getOrThrow()
        }
    }

    fun readNoteFromIntent(context: Context, intent: Intent?): NoteFile {
        if (intent == null) return getDefaultNote()

        when (intent.action) {
            Intent.ACTION_VIEW -> {
                val uri = intent.data
                if (uri != null) {
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: Exception) {
                        }
                    }
                    readNoteFromUri(context, uri).getOrNull()?.let { return it }
                }
            }
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                val uri: Uri? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                } ?: intent.data

                if (uri != null) {
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: Exception) {
                        }
                    }
                    readNoteFromUri(context, uri).getOrNull()?.let { return it }
                } else {
                    val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!text.isNullOrBlank()) {
                        parseJsonString(text).getOrNull()?.let { return it }
                        return NoteFile(
                            name = "Shared Note",
                            content = listOf(NoteItem(id = "0", text = text, tags = listOf("shared"), links = emptyList()))
                        )
                    }
                }
            }
        }

        return getDefaultNote()
    }
}
