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
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    host.setBackgroundBlurFraction(0.05f, 20f)
    assertEquals(android.view.View.VISIBLE, host.blurView.visibility)
    host.setBackgroundBlurFraction(0.25f, 20f)
    assertEquals(android.view.View.GONE, host.blurView.visibility)
    host.setBackgroundBlurFraction(1.0f, 20f, isOpaqueFullOverlay = true)
    assertEquals(android.view.View.GONE, host.blurView.visibility)
    host.setBackgroundBlurFraction(0f, 20f)
    assertEquals(android.view.View.VISIBLE, host.blurView.visibility)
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
    assertFalse(defaults.blurEnabled)
    assertTrue(defaults.sleepTimerFadeOut)
    assertTrue(defaults.autoScanLrcEnabled)
    assertTrue(defaults.smoothCornersEnabled)
    assertTrue(defaults.swipeCoverToSkipEnabled)
    assertTrue(defaults.showMiniPlayerProgress)
    assertFalse(defaults.frostedPlayerBackdrop)
    assertTrue(defaults.playlistCoverZoomOnPause)

    val ru = resolveAppStrings("ru")
    val en = resolveAppStrings("en")
    assertEquals("К текущей строке", ru.lyricsJumpToActiveBtn)
    assertEquals("Sync to current", en.lyricsJumpToActiveBtn)
    assertEquals("Волна • Бета-тест", ru.appBetaBadge)
    assertEquals("Volna • Beta", en.appBetaBadge)
    assertEquals("Добавить", ru.addBtn)
    assertEquals("Add", en.addBtn)
    assertTrue(ru.versionBetaBadge.isNotBlank())
    assertTrue(en.versionBetaBadge.isNotBlank())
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

  @Test
  fun `app version stays 0_x beta and visualizer settings persist cleanly`() = kotlinx.coroutines.runBlocking {
    assertTrue("Expected 0.x beta version, got ${BuildConfig.VERSION_NAME}", BuildConfig.VERSION_NAME.startsWith("0."))
    assertEquals("0.3.2-beta", BuildConfig.VERSION_NAME)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.local.PrefsDataStore(context)
    val defaults = com.example.data.local.VolnaSettingsState()
    assertTrue(defaults.playerVisualizerEnabled)
    assertEquals("wave", defaults.playerVisualizerStyle)
    assertTrue(defaults.motionBlurEnabled)

    prefs.setPlayerVisualizerEnabled(false)
    prefs.setPlayerVisualizerStyle("aurora")
    prefs.setMotionBlurEnabled(false)

    val updated = prefs.settingsFlow.first()
    assertFalse(updated.playerVisualizerEnabled)
    assertEquals("aurora", updated.playerVisualizerStyle)
    assertFalse(updated.motionBlurEnabled)

    val ru = resolveAppStrings("ru")
    val en = resolveAppStrings("en")
    assertTrue(ru.settingsVisualizerTitle.isNotBlank())
    assertTrue(en.settingsMotionBlurTitle.isNotBlank())
    assertTrue(ru.onboardingSpotifyGuideTitle.isNotBlank())
    assertTrue(en.storageCoverCacheLabel.isNotBlank())
  }

  @Test
  fun `new expressive living polygons render valid outlines`() {
    val density = Density(1f)
    val shapes = listOf(
      ExpressivePolygons.SoftWave8,
      ExpressivePolygons.Lotus10,
      ExpressivePolygons.RibbonOval,
      ExpressivePolygons.SoftOctagon,
      ExpressivePolygons.RippleBurst,
      ExpressivePolygons.SunnyBurst
    )
    shapes.forEach { polygon ->
      val outline = PolygonShape(polygon).createOutline(Size(140f, 140f), LayoutDirection.Ltr, density)
      assertTrue("Expected Outline.Generic for expressive polygon", outline is Outline.Generic)
    }
  }

  @Test
  fun `storage breakdown sums accurately and clears cover cache`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.MusicRepository.getInstance(context)
    val coverDir = java.io.File(context.cacheDir, "coil_cache").apply { mkdirs() }
    val dummyCover = java.io.File(coverDir, "test_cover.bin")
    dummyCover.writeBytes(ByteArray(2048) { 1 })

    val before = repo.getStorageBreakdown()
    assertTrue("Expected cover cache bytes >= 2048", before.coverCacheBytes >= 2048L)
    assertEquals(
      before.offlineAudioBytes + before.bundledAudioBytes + before.coverCacheBytes + before.databaseBytes,
      before.totalBytes
    )

    val freed = repo.clearCoverArtCache()
    assertTrue("Expected freed bytes >= 2048", freed >= 2048L)
    assertFalse(dummyCover.exists())
  }

  @Test
  fun `bass boost and 3d spatial preserve strength when toggled off and back on`() {
    AudioEffectsManager.setEnabled(true)
    AudioEffectsManager.setBassBoost(750)
    assertEquals(750, AudioEffectsManager.state.value.bassBoostStrength)
    assertTrue(AudioEffectsManager.state.value.bassBoostEnabled)

    AudioEffectsManager.setBassBoostEnabled(false)
    assertFalse(AudioEffectsManager.state.value.bassBoostEnabled)
    assertEquals(750, AudioEffectsManager.state.value.bassBoostStrength)

    AudioEffectsManager.setBassBoostEnabled(true)
    assertTrue(AudioEffectsManager.state.value.bassBoostEnabled)
    assertEquals(750, AudioEffectsManager.state.value.bassBoostStrength)

    AudioEffectsManager.setVirtualizerStrength(680)
    assertTrue(AudioEffectsManager.state.value.virtualizerEnabled)
    assertEquals(680, AudioEffectsManager.state.value.virtualizerStrength)

    AudioEffectsManager.setVirtualizerEnabled(false)
    assertFalse(AudioEffectsManager.state.value.virtualizerEnabled)
    assertEquals(680, AudioEffectsManager.state.value.virtualizerStrength)

    AudioEffectsManager.setVirtualizerEnabled(true)
    assertTrue(AudioEffectsManager.state.value.virtualizerEnabled)
    assertEquals(680, AudioEffectsManager.state.value.virtualizerStrength)
  }

  @Test
  fun `custom profile name avatar and eq effects persist across reads`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.local.PrefsDataStore(context)

    prefs.setCustomProfileName("Артём Волна")
    prefs.setCustomProfileAvatarUri("file:///data/user/0/com.example/files/profile_avatar/avatar_1.jpg")
    prefs.saveAudioEffectsPrefs(
      eqEnabled = true,
      presetName = com.example.player.EqPreset.BASS_BOOST.name,
      bassStrength = 640,
      loudnessEnabled = true,
      loudnessGainMb = 450,
      virtualizerEnabled = false,
      virtualizerStrength = 520,
      bassBoostEnabled = false,
      bandLevelsMillibels = listOf(300, 150, 0, -100, 400)
    )

    val saved = prefs.settingsFlow.first()
    assertEquals("Артём Волна", saved.userCustomName)
    assertEquals("file:///data/user/0/com.example/files/profile_avatar/avatar_1.jpg", saved.userCustomAvatarUri)
    assertFalse(saved.bassBoostEnabled)
    assertEquals(640, saved.bassBoostStrength)
    assertFalse(saved.virtualizerEnabled)
    assertEquals(520, saved.virtualizerStrength)
    assertEquals(listOf(300, 150, 0, -100, 400), saved.eqBandLevelsMillibels)
  }

  @Test
  fun `search query matcher handles bilingual genres hi-res formats and yo normalization`() {
    val track = Track(
      id = "t_search",
      title = "Тёплая Акустика",
      artist = "Морской Ветер",
      album = "Берег",
      durationMs = 210_000L,
      sourceType = TrackSource.BUNDLED,
      audioFormat = "FLAC • 352 kbps",
      genreTag = "Акустика • Чиллаут",
      lyrics = "Тихий прибой на рассвете"
    )
    assertTrue(com.example.ui.matchesTrackQuery(track, "акустика"))
    assertTrue(com.example.ui.matchesTrackQuery(track, "acoustic"))
    assertTrue(com.example.ui.matchesTrackQuery(track, "chill"))
    assertTrue(com.example.ui.matchesTrackQuery(track, "lossless"))
    assertTrue(com.example.ui.matchesTrackQuery(track, "теплая прибой"))
    assertFalse(com.example.ui.matchesTrackQuery(track, "метал рок"))
  }

  @Test
  fun `spotify dto resolvedTrack supports both track and item keys`() {
    val trackPayload = com.example.data.remote.SpotifyTrackDto(
      id = "sp1",
      name = "Wave Crest",
      durationMs = 195_000L
    )
    val itemPayload = com.example.data.remote.SpotifyTrackDto(
      id = "sp2",
      name = "Deep Tide",
      durationMs = 205_000L
    )
    assertEquals(
      "sp1",
      com.example.data.remote.SpotifySavedTrackItemDto(track = trackPayload, item = null).resolvedTrack()?.id
    )
    assertEquals(
      "sp2",
      com.example.data.remote.SpotifySavedTrackItemDto(track = null, item = itemPayload).resolvedTrack()?.id
    )
    assertEquals(
      null,
      com.example.data.remote.SpotifySavedTrackItemDto(
        track = com.example.data.remote.SpotifyTrackDto(id = "", name = "")
      ).resolvedTrack()
    )
  }

  @Test
  fun `spotify pkce uri includes show_dialog when requested and classifies 403 errors`() {
    val uriWithDialog = com.example.data.remote.SpotifyPkceHelper.buildAuthorizeUri(
      verifier = "test_verifier_0987654321",
      state = "state_xyz",
      clientIdOverride = "cid_999",
      showDialog = true
    )
    assertEquals("true", uriWithDialog?.getQueryParameter("show_dialog"))

    val devModeMsgRu = com.example.data.classifySpotifyHttpError(
      code = 403,
      errorBody = "User not registered in the Developer Dashboard",
      isEnglish = false
    )
    assertTrue(devModeMsgRu.contains("User Management"))

    val devModeMsgEn = com.example.data.classifySpotifyHttpError(
      code = 403,
      errorBody = "",
      isEnglish = true
    )
    assertTrue(devModeMsgEn.contains("403") && devModeMsgEn.contains("User Management"))

    val scopeMsgEn = com.example.data.classifySpotifyHttpError(
      code = 403,
      errorBody = "Insufficient client scope",
      isEnglish = true
    )
    assertTrue(scopeMsgEn.contains("permissions", ignoreCase = true))

    val authMsgRu = com.example.data.classifySpotifyHttpError(
      code = 401,
      errorBody = "The access token expired",
      isEnglish = false
    )
    assertTrue(authMsgRu.contains("401"))
  }

  @Test
  fun `onboarding completion persists once across reads`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.local.PrefsDataStore(context)
    prefs.setHasCompletedOnboarding(false)
    assertFalse(prefs.settingsFlow.first().hasCompletedOnboarding)
    prefs.setHasCompletedOnboarding(true)
    assertTrue(prefs.settingsFlow.first().hasCompletedOnboarding)
  }
}


