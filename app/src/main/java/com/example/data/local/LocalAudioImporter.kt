package com.example.data.local

import android.content.Context
import android.content.Intent
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.data.model.DownloadStatus
import com.example.data.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

class LocalAudioImporter(private val context: Context) {

    private val supportedExtensions = setOf(
        "mp3", "flac", "wav", "m4a", "aac", "ogg", "opus", "alac", "wma", "aiff", "aif", "mka", "webm"
    )

    suspend fun importAudioUris(uris: List<Uri>): List<TrackEntity> = withContext(Dispatchers.IO) {
        val artDir = File(context.filesDir, "local_art").apply { mkdirs() }
        val imported = mutableListOf<TrackEntity>()
        for (uri in uris) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            parseAudioUri(uri, artDir)?.let { imported.add(it) }
        }
        imported
    }

    suspend fun importAudioFolder(
        treeUri: Uri,
        existingUris: Set<String> = emptySet()
    ): List<TrackEntity> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val artDir = File(context.filesDir, "local_art").apply { mkdirs() }
        val collectedUris = mutableListOf<Uri>()
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        scanFolderRecursive(treeUri, rootDocId, collectedUris, depth = 0)

        collectedUris
            .filter { it.toString() !in existingUris }
            .mapNotNull { uri -> parseAudioUri(uri, artDir) }
    }

    private fun scanFolderRecursive(
        treeUri: Uri,
        parentDocId: String,
        results: MutableList<Uri>,
        depth: Int
    ) {
        if (depth > 4 || results.size >= 250) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idIdx) ?: continue
                    val name = cursor.getString(nameIdx).orEmpty()
                    val mime = cursor.getString(mimeIdx).orEmpty()

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        scanFolderRecursive(treeUri, docId, results, depth + 1)
                    } else {
                        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        if (mime.startsWith("audio/") || mime == "application/ogg" || ext in supportedExtensions) {
                            results.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, docId))
                        }
                    }
                }
            }
        }
    }

    private fun parseAudioUri(uri: Uri, artDir: File): TrackEntity? {
        val trackId = "local_${uri.toString().hashCode().toUInt()}"
        val displayName = queryFileName(uri) ?: "Локальный трек"
        val ext = displayName.substringAfterLast('.', "").uppercase(Locale.ROOT)
        val fallbackTitle = displayName.substringBeforeLast('.').ifBlank { displayName }

        val retriever = MediaMetadataRetriever()
        var title = fallbackTitle
        var artist = "Локальный файл"
        var album = "Устройство"
        var durationMs = 0L
        var bitrateKbps = 0
        var sampleRateHz = 44100
        var detectedFormat = ext.ifBlank { "AUDIO" }
        var artworkPath: String? = null

        try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }?.let { title = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() }?.let { artist = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.takeIf { it.isNotBlank() }?.let { album = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.let { durationMs = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toIntOrNull()?.let { bitrateKbps = (it / 1000).coerceAtLeast(0) }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                    ?.toIntOrNull()?.let { sampleRateHz = it }
            }

            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
                ?: context.contentResolver.getType(uri)
            detectedFormat = resolveFormatLabel(mime, ext)

            val embeddedArt = retriever.embeddedPicture
            if (embeddedArt != null && embeddedArt.isNotEmpty()) {
                val artFile = File(artDir, "art_${trackId}.jpg")
                if (!artFile.exists() || artFile.length() == 0L) {
                    artFile.writeBytes(embeddedArt)
                }
                artworkPath = artFile.toURI().toString()
            }
        } catch (_: Exception) {
            // Keep extension fallback
        } finally {
            runCatching { retriever.release() }
        }

        // Fallback format/sample-rate extraction via MediaExtractor for FLAC/OPUS/OGG containers
        if (bitrateKbps == 0 || detectedFormat == "AUDIO") {
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(context, uri, null)
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    if (mime.startsWith("audio/")) {
                        detectedFormat = resolveFormatLabel(mime, ext)
                        if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRateHz = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                            bitrateKbps = (format.getInteger(MediaFormat.KEY_BIT_RATE) / 1000).coerceAtLeast(0)
                        }
                        break
                    }
                }
            } catch (_: Exception) {
            } finally {
                runCatching { extractor.release() }
            }
        }

        return TrackEntity(
            id = trackId,
            title = title,
            artist = artist,
            album = album,
            durationMs = durationMs.coerceAtLeast(1000L),
            artworkResName = "img_cover_acoustic_1796959186189",
            artworkUrl = artworkPath,
            sourceType = TrackSource.LOCAL_FILE.name,
            streamUri = uri.toString(),
            localCachePath = uri.toString(),
            downloadStatus = DownloadStatus.DOWNLOADED.name,
            downloadProgress = 1f,
            isLiked = false,
            addedAt = System.currentTimeMillis(),
            genreTag = detectedFormat,
            audioFormat = detectedFormat,
            bitrateKbps = bitrateKbps,
            sampleRateHz = sampleRateHz,
            lyrics = null
        )
    }

    private fun resolveFormatLabel(mime: String?, ext: String): String {
        val m = mime.orEmpty().lowercase(Locale.ROOT)
        return when {
            m.contains("flac") || ext == "FLAC" -> "FLAC"
            m.contains("opus") || ext == "OPUS" -> "OPUS"
            m.contains("vorbis") || m.contains("ogg") || ext == "OGG" -> "OGG"
            m.contains("mpeg") || ext == "MP3" -> "MP3"
            m.contains("mp4a") || m.contains("aac") || ext == "M4A" || ext == "AAC" -> "AAC"
            m.contains("raw") || m.contains("wav") || ext == "WAV" -> "WAV"
            m.contains("alac") || ext == "ALAC" -> "ALAC"
            ext.isNotBlank() -> ext
            else -> "AUDIO"
        }
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }
}
