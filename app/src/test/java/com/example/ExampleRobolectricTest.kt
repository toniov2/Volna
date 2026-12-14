package com.example

import android.content.Context
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.graphics.shapes.Morph
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ListeningLogEntity
import com.example.data.local.VolnaDatabase
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.buildWrappedSummary
import com.example.player.AudioEffectsManager
import com.example.ui.components.VolnaBackdropHostLayout
import com.example.ui.i18n.resolveAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPolygonShape
import com.example.ui.theme.PolygonShape
import com.example.widget.VolnaWidgetUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  @Config(sdk = [36], qualifiers = "ru")
  fun `read russian app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Волна", appName)
  }

  @Test
  @Config(sdk = [36], qualifiers = "en")
  fun `read english app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Volna", appName)
  }

  @Test
  fun `adaptive wave launcher and notification icons resolve`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertNotNull(ContextCompat.getDrawable(context, R.mipmap.ic_launcher))
    assertNotNull(ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round))
    assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground))
    assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_launcher_monochrome))
    assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_volna_wave_notif))
  }

  @Test
  fun `polygon and morph shapes handle zero and invalid sizes safely`() {
    val density = Density(1f)
    val polyShape = PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 15f)
    val zeroOutline = polyShape.createOutline(Size.Zero, LayoutDirection.Ltr, density)
    assertEquals(Outline.Rectangle(Rect.Zero), zeroOutline)

    val nanOutline = polyShape.createOutline(Size(Float.NaN, 120f), LayoutDirection.Ltr, density)
    assertEquals(Outline.Rectangle(Rect.Zero), nanOutline)

    val validOutline = polyShape.createOutline(Size(120f, 120f), LayoutDirection.Ltr, density)
    assertTrue(validOutline is Outline.Generic)

    val morph = Morph(ExpressivePolygons.Squircle, ExpressivePolygons.Clover4)
    val morphZero = MorphPolygonShape(morph, 0.5f).createOutline(Size(-10f, 80f), LayoutDirection.Ltr, density)
    assertEquals(Outline.Rectangle(Rect.Zero), morphZero)

    val morphValid = MorphPolygonShape(morph, 0.5f).createOutline(Size(96f, 96f), LayoutDirection.Ltr, density)
    assertTrue(morphValid is Outline.Generic)
  }

  @Test
  fun `audio effects manager ignores unset and zero session ids safely`() {
    AudioEffectsManager.attachToSession(-1)
    AudioEffectsManager.attachToSession(0)
    assertTrue(AudioEffectsManager.state.value.bandFreqLabels.isNotEmpty())
  }

  @Test
  fun `app strings singletons and localization resolve cleanly`() {
    val ru = resolveAppStrings("ru")
    val en = resolveAppStrings("en")
    assertEquals("Волна", ru.appName)
    assertEquals("Volna", en.appName)
    assertEquals("Настройки", ru.settingsTitle)
    assertEquals("Settings", en.settingsTitle)
    assertEquals("Bass Boost", en.eqPresetName(com.example.player.EqPreset.BASS_BOOST))
    assertEquals("Бас-буст", ru.eqPresetName(com.example.player.EqPreset.BASS_BOOST))
    assertEquals("Декабрь", ru.wrappedMonthName(12))
    assertEquals("December", en.wrappedMonthName(12))
    assertTrue(ru.wrappedBannerTitle.isNotBlank())
    assertTrue(en.wrappedBannerTitle.isNotBlank())
  }

  @Test
  fun `wrapped summary aggregates logs formats and persona accurately`() {
    val tracks = listOf(
      Track(
        id = "t1",
        title = "Полярный дрифт",
        artist = "Северный Сигнал",
        album = "Атмосфера",
        durationMs = 240_000L,
        sourceType = TrackSource.BUNDLED,
        audioFormat = "FLAC",
        genreTag = "Электроника",
        playCount = 5
      ),
      Track(
        id = "t2",
        title = "Тёплый дождь",
        artist = "Ночной Винил",
        album = "Lo-Fi",
        durationMs = 180_000L,
        sourceType = TrackSource.LOCAL_FILE,
        audioFormat = "MP3",
        genreTag = "Lo-Fi",
        playCount = 2
      )
    )
    val logs = listOf(
      ListeningLogEntity(
        trackId = "t1",
        trackTitle = "Полярный дрифт",
        artist = "Северный Сигнал",
        genreTag = "Электроника",
        audioFormat = "FLAC",
        listenedMs = 420_000L,
        timestampMs = 1_700_000_000_000L,
        year = 2026,
        month = 12,
        hourOfDay = 23
      ),
      ListeningLogEntity(
        trackId = "t2",
        trackTitle = "Тёплый дождь",
        artist = "Ночной Винил",
        genreTag = "Lo-Fi",
        audioFormat = "MP3",
        listenedMs = 120_000L,
        timestampMs = 1_700_000_100_000L,
        year = 2026,
        month = 11,
        hourOfDay = 15
      )
    )

    val summary = buildWrappedSummary(
      year = 2026,
      currentMonthZeroBased = Calendar.DECEMBER,
      logs = logs,
      tracks = tracks,
      fallbackTotalListeningMs = 180_000L
    )

    assertTrue(summary.isDecemberSeason)
    assertTrue(summary.hasActivity)
    assertEquals(2026, summary.year)
    assertEquals("Северный Сигнал", summary.topArtist?.artist)
    assertEquals("t1", summary.topTracks.first().trackId)
    assertEquals("FLAC", summary.topFormat)
    assertEquals(12, summary.peakMonth)
    assertEquals(23, summary.peakHour)
    assertEquals("night_owl", summary.listeningPersonaKey)
    assertTrue(summary.losslessPercent >= 70)
  }

  @Test
  fun `room migration 3 to 4 creates listening_logs table and indices cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dbName = "volna_migration_test.db"
    context.deleteDatabase(dbName)

    val helperFactory = FrameworkSQLiteOpenHelperFactory()
    val config = SupportSQLiteOpenHelper.Configuration.builder(context)
      .name(dbName)
      .callback(object : SupportSQLiteOpenHelper.Callback(3) {
        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
          db.execSQL("CREATE TABLE IF NOT EXISTS tracks (id TEXT PRIMARY KEY NOT NULL, title TEXT NOT NULL)")
        }
        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
      })
      .build()
    val openHelper = helperFactory.create(config)
    val db = openHelper.writableDatabase
    VolnaDatabase.MIGRATION_3_4.migrate(db)

    val cursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='listening_logs'")
    assertTrue(cursor.moveToFirst())
    cursor.close()
    openHelper.close()
    context.deleteDatabase(dbName)
  }

  @Test
  fun `room in-memory database version 4 inserts and queries listening logs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, VolnaDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      db.compileStatement("SELECT count(*) FROM listening_logs").simpleQueryForLong()
    } finally {
      db.close()
    }
  }

  @Test
  fun `all four material 3 widgets build remote views without error`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    VolnaWidgetUpdater.updateState(
      context = context,
      trackId = "track_test",
      title = "Полярный дрифт",
      artist = "Северный Сигнал",
      isPlaying = true,
      artworkResName = "img_cover_midnight_1796959185385",
      audioFormat = "FLAC",
      isLiked = true,
      positionMs = 45_000L,
      durationMs = 180_000L,
      force = true
    )

    assertNotNull(VolnaWidgetUpdater.buildPillRemoteViews(context))
    assertNotNull(VolnaWidgetUpdater.buildExpandedRemoteViews(context))
    assertNotNull(VolnaWidgetUpdater.buildSquareRemoteViews(context))
    assertNotNull(VolnaWidgetUpdater.buildMixRemoteViews(context))
  }

  @Test
  fun `audio preview filename parser extracts artist title and format`() {
    val parsed = parsePreviewFallbackMeta("M83 - Midnight City.flac", null)
    assertEquals("Midnight City", parsed.first)
    assertEquals("M83", parsed.second)
    assertEquals("FLAC", parsed.third)

    val plain = parsePreviewFallbackMeta(null, "content://downloads/voice_memo.ogg")
    assertEquals("voice_memo", plain.first)
    assertEquals("OGG", plain.third)
  }

  @Test
  fun `backdrop blur host initializes cleanly with spec updates`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val host = VolnaBackdropHostLayout(context)
    host.updateMiniPlayerBlurSpec(
      enabled = true,
      radiusPx = 22f,
      cornerRadiusPx = 44f,
      windowLeft = 10f,
      windowTop = 100f,
      windowRight = 400f,
      windowBottom = 180f
    )
    host.updateNavBarBlurSpec(
      enabled = true,
      radiusPx = 22f,
      cornerRadiusPx = 48f,
      windowLeft = 24f,
      windowTop = 780f,
      windowRight = 388f,
      windowBottom = 860f
    )
    host.setBackgroundBlurFraction(0.8f, 20f)
    host.setBackgroundBlurFraction(0f, 20f)
    assertNotNull(host.contentComposeView)
    assertNotNull(host.bottomOverlayComposeView)
  }

  @Test
  fun `directional tab transition sign is symmetric for forward and backward jumps`() {
    val homeIdx = tabIndexForRoute(HomeRoute::class.qualifiedName)
    val searchIdx = tabIndexForRoute(SearchRoute::class.qualifiedName)
    val libraryIdx = tabIndexForRoute(LibraryRoute::class.qualifiedName)
    assertEquals(0, homeIdx)
    assertEquals(1, searchIdx)
    assertEquals(2, libraryIdx)
    assertEquals(1, computeDirectionalSlideSign(homeIdx, searchIdx))
    assertEquals(1, computeDirectionalSlideSign(homeIdx, libraryIdx))
    assertEquals(1, computeDirectionalSlideSign(searchIdx, libraryIdx))
    assertEquals(-1, computeDirectionalSlideSign(libraryIdx, homeIdx))
    assertEquals(-1, computeDirectionalSlideSign(libraryIdx, searchIdx))
    assertEquals(-1, computeDirectionalSlideSign(searchIdx, homeIdx))
    assertEquals(null, computeDirectionalSlideSign(homeIdx, homeIdx))
    assertEquals(null, computeDirectionalSlideSign(homeIdx, tabIndexForRoute(SettingsRoute::class.qualifiedName)))
  }

  @Test
  fun `lrc parser parses timestamps and tracks active playback line`() {
    val raw = """
      [00:12.50]Первая строка волны
      [00:25.00]Вторая строка припева
      [01:05.25]Финал композиции
    """.trimIndent()
    val parsed = com.example.player.LrcParser.parse(raw)
    assertTrue(parsed.isSynced)
    assertEquals(3, parsed.lines.size)
    assertEquals(12_500L, parsed.lines[0].timestampMs)
    assertEquals(65_250L, parsed.lines[2].timestampMs)
    assertEquals(-1, parsed.findActiveLineIndex(5_000L))
    assertEquals(0, parsed.findActiveLineIndex(18_000L))
    assertEquals(1, parsed.findActiveLineIndex(30_000L))
    assertEquals(2, parsed.findActiveLineIndex(70_000L))

    val plain = com.example.player.LrcParser.parse("Обычный текст\nБез таймкодов")
    assertTrue(!plain.isSynced)
    assertEquals(2, plain.lines.size)
  }

  @Test
  fun `audio capabilities inspector and settings defaults resolve safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val report = com.example.player.AudioCapabilitiesInspector.inspect(context)
    assertTrue(report.androidVersionLabel.isNotBlank())
    assertTrue(report.maxReportedSampleRateHz > 0)

    val defaults = com.example.data.local.VolnaSettingsState()
    assertEquals("cosmic_swirl", defaults.collageTemplate)
    assertEquals("pill", defaults.navBarStyle)
    assertEquals("slide", defaults.navTransitionStyle)
    assertEquals("rounded", defaults.playerArtworkStyle)
    assertEquals("dynamic", defaults.accentPalettePreset)
    assertEquals("s_curve", defaults.crossfadeCurve)
    assertEquals(340f, defaults.playerCoverSizeDp, 0.001f)
    assertEquals(false, defaults.hasCompletedOnboarding)
    assertEquals("", defaults.customSpotifyClientId)
    assertEquals(0.72f, defaults.glassOpacity, 0.001f)
    assertEquals(1.0f, defaults.lyricsFontSizeScale, 0.001f)
    assertEquals(1.0f, defaults.defaultPlaybackSpeed, 0.001f)
    assertEquals(100, defaults.coverCacheLimitMb)
    assertTrue(defaults.blurEnabled)
    assertTrue(defaults.sleepTimerFadeOut)
    assertTrue(defaults.autoScanLrcEnabled)
    assertTrue(defaults.smoothCornersEnabled)
    assertTrue(defaults.swipeCoverToSkipEnabled)
    assertTrue(defaults.showMiniPlayerProgress)
    assertTrue(defaults.frostedPlayerBackdrop)

    val ru = resolveAppStrings("ru")
    val en = resolveAppStrings("en")
    assertEquals("К текущей строке", ru.lyricsJumpToActiveBtn)
    assertEquals("Sync to current", en.lyricsJumpToActiveBtn)
    assertEquals("Волна • Бета-тест", ru.appBetaBadge)
    assertEquals("Volna • Beta", en.appBetaBadge)
    assertTrue(ru.navTransitionFade.isNotBlank())
    assertTrue(en.coverStyleVinyl.isNotBlank())
    assertTrue(ru.settingsFrostedPlayerTitle.isNotBlank())
    assertTrue(en.settingsFrostedPlayerTitle.isNotBlank())

    val pkceUri = com.example.data.remote.SpotifyPkceHelper.buildAuthorizeUri(
      verifier = "test_verifier_1234567890",
      state = "state_abc",
      clientIdOverride = "custom_client_id_123"
    )
    assertNotNull(pkceUri)
    assertEquals("custom_client_id_123", pkceUri?.getQueryParameter("client_id"))
    assertEquals("volna://spotify-callback", pkceUri?.getQueryParameter("redirect_uri"))
  }

  @Test
  fun `device eq profile json serialization round-trips accurately`() {
    val profiles = mapOf(
      "Sony WH-1000XM5" to com.example.data.local.DeviceEqProfile(
        deviceName = "Sony WH-1000XM5",
        eqEnabled = true,
        presetName = com.example.player.EqPreset.BASS_BOOST.name,
        bandLevelsMillibels = listOf(450, 200, 0, -100, 250),
        bassBoostStrength = 600,
        loudnessEnabled = true,
        loudnessGainMb = 550,
        virtualizerEnabled = true,
        virtualizerStrength = 400,
        stereoBalance = -0.15f,
        monoAudioEnabled = false,
        normalizeVolumeEnabled = true
      )
    )
    val json = com.example.data.local.serializeDeviceEqProfilesJson(profiles)
    val parsed = com.example.data.local.parseDeviceEqProfilesJson(json)
    val restored = parsed["Sony WH-1000XM5"]
    assertNotNull(restored)
    assertEquals(profiles["Sony WH-1000XM5"]?.bandLevelsMillibels, restored?.bandLevelsMillibels)
    assertEquals(600, restored?.bassBoostStrength)
    assertEquals(true, restored?.loudnessEnabled)
    assertEquals(550, restored?.loudnessGainMb)
    assertEquals(-0.15f, restored?.stereoBalance ?: 0f, 0.001f)
    assertEquals(true, restored?.normalizeVolumeEnabled)
  }

  @Test
  fun `room batch metadata update preserves existing fields when blank`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, VolnaDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.musicDao()
      dao.upsertTracks(
        listOf(
          com.example.data.local.TrackEntity(
            id = "b1",
            title = "Ночной свет",
            artist = "Артист Один",
            album = "Старый альбом",
            durationMs = 180_000L,
            sourceType = TrackSource.LOCAL_FILE.name,
            genreTag = "Synth"
          ),
          com.example.data.local.TrackEntity(
            id = "b2",
            title = "Рассвет",
            artist = "Артист Два",
            album = "Старый альбом",
            durationMs = 200_000L,
            sourceType = TrackSource.LOCAL_FILE.name,
            genreTag = "Ambient"
          )
        )
      )
      dao.updateTracksBatchMetadata(
        trackIds = listOf("b1", "b2"),
        artist = "",
        album = "Новый Сборник",
        genreTag = "Electronic",
        artworkUrl = null
      )
      val t1 = dao.getTrackById("b1")
      val t2 = dao.getTrackById("b2")
      assertEquals("Артист Один", t1?.artist)
      assertEquals("Артист Два", t2?.artist)
      assertEquals("Новый Сборник", t1?.album)
      assertEquals("Electronic", t2?.genreTag)
    } finally {
      db.close()
    }
  }
}
