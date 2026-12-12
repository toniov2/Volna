package com.example.data.local

import android.content.Context
import com.example.data.model.DownloadStatus
import com.example.data.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class OfflineAudioDownloader(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val dao: MusicDao
) {
    private val offlineDir: File
        get() = File(context.filesDir, "offline_audio").apply { mkdirs() }

    suspend fun downloadTrack(trackId: String): Boolean = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId) ?: return@withContext false

        if (track.sourceType == TrackSource.BUNDLED.name || track.sourceType == TrackSource.LOCAL_FILE.name) {
            dao.updateDownloadState(
                trackId = trackId,
                status = DownloadStatus.DOWNLOADED.name,
                progress = 1f,
                cachePath = track.localCachePath ?: track.streamUri
            )
            return@withContext true
        }

        val remoteUrl = track.streamUri
        if (remoteUrl.isNullOrBlank()) {
            dao.updateDownloadState(trackId, DownloadStatus.FAILED.name, 0f, null)
            return@withContext false
        }

        dao.updateDownloadState(trackId, DownloadStatus.DOWNLOADING.name, 0.05f, null)
        val targetFile = File(offlineDir, "${trackId.replace("[^a-zA-Z0-9_-]".toRegex(), "_")}.mp3")

        return@withContext try {
            val request = Request.Builder().url(remoteUrl).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    dao.updateDownloadState(trackId, DownloadStatus.FAILED.name, 0f, null)
                    return@withContext false
                }
                val body = response.body ?: run {
                    dao.updateDownloadState(trackId, DownloadStatus.FAILED.name, 0f, null)
                    return@withContext false
                }
                val totalBytes = body.contentLength().coerceAtLeast(1L)
                var downloaded = 0L
                var lastReported = 0f

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val progress = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0.05f, 0.99f)
                            if (progress - lastReported >= 0.1f) {
                                lastReported = progress
                                dao.updateDownloadState(trackId, DownloadStatus.DOWNLOADING.name, progress, null)
                            }
                        }
                    }
                }
            }
            dao.updateDownloadState(
                trackId = trackId,
                status = DownloadStatus.DOWNLOADED.name,
                progress = 1f,
                cachePath = targetFile.absolutePath
            )
            true
        } catch (_: Exception) {
            targetFile.delete()
            dao.updateDownloadState(trackId, DownloadStatus.FAILED.name, 0f, null)
            false
        }
    }

    suspend fun removeOfflineCopy(trackId: String) = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId) ?: return@withContext
        if (track.sourceType == TrackSource.SPOTIFY.name) {
            track.localCachePath?.let { path ->
                runCatching { File(path).delete() }
            }
            dao.updateDownloadState(trackId, DownloadStatus.NOT_DOWNLOADED.name, 0f, null)
        }
    }
}
