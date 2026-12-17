package com.example

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.remote.LrclibEntry
import com.example.data.remote.LrclibParser
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.matchesTrackQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VolnaDspAndFeaturesTest {

    @Before
    fun resetDsp() {
        VolnaStereoDspProcessor.updateSettings(
            balance = 0f,
            mono = false,
            normalize = false,
            preampDb = 0f
        )
        VolnaStereoDspProcessor.configure(
            AudioProcessor.AudioFormat(44100, 2, C.ENCODING_PCM_16BIT)
        )
        VolnaStereoDspProcessor.flush(AudioProcessor.StreamMetadata.DEFAULT)
    }

    private fun runStereoSample(left: Short, right: Short): Pair<Short, Short> {
        val input = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
        input.putShort(left)
        input.putShort(right)
        input.flip()

        VolnaStereoDspProcessor.queueInput(input)
        val out = VolnaStereoDspProcessor.getOutput().order(ByteOrder.nativeOrder())
        val outL = out.short
        val outR = out.short
        return outL to outR
    }

    @Test
    fun stereoBalanceCenter_preservesChannels() {
        VolnaStereoDspProcessor.updateSettings(balance = 0f, mono = false)
        val (outL, outR) = runStereoSample(10000, -10000)
        assertTrue("Left channel preserved near 10000, got $outL", kotlin.math.abs(outL - 10000) <= 2)
        assertTrue("Right channel preserved near -10000, got $outR", kotlin.math.abs(outR - (-10000)) <= 2)
    }

    @Test
    fun stereoBalanceFullLeft_mutesRightChannel() {
        VolnaStereoDspProcessor.updateSettings(balance = -1f, mono = false)
        val (outL, outR) = runStereoSample(12000, 12000)
        assertTrue("Left channel remains active ($outL)", outL > 11000)
        assertEquals("Right channel must be muted at full left balance", 0.toShort(), outR)
    }

    @Test
    fun stereoBalanceFullRight_mutesLeftChannel() {
        VolnaStereoDspProcessor.updateSettings(balance = 1f, mono = false)
        val (outL, outR) = runStereoSample(12000, 12000)
        assertEquals("Left channel must be muted at full right balance", 0.toShort(), outL)
        assertTrue("Right channel remains active ($outR)", outR > 11000)
    }

    @Test
    fun monoMode_averagesLeftAndRightEqually() {
        VolnaStereoDspProcessor.updateSettings(balance = 0f, mono = true)
        val (outL, outR) = runStereoSample(16000, 4000)
        assertEquals("Mono channels must match", outL, outR)
        assertTrue("Mono level near average 10000, got $outL", kotlin.math.abs(outL - 10000) <= 5)
    }

    @Test
    fun bassBoostAndSpatial3d_processStereoSignalCleanly() {
        VolnaStereoDspProcessor.updateSettings(
            balance = 0f,
            mono = false,
            bassStrength = 800,
            spatial3dEnabled = true,
            spatial3dStrength = 750
        )
        val frames = 64
        val input = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.nativeOrder())
        repeat(frames) { idx ->
            val phase = (idx / 16f) * kotlin.math.PI.toFloat() * 2f
            val l = (kotlin.math.sin(phase) * 9000f).toInt().toShort()
            val r = (kotlin.math.cos(phase) * 5000f).toInt().toShort()
            input.putShort(l)
            input.putShort(r)
        }
        input.flip()

        VolnaStereoDspProcessor.queueInput(input)
        val out = VolnaStereoDspProcessor.getOutput().order(ByteOrder.nativeOrder())
        assertEquals(frames * 4, out.remaining())

        var totalEnergy = 0L
        var channelDiffSum = 0L
        while (out.remaining() >= 4) {
            val l = out.short.toInt()
            val r = out.short.toInt()
            totalEnergy += kotlin.math.abs(l) + kotlin.math.abs(r)
            channelDiffSum += kotlin.math.abs(l - r)
        }
        assertTrue("Processed output must contain non-zero audio energy", totalEnergy > 10_000L)
        assertTrue("3D spatializer must preserve stereo separation", channelDiffSum > 5_000L)

        VolnaStereoDspProcessor.updateSettings(bassStrength = 0, spatial3dEnabled = false)
    }

    @Test
    fun trackPlayableOfflineAndFormatLabel() {
        val offlineTrack = Track(
            id = "t1",
            title = "Midnight",
            artist = "Volna",
            album = "Hi-Res",
            durationMs = 180_000L,
            sourceType = TrackSource.LOCAL_FILE,
            localCachePath = "content://audio/1",
            downloadStatus = DownloadStatus.DOWNLOADED,
            audioFormat = "FLAC",
            bitrateKbps = 1411
        )
        assertTrue(offlineTrack.isPlayableOffline)
        assertEquals("FLAC • 1411 kbps", offlineTrack.formatLabel)

        val uncachedSpotify = offlineTrack.copy(
            sourceType = TrackSource.SPOTIFY,
            localCachePath = null,
            downloadStatus = DownloadStatus.NOT_DOWNLOADED
        )
        assertFalse(uncachedSpotify.isPlayableOffline)
    }

    @Test
    fun searchQuery_matchesCyrillicYoFoldingAndMultiTokens() {
        val track = Track(
            id = "t_ru",
            title = "Тёплый рассвет",
            artist = "Северный Сигнал",
            album = "Горизонт",
            genreTag = "Эмбиент",
            durationMs = 210_000L,
            sourceType = TrackSource.LOCAL_FILE
        )
        assertTrue(matchesTrackQuery(track, "теплый"))
        assertTrue(matchesTrackQuery(track, "ТЁПЛЫЙ сигнал"))
        assertTrue(matchesTrackQuery(track, "эмбиент рассвет"))
        assertFalse(matchesTrackQuery(track, "металл"))
    }

    @Test
    fun lrclibParser_cleansTitlesFiltersPlaceholdersAndPicksSyncedDurationMatch() {
        assertEquals(
            "Solar Drift",
            LrclibParser.cleanTrackTitle("  Solar Drift [Official Video] (HD).flac ")
        )
        assertFalse(LrclibParser.isMeaningfulArtist("Лазурный Горизонт"))
        assertFalse(LrclibParser.isMeaningfulArtist("Неизвестный артист"))
        assertTrue(LrclibParser.isMeaningfulArtist("Кибер Океан"))

        val jsonPayload = """
            [
              {"id":1,"trackName":"Wave","duration":200.0,"instrumental":true,"syncedLyrics":"[00:01.00] Skip"},
              {"id":2,"trackName":"Wave","duration":180.0,"instrumental":false,"plainLyrics":"Plain text"},
              {"id":3,"trackName":"Wave","duration":182.0,"instrumental":false,"syncedLyrics":"[00:05.00] Synced close"},
              {"id":4,"trackName":"Wave","duration":260.0,"instrumental":false,"syncedLyrics":"[00:05.00] Synced far"}
            ]
        """.trimIndent()
        val parsed = LrclibParser.parseList(jsonPayload)
        assertEquals(4, parsed.size)

        val picked = LrclibParser.pickBestCandidate(parsed, expectedDurationSec = 181)
        assertEquals("[00:05.00] Synced close", picked)
        assertNull(LrclibParser.extractBestText(LrclibEntry(id = 9, instrumental = true, syncedLyrics = "[00:01.00] x")))
    }
}
