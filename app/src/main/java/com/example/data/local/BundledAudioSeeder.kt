package com.example.data.local

import android.content.Context
import com.example.data.model.DownloadStatus
import com.example.data.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

class BundledAudioSeeder(
    private val context: Context,
    private val dao: MusicDao
) {
    private data class SeedSpec(
        val id: String,
        val title: String,
        val artist: String,
        val album: String,
        val genreTag: String,
        val artworkResName: String,
        val baseFreqs: DoubleArray,
        val tempoHz: Double,
        val durationSec: Int,
        val isLiked: Boolean,
        val lyrics: String
    )

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.getTrackCount() > 0) {
            val legacyTrack = dao.getTrackById("bundled_acoustic_linen")
            if (legacyTrack != null &&
                (legacyTrack.artist == "Лесной Струнный" || legacyTrack.title == "Утренний сад" || legacyTrack.genreTag == "Чиллаут")
            ) {
                dao.updateTrackMetadata(
                    trackId = "bundled_acoustic_linen",
                    title = "Солнечный бриз",
                    artist = "Лазурный Горизонт",
                    album = "Летний Эфир",
                    genreTag = "Акустика • Чиллаут",
                    artworkUrl = legacyTrack.artworkUrl
                )
            }
            return@withContext
        }

        val audioDir = File(context.filesDir, "bundled_audio").apply { mkdirs() }
        val now = System.currentTimeMillis()

        val specs = listOf(
            SeedSpec(
                id = "bundled_midnight_aurora",
                title = "Полярный дрифт",
                artist = "Северный Сигнал",
                album = "Ночная Волна",
                genreTag = "Эмбиент",
                artworkResName = "img_cover_midnight_1796959185385",
                baseFreqs = doubleArrayOf(220.0, 261.63, 329.63, 392.0),
                tempoHz = 0.5,
                durationSec = 24,
                isLiked = true,
                lyrics = """
                    [00:00] Тишина ложится на стеклянный горизонт
                    [00:05] Зелёные волны плывут сквозь ночной эфир
                    [00:10] Каждый импульс звука растворяет время
                    [00:15] Остаётся только чистый свет и ритм
                    [00:20] Мы в потоке северного сияния
                """.trimIndent()
            ),
            SeedSpec(
                id = "bundled_lofi_rain",
                title = "Неоновый дождь",
                artist = "Тёплый Винил",
                album = "Окно в полночь",
                genreTag = "Lo-Fi",
                artworkResName = "img_cover_lofi_1796959185725",
                baseFreqs = doubleArrayOf(174.61, 220.0, 261.63, 329.63),
                tempoHz = 1.25,
                durationSec = 26,
                isLiked = true,
                lyrics = """
                    [00:00] Капли стучат по тёплому стеклу
                    [00:06] Фонари рисуют отражения в лужах
                    [00:12] Старая пластинка кружится без спешки
                    [00:18] Город засыпает под мягкий аккорд
                    [00:22] Ночь хранит уют в каждой ноте
                """.trimIndent()
            ),
            SeedSpec(
                id = "bundled_synth_horizon",
                title = "Хромовый горизонт",
                artist = "Кассетный Луч",
                album = "Ретровейв 84",
                genreTag = "Синтвейв",
                artworkResName = "img_cover_synth_1796959185538",
                baseFreqs = doubleArrayOf(196.0, 246.94, 293.66, 369.99),
                tempoHz = 2.0,
                durationSec = 22,
                isLiked = false,
                lyrics = """
                    [00:00] Неоновая трасса уходит в закат
                    [00:05] Аналоговый синтезатор набирает ход
                    [00:10] Хромовые блики на зеркалах ночи
                    [00:15] Бесконечный драйв цифровых воспоминаний
                """.trimIndent()
            ),
            SeedSpec(
                id = "bundled_acoustic_linen",
                title = "Солнечный бриз",
                artist = "Лазурный Горизонт",
                album = "Летний Эфир",
                genreTag = "Акустика • Чиллаут",
                artworkResName = "img_cover_acoustic_1796959186189",
                baseFreqs = doubleArrayOf(261.63, 329.63, 392.0, 493.88),
                tempoHz = 1.0,
                durationSec = 25,
                isLiked = true,
                lyrics = """
                    [00:00] Тёплый ветер касается побережья
                    [00:06] Мягкий перелив прозрачных аккордов
                    [00:12] Золотой закат ложится на воду
                    [00:18] Спокойное дыхание чистого звука
                """.trimIndent()
            ),
            SeedSpec(
                id = "bundled_midnight_pulse",
                title = "Глубокое эхо",
                artist = "Северный Сигнал",
                album = "Ночная Волна",
                genreTag = "Электроника",
                artworkResName = "img_cover_midnight_1796959185385",
                baseFreqs = doubleArrayOf(146.83, 220.0, 261.63, 349.23),
                tempoHz = 1.5,
                durationSec = 24,
                isLiked = false,
                lyrics = """
                    [00:00] Пульс глубины слышен издалека
                    [00:06] Резонанс рождает мягкую волну
                    [00:12] Пространство дышит в такт биению
                    [00:18] Чистый звук без единого провода
                """.trimIndent()
            ),
            SeedSpec(
                id = "bundled_lofi_tea",
                title = "Чашка у окна",
                artist = "Тёплый Винил",
                album = "Окно в полночь",
                genreTag = "Чилл",
                artworkResName = "img_cover_lofi_1796959185725",
                baseFreqs = doubleArrayOf(164.81, 196.0, 246.94, 293.66),
                tempoHz = 0.85,
                durationSec = 28,
                isLiked = false,
                lyrics = """
                    [00:00] Пар поднимается над горячей чашкой
                    [00:07] За окном мелькают огни проспекта
                    [00:14] Гармония простых мгновений тишины
                    [00:21] Всё лишнее остаётся за порогом
                """.trimIndent()
            )
        )

        val entities = specs.mapIndexed { idx, spec ->
            val wavFile = File(audioDir, "${spec.id}.wav")
            if (!wavFile.exists()) {
                writeHarmonicWav(wavFile, spec.baseFreqs, spec.tempoHz, spec.durationSec)
            }
            TrackEntity(
                id = spec.id,
                title = spec.title,
                artist = spec.artist,
                album = spec.album,
                durationMs = spec.durationSec * 1000L,
                artworkResName = spec.artworkResName,
                artworkUrl = null,
                sourceType = TrackSource.BUNDLED.name,
                streamUri = wavFile.toURI().toString(),
                localCachePath = wavFile.absolutePath,
                downloadStatus = DownloadStatus.DOWNLOADED.name,
                downloadProgress = 1f,
                isLiked = spec.isLiked,
                addedAt = now - (idx * 60_000L),
                lastPlayedAt = if (idx < 3) now - (idx * 300_000L) else null,
                genreTag = spec.genreTag,
                audioFormat = "WAV",
                bitrateKbps = 352,
                sampleRateHz = 22050,
                lyrics = spec.lyrics
            )
        }

        dao.upsertTracks(entities)

        val playlists = listOf(
            PlaylistEntity(
                id = "pl_night_wave",
                name = "Ночная волна",
                description = "Глубокий эмбиент и синтезаторы для позднего вечера",
                artworkResName = "img_cover_midnight_1796959185385",
                createdAt = now - 10_000L
            ) to listOf("bundled_midnight_aurora", "bundled_midnight_pulse", "bundled_synth_horizon"),
            PlaylistEntity(
                id = "pl_lofi_focus",
                name = "Дождливый фокус",
                description = "Мягкий lo-fi и тёплое акустическое звучание без сети",
                artworkResName = "img_cover_lofi_1796959185725",
                createdAt = now - 20_000L
            ) to listOf("bundled_lofi_rain", "bundled_lofi_tea", "bundled_acoustic_linen"),
            PlaylistEntity(
                id = "pl_neon_drive",
                name = "Неоновый драйв",
                description = "Ретро-волны и пульсирующие ритмы",
                artworkResName = "img_cover_synth_1796959185538",
                createdAt = now - 30_000L
            ) to listOf("bundled_synth_horizon", "bundled_midnight_pulse", "bundled_midnight_aurora"),
            PlaylistEntity(
                id = "pl_warm_morning",
                name = "Солнечное утро",
                description = "Лёгкие мелодии для спокойного старта дня",
                artworkResName = "img_cover_acoustic_1796959186189",
                createdAt = now - 40_000L
            ) to listOf("bundled_acoustic_linen", "bundled_lofi_tea", "bundled_lofi_rain")
        )

        playlists.forEach { (playlist, trackIds) ->
            dao.insertPlaylistWithTracks(playlist, trackIds)
        }
    }

    private fun writeHarmonicWav(
        file: File,
        chordFreqs: DoubleArray,
        tempoHz: Double,
        durationSec: Int
    ) {
        val sampleRate = 22050
        val totalSamples = sampleRate * durationSec
        val dataSize = totalSamples * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            val chunkSamples = 2048
            val buf = ByteBuffer.allocate(chunkSamples * 2).order(ByteOrder.LITTLE_ENDIAN)
            var i = 0
            while (i < totalSamples) {
                buf.clear()
                val count = minOf(chunkSamples, totalSamples - i)
                for (j in 0 until count) {
                    val sampleIdx = i + j
                    val t = sampleIdx.toDouble() / sampleRate
                    val fadeIn = minOf(1.0, t / 1.2)
                    val fadeOut = minOf(1.0, (durationSec - t) / 1.5)
                    val envelope = fadeIn * fadeOut

                    val pulse = 0.65 + 0.35 * sin(2.0 * PI * tempoHz * t)
                    var wave = 0.0
                    chordFreqs.forEachIndexed { idx, freq ->
                        val mod = 1.0 + 0.002 * sin(2.0 * PI * (0.25 + idx * 0.1) * t)
                        val noteWeight = 0.4 + 0.6 * ((sin(2.0 * PI * (tempoHz * 0.5) * t + idx * 1.3) + 1.0) * 0.5)
                        wave += sin(2.0 * PI * freq * mod * t) * noteWeight
                    }
                    wave += 0.55 * sin(2.0 * PI * (chordFreqs[0] * 0.5) * t)
                    val normalized = (wave / (chordFreqs.size + 1.0)) * pulse * envelope * 0.65
                    val pcm = (normalized.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    buf.putShort(pcm)
                }
                out.write(buf.array(), 0, count * 2)
                i += count
            }
        }
    }
}
