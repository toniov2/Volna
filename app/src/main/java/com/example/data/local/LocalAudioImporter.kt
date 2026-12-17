package com.example.data.local

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.net.toUri
import com.example.data.model.DownloadStatus
import com.example.data.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID

class LocalAudioImporter(private val context: Context) {

    private val supportedExtensions = setOf(
        "mp3", "flac", "wav", "m4a", "aac", "ogg", "opus", "alac", "wma", "aiff", "aif", "mka", "webm"
    )

    private data class ScannedAudioCandidate(
        val uri: Uri,
        val displayName: String,
        val parentDocId: String
    )

    suspend fun importAudioUris(uris: List<Uri>): List<TrackEntity> = withContext(Dispatchers.IO) {
        val artDir = File(context.filesDir, "local_art").apply { mkdirs() }
        val semaphore = Semaphore(4)
        coroutineScope {
            uris.map { uri ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        runCatching {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        parseAudioUri(uri, artDir)
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    suspend fun scanDeviceMediaStore(
        existingUris: Set<String> = emptySet(),
        excludedFolderHints: Set<String> = emptySet(),
        minDurationMs: Long = 5_000L
    ): List<TrackEntity> = withContext(Dispatchers.IO) {
        val normalizedExcluded = excludedFolderHints
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projectionList = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.IS_MUSIC,
            MediaStore.Audio.Media.DATE_ADDED
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projectionList.add(MediaStore.Audio.Media.RELATIVE_PATH)
        } else {
            @Suppress("DEPRECATION")
            projectionList.add(MediaStore.Audio.Media.DATA)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            projectionList.add(MediaStore.Audio.Media.BITRATE)
        }

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf(minDurationMs.coerceAtLeast(1000L).toString())
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        val albumArtBaseUri = "content://media/external/audio/albumart".toUri()
        val discovered = ArrayList<TrackEntity>(64)

        runCatching {
            context.contentResolver.query(
                collection,
                projectionList.toTypedArray(),
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val albumIdIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val durIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val mimeIdx = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val nameIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val dateIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val relPathIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1
                @Suppress("DEPRECATION")
                val dataIdx = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                } else -1
                val bitrateIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.BITRATE)
                } else -1

                while (cursor.moveToNext() && discovered.size < 4000) {
                    val mediaId = cursor.getLong(idIdx)
                    val contentUri = ContentUris.withAppendedId(collection, mediaId)
                    val uriStr = contentUri.toString()
                    if (uriStr in existingUris) continue

                    val relPath = if (relPathIdx >= 0) cursor.getString(relPathIdx).orEmpty() else ""
                    val rawPath = if (dataIdx >= 0) cursor.getString(dataIdx).orEmpty() else ""
                    val pathLower = (relPath.ifBlank { rawPath }).lowercase(Locale.ROOT)
                    if (normalizedExcluded.any { hint -> pathLower.contains(hint) }) {
                        continue
                    }

                    val displayName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                    val ext = displayName.substringAfterLast('.', "").uppercase(Locale.ROOT)
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
                    val format = resolveFormatLabel(mime, ext)
                    val rawTitle = if (titleIdx >= 0) cursor.getString(titleIdx).orEmpty() else ""
                    val title = rawTitle.takeIf { it.isNotBlank() }
                        ?: displayName.substringBeforeLast('.').ifBlank { "Локальный трек" }
                    val rawArtist = if (artistIdx >= 0) cursor.getString(artistIdx).orEmpty() else ""
                    val artist = rawArtist.takeIf {
                        it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true)
                    } ?: "Неизвестный артист"
                    val rawAlbum = if (albumIdx >= 0) cursor.getString(albumIdx).orEmpty() else ""
                    val album = rawAlbum.takeIf {
                        it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true)
                    } ?: relPath.trimEnd('/').substringAfterLast('/', "Музыка устройство").ifBlank { "Музыка устройство" }
                    val albumId = if (albumIdIdx >= 0) cursor.getLong(albumIdIdx) else -1L
                    val artUriStr = if (albumId > 0L) {
                        ContentUris.withAppendedId(albumArtBaseUri, albumId).toString()
                    } else null
                    val durationMs = if (durIdx >= 0) cursor.getLong(durIdx).coerceAtLeast(1000L) else 1000L
                    val addedSec = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val addedAtMs = if (addedSec > 0L) addedSec * 1000L else System.currentTimeMillis()
                    val bitrateKbps = if (bitrateIdx >= 0) (cursor.getInt(bitrateIdx) / 1000).coerceAtLeast(0) else 0

                    discovered.add(
                        TrackEntity(
                            id = "ms_$mediaId",
                            title = title,
                            artist = artist,
                            album = album,
                            durationMs = durationMs,
                            artworkResName = "img_cover_acoustic_1796959186189",
                            artworkUrl = artUriStr,
                            sourceType = TrackSource.LOCAL_FILE.name,
                            streamUri = uriStr,
                            localCachePath = uriStr,
                            downloadStatus = DownloadStatus.DOWNLOADED.name,
                            downloadProgress = 1f,
                            isLiked = false,
                            addedAt = addedAtMs,
                            genreTag = format,
                            audioFormat = format,
                            bitrateKbps = bitrateKbps,
                            sampleRateHz = 44100,
                            lyrics = null
                        )
                    )
                }
            }
        }
        discovered
    }

    suspend fun importAudioFolder(
        treeUri: Uri,
        existingUris: Set<String> = emptySet(),
        excludedFolderHints: Set<String> = emptySet(),
        scanLrcSidecars: Boolean = true
    ): List<TrackEntity> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val artDir = File(context.filesDir, "local_art").apply { mkdirs() }
        val collected = mutableListOf<ScannedAudioCandidate>()
        val lrcByDirAndBase = mutableMapOf<String, Uri>()
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        scanFolderRecursive(
            treeUri = treeUri,
            parentDocId = rootDocId,
            results = collected,
            lrcMap = lrcByDirAndBase,
            excludedHints = excludedFolderHints,
            depth = 0
        )

        val candidates = collected.filter { candidate -> candidate.uri.toString() !in existingUris }
        val semaphore = Semaphore(4)
        coroutineScope {
            candidates.map { candidate ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val baseName = candidate.displayName.substringBeforeLast('.').lowercase(Locale.ROOT)
                        val sidecarLrc = if (scanLrcSidecars && baseName.isNotBlank()) {
                            lrcByDirAndBase["${candidate.parentDocId}/$baseName"]
                                ?: lrcByDirAndBase.entries.firstOrNull { (k, _) -> k.endsWith("/$baseName") }?.value
                        } else null
                        val lrcText = sidecarLrc?.let { readLrcText(it) }
                        parseAudioUri(
                            uri = candidate.uri,
                            artDir = artDir,
                            sidecarLyrics = lrcText,
                            knownDisplayName = candidate.displayName
                        )
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    suspend fun findSidecarLrcForTrack(treeUris: Set<String>, track: TrackEntity): String? = withContext(Dispatchers.IO) {
        val streamStr = track.streamUri ?: return@withContext null
        val trackUri = runCatching { streamStr.toUri() }.getOrNull() ?: return@withContext null
        val displayName = queryFileName(trackUri) ?: return@withContext null
        val baseName = displayName.substringBeforeLast('.').lowercase(Locale.ROOT)
        for (treeStr in treeUris) {
            val treeUri = runCatching { treeStr.toUri() }.getOrNull() ?: continue
            val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: continue
            val lrcMap = mutableMapOf<String, Uri>()
            val collected = mutableListOf<ScannedAudioCandidate>()
            scanFolderRecursive(treeUri, rootDocId, collected, lrcMap, emptySet(), 0)
            val matched = lrcMap.entries.firstOrNull { (k, _) -> k.endsWith("/$baseName") }?.value
            if (matched != null) {
                return@withContext readLrcText(matched)
            }
        }
        null
    }

    private fun scanFolderRecursive(
        treeUri: Uri,
        parentDocId: String,
        results: MutableList<ScannedAudioCandidate>,
        lrcMap: MutableMap<String, Uri>,
        excludedHints: Set<String>,
        depth: Int
    ) {
        if (depth > 12 || results.size >= 5000) return
        val normalizedExcluded = excludedHints.map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }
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
                    if (results.size >= 5000) break
                    val docId = cursor.getString(idIdx) ?: continue
                    val name = cursor.getString(nameIdx).orEmpty()
                    val mime = cursor.getString(mimeIdx).orEmpty()

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        val lowerDir = name.lowercase(Locale.ROOT)
                        val isExcluded = normalizedExcluded.any { hint -> lowerDir.contains(hint) }
                        if (!isExcluded) {
                            scanFolderRecursive(treeUri, docId, results, lrcMap, excludedHints, depth + 1)
                        }
                    } else {
                        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        if (ext == "lrc") {
                            val base = name.substringBeforeLast('.').lowercase(Locale.ROOT)
                            lrcMap["$parentDocId/$base"] = docUri
                        } else if (mime.startsWith("audio/") || mime == "application/ogg" || ext in supportedExtensions) {
                            results.add(
                                ScannedAudioCandidate(
                                    uri = docUri,
                                    displayName = name,
                                    parentDocId = parentDocId
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun readLrcText(uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val maxBytes = 131_072
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var totalRead = 0
                while (totalRead < maxBytes) {
                    val toRead = (maxBytes - totalRead).coerceAtMost(buffer.size)
                    val count = stream.read(buffer, 0, toRead)
                    if (count <= 0) break
                    out.write(buffer, 0, count)
                    totalRead += count
                }
                val decoded = out.toByteArray().toString(Charsets.UTF_8).trim()
                decoded.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }

    private fun parseAudioUri(
        uri: Uri,
        artDir: File,
        sidecarLyrics: String? = null,
        knownDisplayName: String? = null
    ): TrackEntity? {
        val trackId = "local_${uri.toString().hashCode().toUInt()}"
        val displayName = knownDisplayName?.takeIf { it.isNotBlank() } ?: queryFileName(uri) ?: "Локальный трек"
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
            lyrics = sidecarLyrics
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
