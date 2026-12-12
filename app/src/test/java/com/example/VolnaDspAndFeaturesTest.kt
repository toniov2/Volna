package com.example

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.player.VolnaStereoDspProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
