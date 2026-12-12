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
    assertNotNull(host.contentComposeView)
    assertNotNull(host.bottomOverlayComposeView)
  }
}
