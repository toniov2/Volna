package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import com.example.player.EqPreset
import java.util.Locale

@Immutable
interface AppStrings {
    val isEnglish: Boolean
    val appName: String
    val navHome: String
    val navSearch: String
    val navLibrary: String
    val greetingMorning: String
    val greetingDay: String
    val greetingEvening: String
    val greetingNight: String
    val heroMixTitle: String
    val heroMixSubtitle: String
    val dailyMixTitle: String
    val dailyMixSubtitle: String
    val filterAll: String
    val filterOffline: String
    val filterLocal: String
    val filterSpotify: String
    val statusOfflineActive: String
    val statusSpotifyConnectedPrefix: String
    val statusLocalReady: String
    val actionMix: String
    val actionFiles: String
    val actionFolder: String
    val actionEqualizerShort: String
    val actionOffline: String
    val actionPlaylist: String
    val sectionQuickMixes: String
    val sectionMostPlayed: String
    val sectionRecent: String
    val sectionPlaylistsForYou: String
    val sectionAllMusic: String
    val sectionDownloaded: String
    val sectionLocalFiles: String
    val sectionSpotifyCatalog: String
    val smartMixLossless: String
    val smartMixTopPlayed: String
    val likedTitle: String
    val likedFullTitle: String
    val tracksCountSuffix: String
    val playsCountSuffix: String
    val emptyCategoryTitle: String
    val emptyCategorySubtitle: String

    // Search
    val searchHint: String
    val searchClear: String
    val searchGenres: String
    val searchLocalReady: String
    val searchCollection: String
    val searchFoundPrefix: String
    val searchNothingTitle: String
    val searchNothingConnected: String
    val searchNothingOffline: String

    // Library
    val libraryTitle: String
    val libraryFormatsSubtitle: String
    val tabPlaylists: String
    val tabTracks: String
    val tabLiked: String
    val tabDownloaded: String
    val emptyPlaylistsTitle: String
    val emptyPlaylistsSubtitle: String
    val emptyTracksTitle: String
    val emptyTracksSubtitle: String
    val emptyLikedTitle: String
    val emptyLikedSubtitle: String
    val emptyDownloadedTitle: String
    val emptyDownloadedSubtitle: String
    val playlistLocal: String
    val deletePlaylist: String
    val removeFromPlaylistMenu: String
    val newPlaylist: String
    val playlistNameLabel: String
    val playlistDescLabel: String
    val createBtn: String
    val cancelBtn: String
    val listenBtn: String
    val downloadPlaylistCd: String
    val playlistEmptyHint: String
    val addToPlaylistTitle: String

    // Track Row & Action/Share Sheet
    val playNextMenu: String
    val addToQueueMenu: String
    val addToPlaylistMenu: String
    val trackInfoMenu: String
    val shareMenu: String
    val deleteTrackMenu: String
    val shareChooserTitle: String
    val sheetPlayBtn: String
    val sheetPlaylistBtn: String
    val sheetOptionsBtn: String
    val sheetInfoBtn: String
    val sheetOfflineDownloadBtn: String
    val sheetOfflineSavedBtn: String
    val badgeOffline: String
    val badgeFile: String
    val badgeSpotifyOffline: String
    val likeCd: String
    val downloadCd: String
    val availableOfflineCd: String
    val trackActionsCd: String

    // Player
    val nowPlayingHeader: String
    val collapsePlayerCd: String
    val queueTitle: String
    val queueEmpty: String
    val queueClearBtn: String
    val queueShuffleBtn: String
    val queueSavePlaylistBtn: String
    val queueSavedSnackbar: String
    val moveUpCd: String
    val moveDownCd: String
    val removeFromQueueCd: String
    val nextTrackCd: String
    val prevTrackCd: String
    val playCd: String
    val pauseCd: String
    val shuffleCd: String
    val repeatCd: String
    val toolLyrics: String
    val toolEqualizer: String
    val toolTimer: String
    val toolAbLoop: String
    val toolAbSetA: String
    val toolAbSetB: String
    val toolStop: String
    val lyricsUnavailable: String
    val lyricsTapHint: String
    val lyricsEditBtn: String
    val lyricsEditTitle: String
    val lyricsEditHint: String
    val lyricsSaveBtn: String
    val sleepTimerTitle: String
    val sleepPauseInPrefix: String
    val minutesUnit: String
    val minUnitShort: String
    val disableTimer: String
    val trackInfoArtist: String
    val trackInfoAlbum: String
    val trackInfoFormat: String
    val trackInfoBitrate: String
    val trackInfoSampleRate: String
    val trackInfoDuration: String
    val trackInfoPlays: String
    val trackInfoStatusOffline: String
    val trackInfoStatusOnline: String
    val closeBtn: String

    // Account Sheet (Spotify style)
    val accountMenuTitle: String
    val localAccountName: String
    val localAccountSubtitle: String
    val spotifyConnectedBadge: String
    val menuSettings: String
    val menuSettingsSub: String
    val menuEqualizer: String
    val menuEqualizerSub: String
    val menuSpotifySync: String
    val menuSpotifyConnect: String
    val menuSpotifySyncing: String
    val menuSpotifyDisconnect: String
    val menuOfflineMode: String
    val menuOfflineModeSub: String
    val menuImportFiles: String
    val menuImportFolder: String
    val accountStatsTracks: String
    val accountStatsLiked: String
    val accountStatsOffline: String
    val accountStatsPlays: String
    val accountStatsTime: String
    val accountStatsFormat: String

    // Categorized Settings Screen (Pixel Player style)
    val settingsTitle: String
    val settingsCatMusicTitle: String
    val settingsCatMusicSub: String
    val settingsCatAppearanceTitle: String
    val settingsCatAppearanceSub: String
    val settingsCatPlaybackTitle: String
    val settingsCatPlaybackSub: String
    val settingsCatBehaviorTitle: String
    val settingsCatBehaviorSub: String
    val settingsCatEqTitle: String
    val settingsCatEqSub: String
    val settingsCatStorageTitle: String
    val settingsCatStorageSub: String
    val settingsCatAccountsTitle: String
    val settingsCatAccountsSub: String
    val settingsCatAboutTitle: String
    val settingsCatAboutSub: String

    // Music management settings
    val settingsAutoScanTitle: String
    val settingsAutoScanSub: String
    val settingsScanNowBtn: String
    val settingsScanningNow: String
    val settingsAddFolderBtn: String
    val settingsWatchedFoldersEmpty: String
    val settingsHideShortTitle: String
    val settingsHideShortSub: String
    val settingsMinDurationLabel: String
    val settingsHideDemoTitle: String
    val settingsHideDemoSub: String
    val settingsPurgeDemoBtn: String

    // Behavior & gestures settings
    val settingsMiniGesturesTitle: String
    val settingsMiniGesturesSub: String
    val settingsHapticsTitle: String
    val settingsHapticsSub: String

    // Audio / Appearance / Storage / Spotify details
    val settingsAudioSection: String
    val settingsEqualizerTitle: String
    val settingsEqualizerSub: String
    val settingsBassBoost: String
    val settingsLoudnessTitle: String
    val settingsLoudnessSub: String
    val settingsSpatialTitle: String
    val settingsSpatialSub: String
    val settingsSpatialStrength: String
    val settingsAudioQuality: String
    val settingsCrossfadeTitle: String
    val settingsCrossfadeSub: String
    val crossfadeOff: String
    val settingsDefaultSpeed: String
    val settingsAppearanceSection: String
    val settingsCoverSizeTitle: String
    val settingsCoverSizeSub: String
    val settingsCoverCompact: String
    val settingsCoverMedium: String
    val settingsCoverLarge: String
    val settingsBlurEnabledTitle: String
    val settingsBlurEnabledSub: String
    val settingsBlurIntensity: String
    val settingsAnimationsTitle: String
    val settingsAnimExpressive: String
    val settingsAnimStandard: String
    val settingsAnimMinimal: String
    val settingsThemeTitle: String
    val themeSystem: String
    val themeDark: String
    val themeLight: String
    val settingsDynamicColorTitle: String
    val settingsDynamicColorSub: String
    val settingsLanguageTitle: String
    val langSystem: String
    val langRussian: String
    val langEnglish: String
    val settingsPlaybackStorageSection: String
    val settingsOfflineOnlyTitle: String
    val settingsOfflineOnlySub: String
    val settingsStorageTitle: String
    val settingsStorageSub: String
    val clearCacheBtn: String
    val settingsSpotifySection: String
    val spotifyPkceInfo: String
    val spotifyNoClientIdInfo: String
    val connectSpotifyBtn: String
    val syncNowBtn: String
    val disconnectBtn: String
    val settingsAboutTitle: String
    val settingsAboutSub: String

    // Audio Quality labels
    val qualityAuto: String
    val qualityNormal: String
    val qualityHigh: String
    val qualityLossless: String

    // Bluetooth, L/R Balance, DSP, Library Pro, Bookmarks, Insights, Backup
    val btGrantPermissionHint: String
    val btBatteryLeftShort: String
    val btBatteryRightShort: String
    val btBatteryCaseShort: String
    val stereoBalanceTitle: String
    val stereoBalanceSub: String
    val stereoLeftChannel: String
    val stereoCenterChannel: String
    val stereoRightChannel: String
    val monoAudioTitle: String
    val monoAudioSub: String
    val normalizeVolumeTitle: String
    val normalizeVolumeSub: String
    val skipSilenceTitle: String
    val skipSilenceSub: String
    val audioPitchTitle: String
    val skipStepTitle: String
    val miniLuminousGlowTitle: String
    val miniLuminousGlowSub: String
    val adaptivePaletteTitle: String
    val adaptivePaletteSub: String
    val settingsFrostedPlayerTitle: String
    val settingsFrostedPlayerSub: String
    val autoPlayBtTitle: String
    val autoPlayBtSub: String
    val drivingModeTitle: String
    val drivingModeSub: String
    val drivingModeBadge: String
    val tabAlbums: String
    val tabArtists: String
    val tabFolders: String
    val sortLabel: String
    val sortDateAdded: String
    val sortTitle: String
    val sortArtist: String
    val sortDuration: String
    val sortMostPlayed: String
    val sortHiRes: String
    val filterLibraryHint: String
    val selectedCountSuffix: String
    val batchSelectMode: String
    val batchDone: String
    val batchLike: String
    val batchQueue: String
    val batchDelete: String
    val smartMixRecentAdded: String
    val smartMixForgottenGems: String
    val smartMixNightChill: String
    val editTrackMenu: String
    val editTrackTitle: String
    val editTrackTitleLabel: String
    val editTrackArtistLabel: String
    val editTrackAlbumLabel: String
    val editTrackGenreLabel: String
    val editTrackPickCoverBtn: String
    val shareQuoteMenu: String
    val shareQuoteChooser: String
    val bookmarksTitle: String
    val addBookmarkBtn: String
    val bookmarkEmptyHint: String
    val bookmarkSavedMsg: String
    val bookmarkLabelPrefix: String
    val statsInsightsTitle: String
    val statsOverviewSub: String
    val statsTopArtists: String
    val statsFormatsBreakdown: String
    val statsLosslessShare: String
    val backupSectionTitle: String
    val backupExportBtn: String
    val backupImportBtn: String
    val backupSub: String
    val playlistSearchHint: String
    val playlistEditTitle: String
    val playlistAddTracksBtn: String
    val playlistAddTracksTitle: String
    val playlistEditBtn: String

    // Volna Wrapped (Year-End Recap)
    val wrappedBannerTitle: String
    val wrappedBannerSubtitle: String
    val wrappedOpenBtn: String
    val wrappedHoursListened: String
    val wrappedTracksDiscovered: String
    val wrappedTopArtistLabel: String
    val wrappedTopTracksLabel: String
    val wrappedSoundDnaLabel: String
    val wrappedPeakTimeLabel: String
    val wrappedPersonaTitle: String
    val wrappedPersonaNightOwl: String
    val wrappedPersonaNightOwlDesc: String
    val wrappedPersonaAudiophile: String
    val wrappedPersonaAudiophileDesc: String
    val wrappedPersonaMorningWave: String
    val wrappedPersonaMorningWaveDesc: String
    val wrappedPersonaMeloman: String
    val wrappedPersonaMelomanDesc: String
    val wrappedShareBtn: String
    val wrappedEmptyHint: String

    // Synced Lyrics & Split Screen (Pixel Player + Spotify Landscape)
    val lyricsModeSynced: String
    val lyricsModeStatic: String
    val lyricsImmersiveTitle: String
    val lyricsImmersiveSub: String
    val lyricsImmersiveOn: String
    val lyricsImmersiveOff: String
    val splitPlayerDockCd: String
    val splitPlayerExpandCd: String

    // Extended Pixel Player Settings Categories & Controls
    val settingsCatCapabilitiesTitle: String
    val settingsCatCapabilitiesSub: String
    val settingsExcludedFoldersTitle: String
    val settingsExcludedFoldersSub: String
    val settingsAddHintPlaceholder: String
    val settingsMinTracksAlbumTitle: String
    val settingsMinTracksAlbumSub: String
    val settingsCoverCacheLimitTitle: String
    val settingsCoverCacheLimitSub: String
    val settingsAutoScanLrcTitle: String
    val settingsAutoScanLrcSub: String
    val settingsRescanAllBtn: String
    val settingsRebuildDbBtn: String
    val settingsKeepPlayingTaskTitle: String
    val settingsKeepPlayingTaskSub: String
    val settingsBatteryOptTitle: String
    val settingsBatteryOptSub: String
    val settingsBatteryOptBtn: String
    val settingsPersistShuffleTitle: String
    val settingsPersistShuffleSub: String
    val settingsQueueHistoryTitle: String
    val settingsQueueHistorySub: String
    val settingsResumeBtReconnectTitle: String
    val settingsResumeBtReconnectSub: String
    val settingsSmoothCornersTitle: String
    val settingsSmoothCornersSub: String
    val settingsShowScrollbarTitle: String
    val settingsShowScrollbarSub: String
    val settingsPlayerFileInfoTitle: String
    val settingsPlayerFileInfoSub: String
    val settingsCollageTemplateTitle: String
    val settingsCollageTemplateSub: String
    val settingsAutoSwitchCollageTitle: String
    val settingsAutoSwitchCollageSub: String
    val collageCosmicSwirl: String
    val collageVinylStack: String
    val collageWaveMosaic: String
    val collageBentoGrid: String
    val settingsNavBarStyleTitle: String
    val settingsNavBarStylePill: String
    val settingsNavBarStyleDefault: String
    val settingsNavBarCompactTitle: String
    val settingsNavBarCompactSub: String
    val settingsNavBarRadiusTitle: String
    val settingsDefaultStartTabTitle: String
    val settingsLibraryGridFoldersTitle: String
    val settingsLibraryGridFoldersSub: String
    val settingsBackGestureFoldersTitle: String
    val settingsBackGestureFoldersSub: String
    val settingsTapBgDismissTitle: String
    val settingsTapBgDismissSub: String
    val settingsCapabilitiesOutputs: String
    val settingsCapabilitiesCodecs: String
    val settingsCapabilitiesSpatial: String
    val settingsCapabilitiesHardware: String
    val settingsCapabilitiesSoftware: String
    val settingsCapabilitiesRefreshBtn: String
    val settingsNavTransitionTitle: String
    val settingsNavTransitionSub: String
    val navTransitionFade: String
    val navTransitionSlide: String
    val navTransitionScale: String
    val settingsCoverStyleTitle: String
    val settingsCoverStyleSub: String
    val coverStyleRounded: String
    val coverStyleVinyl: String
    val coverStyleCircle: String
    val coverStyleSquircle: String
    val settingsLyricsFontTitle: String
    val settingsLyricsFontSmall: String
    val settingsLyricsFontNormal: String
    val settingsLyricsFontLarge: String
    val settingsLyricsCenteredTitle: String
    val settingsLyricsCenteredSub: String
    val settingsMiniProgressTitle: String
    val settingsMiniProgressSub: String
    val settingsKeepScreenOnTitle: String
    val settingsKeepScreenOnSub: String
    val settingsDefaultSpeedTitle: String
    val settingsShakeToSkipTitle: String
    val settingsShakeToSkipSub: String
    val settingsSwipeCoverSkipTitle: String
    val settingsSwipeCoverSkipSub: String
    val settingsClearHistoryTitle: String
    val settingsClearHistorySub: String
    val settingsClearHistoryBtn: String
    val settingsResetDspBtn: String
    val settingsResetDspSub: String
    val lyricsJumpToActiveBtn: String
    val settingsAccentPaletteTitle: String
    val settingsAccentPaletteSub: String
    val paletteDynamic: String
    val paletteOcean: String
    val paletteEmerald: String
    val paletteSunset: String
    val paletteViolet: String
    val settingsGlassOpacityTitle: String
    val settingsGlassOpacitySub: String
    val settingsWidgetAppearanceTitle: String
    val settingsWidgetAppearanceSub: String
    val widgetMatchApp: String
    val widgetObsidian: String
    val widgetOcean: String
    val widgetEmerald: String
    val widgetFrost: String
    val settingsWidgetOpacityLabel: String
    val settingsCrossfadeCurveTitle: String
    val crossfadeCurveSCurve: String
    val crossfadeCurveLinear: String
    val crossfadeCurveLog: String
    val sleepTimerFadeOutTitle: String
    val sleepTimerFadeOutSub: String
    val eqDeviceProfilesTitle: String
    val eqSaveForDeviceBtn: String
    val eqProfileSavedBadge: String
    val eqDeleteProfileCd: String
    val batchEditTagsTitle: String
    val batchEditTagsSub: String
    val batchEditApplyBtn: String
    val batchEditKeepHint: String
    val versionDialogTitle: String
    val versionBuildLabel: String
    val versionEngineLabel: String
    val versionOkBtn: String
    val wrappedDismissCd: String
    val abLoopSetABtn: String
    val abLoopSetBBtn: String
    val abLoopActiveBtn: String
    val abLoopClearCd: String
    val appBetaBadge: String
    val onboardingTitle: String
    val onboardingSubtitle: String
    val onboardingLocalTitle: String
    val onboardingLocalSub: String
    val onboardingSpotifyTitle: String
    val onboardingSpotifySub: String
    val onboardingClientIdLabel: String
    val onboardingClientIdHint: String
    val onboardingRedirectHint: String
    val onboardingSaveIdBtn: String
    val onboardingClearIdBtn: String
    val onboardingSkipBtn: String
    val onboardingStartBtn: String
    val settingsCustomClientIdTitle: String
    val settingsCustomClientIdSub: String
    val settingsOpenWelcomeBtn: String
    val settingsOpenWelcomeSub: String
    val settingsSecScanning: String
    val settingsSecFilters: String
    val settingsSecTheme: String
    val settingsSecNavigation: String
    val settingsSecCollage: String
    val settingsSecGlassLyrics: String
    val settingsSecPlaybackAudio: String
    val settingsSecPlaybackQueue: String
    val settingsSecPlaybackDsp: String
    val settingsSecBehaviorControls: String
    val wrappedPillTitle: String
    val dailyMixShuffleCd: String
    val addBtn: String
    val versionBetaBadge: String
    val settingsPlaylistCoverZoomTitle: String
    val settingsPlaylistCoverZoomSub: String
    val spotifyEnterClientIdTitle: String
    val spotifySaveAndConnectBtn: String
    val capabilitiesDacLabel: String
    val capabilitiesLowLatencyLabel: String
    val storageStatusLabel: String
    val aboutEngineTitle: String
    val aboutChannelLabel: String
    val aboutFormatsTitle: String
    val settingsScanDeviceBtn: String
    val lyricsFindOnlineBtn: String
    val lyricsSearchingOnline: String
    val lyricsOnlineNotFound: String
    val lyricsOnlineFound: String
    val btSheetDeviceTitle: String
    val btSheetCodecLabel: String
    val btSheetBatteryTitle: String
    val btSheetProfileCardTitle: String
    val btSheetNoProfileHint: String
    val btSheetOpenEqBtn: String
    val btSheetOpenSettingsBtn: String
    val btSheetRefreshBtn: String

    // Confirmations & Bottom Toast Notifications
    val confirmDeleteBtn: String
    val confirmClearBtn: String
    val confirmResetBtn: String
    val confirmRemoveBtn: String
    val deleteTrackConfirmTitle: String
    val deleteTrackConfirmMsg: String
    val deleteBatchConfirmTitle: String
    val deleteBatchConfirmMsg: String
    val deletePlaylistConfirmTitle: String
    val deletePlaylistConfirmMsg: String
    val clearQueueConfirmTitle: String
    val clearQueueConfirmMsg: String
    val clearCacheConfirmTitle: String
    val clearCacheConfirmMsg: String
    val clearHistoryConfirmTitle: String
    val clearHistoryConfirmMsg: String
    val resetDspConfirmTitle: String
    val resetDspConfirmMsg: String
    val purgeDemoConfirmTitle: String
    val purgeDemoConfirmMsg: String
    val removeFolderConfirmTitle: String
    val removeFolderConfirmMsg: String
    val deleteEqProfileConfirmTitle: String
    val deleteEqProfileConfirmMsg: String
    val toastEqChanged: String
    val toastSettingUpdated: String
    val toastThemeUpdated: String
    val toastProfileRemoved: String
    val toastFolderRemoved: String
    val toastQueueCleared: String
    val undoBtn: String
    val swipeQueueNextLabel: String
    val swipeFavoriteLabel: String

    // Visualizers, Motion Blur, Storage Breakdown, Onboarding Capabilities & Spotify Guide
    val settingsVisualizerTitle: String
    val settingsVisualizerSub: String
    val settingsVisualizerStyleTitle: String
    val vizStyleWave: String
    val vizStyleBars: String
    val vizStyleAurora: String
    val settingsMotionBlurTitle: String
    val settingsMotionBlurSub: String
    val storageTotalUsedLabel: String
    val storageOfflineAudioLabel: String
    val storageBundledAudioLabel: String
    val storageCoverCacheLabel: String
    val storageDatabaseLabel: String
    val storageClearCoversBtn: String
    val storageClearCoversConfirmTitle: String
    val storageClearCoversConfirmMsg: String
    val storageTracksCountLabel: String
    val aboutInteractiveShapesHint: String
    val aboutArchitectureTitle: String
    val onboardingCapabilitiesTitle: String
    val onboardingCap1Title: String
    val onboardingCap1Sub: String
    val onboardingCap2Title: String
    val onboardingCap2Sub: String
    val onboardingLimitationsTitle: String
    val onboardingLim1Text: String
    val onboardingLim2Text: String
    val onboardingSpotifyGuideTitle: String
    val onboardingSpotifyStep1: String
    val onboardingSpotifyStep2: String
    val onboardingSpotifyStep3: String
    val onboardingCopyRedirectBtn: String
    val onboardingCopiedToast: String
    val onboardingNextBtn: String
    val onboardingBackBtn: String
    val onboardingPageWelcomeLabel: String
    val onboardingPageLocalLabel: String
    val onboardingPageSpotifyLabel: String
    val onboardingPageReadyLabel: String
    val profileEditBtn: String
    val profileEditTitle: String
    val profileNameLabel: String
    val profileNameHint: String
    val profilePickPhotoBtn: String
    val profileRemovePhotoBtn: String
    val profileSaveBtn: String
    val profileSavedToast: String
    val filterResetBtn: String
    val onboardingAudioPermTitle: String
    val onboardingAudioPermGranted: String
    val onboardingAudioPermBtn: String
    val onboardingSpotifyDevHint: String

    fun wrappedMonthName(monthOneBased: Int): String = if (isEnglish) {
        when (monthOneBased) {
            1 -> "January"; 2 -> "February"; 3 -> "March"; 4 -> "April"
            5 -> "May"; 6 -> "June"; 7 -> "July"; 8 -> "August"
            9 -> "September"; 10 -> "October"; 11 -> "November"; else -> "December"
        }
    } else {
        when (monthOneBased) {
            1 -> "Январь"; 2 -> "Февраль"; 3 -> "Март"; 4 -> "Апрель"
            5 -> "Май"; 6 -> "Июнь"; 7 -> "Июль"; 8 -> "Август"
            9 -> "Сентябрь"; 10 -> "Октябрь"; 11 -> "Ноябрь"; else -> "Декабрь"
        }
    }

    fun eqPresetName(preset: EqPreset): String = if (isEnglish) {
        when (preset) {
            EqPreset.NORMAL -> "Normal"
            EqPreset.BASS_BOOST -> "Bass Boost"
            EqPreset.DEEP_SUB -> "Deep Sub"
            EqPreset.SPATIAL_3D -> "3D Stage"
            EqPreset.ELECTRONIC -> "Electronic"
            EqPreset.VOCAL -> "Vocal"
            EqPreset.ROCK -> "Rock"
            EqPreset.NIGHT -> "Night"
        }
    } else {
        preset.title
    }
}

object RussianStrings : AppStrings {
    override val isEnglish: Boolean = false
    override val appName: String = "Волна"
    override val navHome: String = "Главная"
    override val navSearch: String = "Поиск"
    override val navLibrary: String = "Медиатека"
    override val greetingMorning: String = "Доброе утро"
    override val greetingDay: String = "Добрый день"
    override val greetingEvening: String = "Добрый вечер"
    override val greetingNight: String = "Доброй ночи"
    override val heroMixTitle: String = "Ваш\nмикс"
    override val heroMixSubtitle: String = "Подборка дня для вас"
    override val dailyMixTitle: String = "DAILY MIX"
    override val dailyMixSubtitle: String = "На основе истории"
    override val filterAll: String = "Всё"
    override val filterOffline: String = "Офлайн"
    override val filterLocal: String = "Локальные"
    override val filterSpotify: String = "Spotify"
    override val statusOfflineActive: String = "Только офлайн"
    override val statusSpotifyConnectedPrefix: String = "Spotify • "
    override val statusLocalReady: String = "Офлайн • FLAC, MP3, WAV"
    override val actionMix: String = "Микс"
    override val actionFiles: String = "Файлы"
    override val actionFolder: String = "Папка"
    override val actionEqualizerShort: String = "Звук"
    override val actionOffline: String = "Офлайн"
    override val actionPlaylist: String = "Плейлист"
    override val sectionQuickMixes: String = "Быстрые миксы"
    override val sectionMostPlayed: String = "Часто слушаете"
    override val sectionRecent: String = "Недавно слушали"
    override val sectionPlaylistsForYou: String = "Плейлисты для вас"
    override val sectionAllMusic: String = "Вся музыка"
    override val sectionDownloaded: String = "Скачано на устройство"
    override val sectionLocalFiles: String = "Локальные файлы"
    override val sectionSpotifyCatalog: String = "Каталог Spotify"
    override val smartMixLossless: String = "Hi-Res и Lossless"
    override val smartMixTopPlayed: String = "Топ повторов"
    override val likedTitle: String = "Любимые"
    override val likedFullTitle: String = "Любимые треки"
    override val tracksCountSuffix: String = "треков"
    override val playsCountSuffix: String = "прослуш."
    override val emptyCategoryTitle: String = "В этой категории пока пусто"
    override val emptyCategorySubtitle: String = "Импортируйте FLAC/MP3/OGG файлы с устройства или подключите Spotify."
    override val searchHint: String = "Треки, артисты, форматы"
    override val searchClear: String = "Очистить поиск"
    override val searchGenres: String = "Настроения и жанры"
    override val searchLocalReady: String = "Доступно локально и в кэше"
    override val searchCollection: String = "Треки в коллекции"
    override val searchFoundPrefix: String = "Найдено:"
    override val searchNothingTitle: String = "Ничего не найдено по запросу"
    override val searchNothingConnected: String = "Попробуйте изменить запрос или фильтр источника."
    override val searchNothingOffline: String = "Подключите Spotify для глобального поиска или выберите жанр выше."
    override val libraryTitle: String = "Медиатека"
    override val libraryFormatsSubtitle: String = "Поддержка FLAC, MP3, OGG, OPUS, WAV, M4A, AAC"
    override val tabPlaylists: String = "Плейлисты"
    override val tabTracks: String = "Треки"
    override val tabLiked: String = "Любимые"
    override val tabDownloaded: String = "Скачанные"
    override val emptyPlaylistsTitle: String = "Пока нет плейлистов"
    override val emptyPlaylistsSubtitle: String = "Создайте свой плейлист или подключите Spotify."
    override val emptyTracksTitle: String = "Треки не найдены"
    override val emptyTracksSubtitle: String = "Выберите FLAC/MP3/OGG/WAV файлы или папку с музыкой."
    override val emptyLikedTitle: String = "Нет любимых треков"
    override val emptyLikedSubtitle: String = "Нажмите на сердце у любого трека, чтобы сохранить его здесь."
    override val emptyDownloadedTitle: String = "Нет скачанных треков"
    override val emptyDownloadedSubtitle: String = "Нажмите на значок загрузки рядом с треком или выберите папку."
    override val playlistLocal: String = "Локальный"
    override val deletePlaylist: String = "Удалить плейлист"
    override val removeFromPlaylistMenu: String = "Убрать из плейлиста"
    override val newPlaylist: String = "Новый плейлист"
    override val playlistNameLabel: String = "Название"
    override val playlistDescLabel: String = "Описание (необязательно)"
    override val createBtn: String = "Создать"
    override val cancelBtn: String = "Отмена"
    override val listenBtn: String = "Слушать"
    override val downloadPlaylistCd: String = "Скачать весь плейлист"
    override val playlistEmptyHint: String = "Плейлист пуст. Добавьте треки через меню ⋮ на любом треке."
    override val addToPlaylistTitle: String = "Добавить в плейлист"
    override val playNextMenu: String = "Следующий"
    override val addToQueueMenu: String = "Добавить в очередь"
    override val addToPlaylistMenu: String = "Плейлист"
    override val trackInfoMenu: String = "Инфо"
    override val shareMenu: String = "Поделиться"
    override val deleteTrackMenu: String = "Удалить"
    override val shareChooserTitle: String = "Поделиться треком"
    override val sheetPlayBtn: String = "Воспроизвести"
    override val sheetPlaylistBtn: String = "Плейлист"
    override val sheetOptionsBtn: String = "ЭКВАЛАЙЗЕР"
    override val sheetInfoBtn: String = "ИНФО"
    override val sheetOfflineDownloadBtn: String = "Сохранить офлайн"
    override val sheetOfflineSavedBtn: String = "Доступно офлайн • Убрать"
    override val badgeOffline: String = "Офлайн"
    override val badgeFile: String = "Файл"
    override val badgeSpotifyOffline: String = "Spotify • Офлайн"
    override val likeCd: String = "Нравится"
    override val downloadCd: String = "Скачать офлайн"
    override val availableOfflineCd: String = "Доступно офлайн"
    override val trackActionsCd: String = "Действия с треком"
    override val nowPlayingHeader: String = "Сейчас играет"
    override val collapsePlayerCd: String = "Свернуть плеер"
    override val queueTitle: String = "Очередь воспроизведения"
    override val queueEmpty: String = "Очередь пуста"
    override val queueClearBtn: String = "Очистить"
    override val queueShuffleBtn: String = "Перемешать"
    override val queueSavePlaylistBtn: String = "Сохранить в плейлист"
    override val queueSavedSnackbar: String = "Очередь сохранена как новый плейлист"
    override val moveUpCd: String = "Выше"
    override val moveDownCd: String = "Ниже"
    override val removeFromQueueCd: String = "Убрать из очереди"
    override val nextTrackCd: String = "Следующий трек"
    override val prevTrackCd: String = "Предыдущий трек"
    override val playCd: String = "Воспроизвести"
    override val pauseCd: String = "Пауза"
    override val shuffleCd: String = "Перемешать"
    override val repeatCd: String = "Повтор"
    override val toolLyrics: String = "Текст"
    override val toolEqualizer: String = "Звук"
    override val toolTimer: String = "Таймер"
    override val toolAbLoop: String = "Повтор A-B"
    override val toolAbSetA: String = "Точка A"
    override val toolAbSetB: String = "Петля A-B"
    override val toolStop: String = "Стоп"
    override val lyricsUnavailable: String = "Текст песни пока не добавлен.\nНажмите «Редактировать», чтобы вставить текст или LRC."
    override val lyricsTapHint: String = "Нажмите на строку для перемотки"
    override val lyricsEditBtn: String = "Редактировать"
    override val lyricsEditTitle: String = "Текст песни / LRC"
    override val lyricsEditHint: String = "Поддерживаются таймкоды [мм:сс] или обычный текст"
    override val lyricsSaveBtn: String = "Сохранить"
    override val sleepTimerTitle: String = "Таймер сна"
    override val sleepPauseInPrefix: String = "Пауза через"
    override val minutesUnit: String = "минут"
    override val minUnitShort: String = "мин"
    override val disableTimer: String = "Отключить таймер"
    override val trackInfoArtist: String = "Исполнитель"
    override val trackInfoAlbum: String = "Альбом"
    override val trackInfoFormat: String = "Формат"
    override val trackInfoBitrate: String = "Битрейт"
    override val trackInfoSampleRate: String = "Частота"
    override val trackInfoDuration: String = "Длительность"
    override val trackInfoPlays: String = "Прослушиваний"
    override val trackInfoStatusOffline: String = "Статус: Доступен офлайн"
    override val trackInfoStatusOnline: String = "Статус: Онлайн-поток"
    override val closeBtn: String = "Закрыть"
    override val accountMenuTitle: String = "Профиль"
    override val localAccountName: String = "Слушатель Волны"
    override val localAccountSubtitle: String = "Локальная медиатека • Офлайн готов"
    override val spotifyConnectedBadge: String = "Spotify подключён"
    override val menuSettings: String = "Настройки"
    override val menuSettingsSub: String = "Папки, фильтры, внешний вид, эквалайзер, жесты"
    override val menuEqualizer: String = "Эквалайзер, 3D и бас"
    override val menuEqualizerSub: String = "5 полос, Bass Boost, Loudness и объёмный звук"
    override val menuSpotifySync: String = "Синхронизировать Spotify"
    override val menuSpotifyConnect: String = "Подключить аккаунт Spotify"
    override val menuSpotifySyncing: String = "Синхронизация..."
    override val menuSpotifyDisconnect: String = "Выйти из Spotify"
    override val menuOfflineMode: String = "Режим «Только офлайн»"
    override val menuOfflineModeSub: String = "Скрывать и не запускать онлайн-потоки"
    override val menuImportFiles: String = "Импортировать аудиофайлы"
    override val menuImportFolder: String = "Сканировать папку с музыкой"
    override val accountStatsTracks: String = "Треки"
    override val accountStatsLiked: String = "Любимые"
    override val accountStatsOffline: String = "Офлайн"
    override val accountStatsPlays: String = "Запусков"
    override val accountStatsTime: String = "Прослушано"
    override val accountStatsFormat: String = "Топ формат"
    override val settingsTitle: String = "Настройки"
    override val settingsCatMusicTitle: String = "Управление музыкой"
    override val settingsCatMusicSub: String = "Автосканирование папок, фильтр коротких звуков и демо-треки"
    override val settingsCatAppearanceTitle: String = "Внешний вид"
    override val settingsCatAppearanceSub: String = "Темы, цвета Material You, размер обложки, блюр и язык"
    override val settingsCatPlaybackTitle: String = "Воспроизведение"
    override val settingsCatPlaybackSub: String = "Качество аудио, кроссфейд, скорость и режим офлайн"
    override val settingsCatBehaviorTitle: String = "Поведение"
    override val settingsCatBehaviorSub: String = "Жесты мини-плеера и тактильный отклик"
    override val settingsCatEqTitle: String = "Эквалайзер"
    override val settingsCatEqSub: String = "Настройка частот, усиление басов, громкости и 3D-звук"
    override val settingsCatStorageTitle: String = "Хранилище и кэш"
    override val settingsCatStorageSub: String = "Управление кэшированными треками и памятью"
    override val settingsCatAccountsTitle: String = "Аккаунты"
    override val settingsCatAccountsSub: String = "Подключение Spotify OAuth 2.0 PKCE и синхронизация"
    override val settingsCatAboutTitle: String = "О приложении"
    override val settingsCatAboutSub: String = "Волна Audio Client • Material 3 Expressive"
    override val settingsAutoScanTitle: String = "Автосканирование папок"
    override val settingsAutoScanSub: String = "Автоматически искать новые аудиофайлы при запуске"
    override val settingsScanNowBtn: String = "Сканировать сейчас"
    override val settingsScanningNow: String = "Сканирование..."
    override val settingsAddFolderBtn: String = "Добавить папку"
    override val settingsWatchedFoldersEmpty: String = "Папки для автосканирования ещё не добавлены."
    override val settingsHideShortTitle: String = "Скрывать короткие аудиозаписи"
    override val settingsHideShortSub: String = "Фильтровать системные звуки, SFX и мелодии длительностью 2–15 сек"
    override val settingsMinDurationLabel: String = "Минимальная длительность"
    override val settingsHideDemoTitle: String = "Скрыть встроенные демо-треки"
    override val settingsHideDemoSub: String = "Показывать только вашу музыку и плейлисты"
    override val settingsPurgeDemoBtn: String = "Удалить демо-треки"
    override val settingsMiniGesturesTitle: String = "Жесты мини-плеера"
    override val settingsMiniGesturesSub: String = "Свайп вверх — открыть, влево/вправо — треки, вниз — закрыть"
    override val settingsHapticsTitle: String = "Тактильный отклик"
    override val settingsHapticsSub: String = "Лёгкая вибрация при переключении фильтров и жестах"
    override val settingsAudioSection: String = "Звук, DSP и качество"
    override val settingsEqualizerTitle: String = "Эквалайзер"
    override val settingsEqualizerSub: String = "5-полосная коррекция частот и пресеты"
    override val settingsBassBoost: String = "Усиление басов (Bass Boost)"
    override val settingsLoudnessTitle: String = "Усиление звука (Loudness)"
    override val settingsLoudnessSub: String = "Аппаратное повышение громкости и плотности звука"
    override val settingsSpatialTitle: String = "Объёмный 3D звук (Virtualizer)"
    override val settingsSpatialSub: String = "Расширение стереосцены и эффекта пространства"
    override val settingsSpatialStrength: String = "Глубина объёма"
    override val settingsAudioQuality: String = "Качество аудио"
    override val settingsCrossfadeTitle: String = "Плавный переход (Crossfade)"
    override val settingsCrossfadeSub: String = "Плавное затухание и нарастание между треками"
    override val crossfadeOff: String = "Выкл"
    override val settingsDefaultSpeed: String = "Скорость воспроизведения"
    override val settingsAppearanceSection: String = "Оформление, блюр и обложка"
    override val settingsCoverSizeTitle: String = "Размер обложки в плеере"
    override val settingsCoverSizeSub: String = "Настройка квадратной обложки с закруглёнными углами"
    override val settingsCoverCompact: String = "Компакт"
    override val settingsCoverMedium: String = "Средняя"
    override val settingsCoverLarge: String = "Крупная"
    override val settingsBlurEnabledTitle: String = "Мягкий блюр в плеере"
    override val settingsBlurEnabledSub: String = "Атмосферное размытие фона в полноэкранном плеере"
    override val settingsBlurIntensity: String = "Интенсивность блюра"
    override val settingsAnimationsTitle: String = "Анимации интерфейса"
    override val settingsAnimExpressive: String = "Максимум"
    override val settingsAnimStandard: String = "Стандарт"
    override val settingsAnimMinimal: String = "Минимум"
    override val settingsThemeTitle: String = "Тема оформления"
    override val themeSystem: String = "Система"
    override val themeDark: String = "Тёмная"
    override val themeLight: String = "Светлая"
    override val settingsDynamicColorTitle: String = "Цвета Material You"
    override val settingsDynamicColorSub: String = "Системная палитра обоев (Android 12+)"
    override val settingsLanguageTitle: String = "Язык интерфейса"
    override val langSystem: String = "Система"
    override val langRussian: String = "Русский"
    override val langEnglish: String = "English"
    override val settingsPlaybackStorageSection: String = "Офлайн и хранилище"
    override val settingsOfflineOnlyTitle: String = "Только офлайн-режим"
    override val settingsOfflineOnlySub: String = "Воспроизводить только локальные и скачанные файлы"
    override val settingsStorageTitle: String = "Офлайн-хранилище"
    override val settingsStorageSub: String = "Очистить кэшированные аудиопотоки Spotify"
    override val clearCacheBtn: String = "Очистить"
    override val settingsSpotifySection: String = "Аккаунт Spotify"
    override val spotifyPkceInfo: String = "Авторизация через официальный OAuth 2.0 PKCE для синхронизации плейлистов и поиска."
    override val spotifyNoClientIdInfo: String = "Для входа в Spotify укажите SPOTIFY_CLIENT_ID в панели Secrets (Redirect URI: volna://spotify-callback). Локальные FLAC/MP3/OGG/WAV файлы работают без ключа."
    override val connectSpotifyBtn: String = "Подключить Spotify"
    override val syncNowBtn: String = "Синхронизировать"
    override val disconnectBtn: String = "Выйти"
    override val settingsAboutTitle: String = "Волна Audio Client"
    override val settingsAboutSub: String = "Material 3 Expressive • FLAC / OPUS / OGG / MP3 / WAV / AAC"
    override val qualityAuto: String = "Авто"
    override val qualityNormal: String = "Эконом"
    override val qualityHigh: String = "Высокое"
    override val qualityLossless: String = "Lossless"
    override val btGrantPermissionHint: String = "Нажмите для заряда"
    override val btBatteryLeftShort: String = "Л"
    override val btBatteryRightShort: String = "П"
    override val btBatteryCaseShort: String = "Кейс"
    override val stereoBalanceTitle: String = "Баланс каналов L / R"
    override val stereoBalanceSub: String = "Смещение громкости между левым и правым наушником"
    override val stereoLeftChannel: String = "Левый (L)"
    override val stereoCenterChannel: String = "Центр"
    override val stereoRightChannel: String = "Правый (R)"
    override val monoAudioTitle: String = "Моно-режим"
    override val monoAudioSub: String = "Сводить стерео в один канал для одного наушника"
    override val normalizeVolumeTitle: String = "Выравнивание громкости"
    override val normalizeVolumeSub: String = "Автоматический баланс громкости между треками"
    override val skipSilenceTitle: String = "Пропуск тишины"
    override val skipSilenceSub: String = "Сжимать тихие паузы внутри треков и подкастов"
    override val audioPitchTitle: String = "Тональность (Pitch)"
    override val skipStepTitle: String = "Шаг быстрой перемотки"
    override val miniLuminousGlowTitle: String = "Светящийся матовый мини-плеер"
    override val miniLuminousGlowSub: String = "Плотный фрост-эффект в стиле iPhone 6 без просвечивания текста"
    override val adaptivePaletteTitle: String = "Палитра от обложки"
    override val adaptivePaletteSub: String = "Адаптивная подсветка плеера под цвета текущего трека"
    override val settingsFrostedPlayerTitle: String = "Размытый фон обложки в плеере"
    override val settingsFrostedPlayerSub: String = "Мягкое стекло и оттенки обложки за полноэкранным плеером"
    override val autoPlayBtTitle: String = "Автозапуск по Bluetooth"
    override val autoPlayBtSub: String = "Продолжать музыку при подключении наушников"
    override val drivingModeTitle: String = "Режим вождения / Фокус"
    override val drivingModeSub: String = "Увеличенные кнопки управления и крупный текст в плеере"
    override val drivingModeBadge: String = "За рулём"
    override val tabAlbums: String = "Альбомы"
    override val tabArtists: String = "Исполнители"
    override val tabFolders: String = "Папки"
    override val sortLabel: String = "Сортировка"
    override val sortDateAdded: String = "Недавние"
    override val sortTitle: String = "Название"
    override val sortArtist: String = "Исполнитель"
    override val sortDuration: String = "Длительность"
    override val sortMostPlayed: String = "Популярные"
    override val sortHiRes: String = "Hi-Res"
    override val filterLibraryHint: String = "Фильтр в медиатеке..."
    override val selectedCountSuffix: String = "выбрано"
    override val batchSelectMode: String = "Выбрать"
    override val batchDone: String = "Готово"
    override val batchLike: String = "Лайк"
    override val batchQueue: String = "Очередь"
    override val batchDelete: String = "Удалить"
    override val smartMixRecentAdded: String = "Новые добавления"
    override val smartMixForgottenGems: String = "Забытые треки"
    override val smartMixNightChill: String = "Ночной чилл"
    override val editTrackMenu: String = "Редактировать теги"
    override val editTrackTitle: String = "Редактор трека и обложки"
    override val editTrackTitleLabel: String = "Название трека"
    override val editTrackArtistLabel: String = "Исполнитель"
    override val editTrackAlbumLabel: String = "Альбом"
    override val editTrackGenreLabel: String = "Жанр"
    override val editTrackPickCoverBtn: String = "Выбрать новую обложку"
    override val shareQuoteMenu: String = "Поделиться цитатой"
    override val shareQuoteChooser: String = "Поделиться строчкой из трека"
    override val bookmarksTitle: String = "Закладки моментов"
    override val addBookmarkBtn: String = "Сохранить момент"
    override val bookmarkEmptyHint: String = "Закладок пока нет. Сохраняйте любимые фрагменты на таймлайне!"
    override val bookmarkSavedMsg: String = "Момент сохранён в закладки"
    override val bookmarkLabelPrefix: String = "Момент"
    override val statsInsightsTitle: String = "Статистика и аналитика"
    override val statsOverviewSub: String = "Обзор вашей коллекции и привычек прослушивания"
    override val statsTopArtists: String = "Топ исполнители"
    override val statsFormatsBreakdown: String = "Форматы аудио"
    override val statsLosslessShare: String = "Доля Lossless"
    override val backupSectionTitle: String = "Резервная копия JSON"
    override val backupExportBtn: String = "Экспорт JSON"
    override val backupImportBtn: String = "Импорт JSON"
    override val backupSub: String = "Сохранить или восстановить плейлисты, лайки, тексты и настройки DSP"
    override val playlistSearchHint: String = "Поиск в плейлисте..."
    override val playlistEditTitle: String = "Изменить плейлист"
    override val playlistAddTracksBtn: String = "Добавить треки"
    override val playlistAddTracksTitle: String = "Добавить треки в плейлист"
    override val playlistEditBtn: String = "Изменить"
    override val wrappedBannerTitle: String = "Волна • Итоги"
    override val wrappedBannerSubtitle: String = "Часы прослушивания, главные треки и настроение года"
    override val wrappedOpenBtn: String = "Открыть итоги"
    override val wrappedHoursListened: String = "времени с музыкой"
    override val wrappedTracksDiscovered: String = "разных треков"
    override val wrappedTopArtistLabel: String = "Исполнитель года"
    override val wrappedTopTracksLabel: String = "Ваши главные треки"
    override val wrappedSoundDnaLabel: String = "Ваш звуковой ДНК"
    override val wrappedPeakTimeLabel: String = "Пик прослушивания"
    override val wrappedPersonaTitle: String = "Ваш музыкальный архетип"
    override val wrappedPersonaNightOwl: String = "Ночной меломан"
    override val wrappedPersonaNightOwlDesc: String = "Ваши любимые волны звучат ярче всего после заката."
    override val wrappedPersonaAudiophile: String = "Hi-Res аудиофил"
    override val wrappedPersonaAudiophileDesc: String = "Вы выбираете чистый Lossless-звук и глубокие детали."
    override val wrappedPersonaMorningWave: String = "Утренний импульс"
    override val wrappedPersonaMorningWaveDesc: String = "Вы заряжаете каждый новый день любимым ритмом."
    override val wrappedPersonaMeloman: String = "Исследователь звука"
    override val wrappedPersonaMelomanDesc: String = "Ваша коллекция объединяет разные жанры и настроения."
    override val wrappedShareBtn: String = "Поделиться итогами"
    override val wrappedEmptyHint: String = "Послушайте несколько треков, чтобы собрать персональные итоги года!"
    override val lyricsModeSynced: String = "Синхронизированный"
    override val lyricsModeStatic: String = "Статический"
    override val lyricsImmersiveTitle: String = "Иммерсивный режим текста"
    override val lyricsImmersiveSub: String = "Скрывать верхнюю панель и кнопки при нажатии на текст"
    override val lyricsImmersiveOn: String = "Полный экран"
    override val lyricsImmersiveOff: String = "Обычный"
    override val splitPlayerDockCd: String = "Скрыть боковой плеер"
    override val splitPlayerExpandCd: String = "Открыть плеер на весь экран"
    override val settingsCatCapabilitiesTitle: String = "Возможности устройства"
    override val settingsCatCapabilitiesSub: String = "Вывод звука, частоты ЦАП, Spatializer и аппаратные кодеки"
    override val settingsExcludedFoldersTitle: String = "Исключённые папки"
    override val settingsExcludedFoldersSub: String = "Пропускать папки, имена которых содержат эти слова"
    override val settingsAddHintPlaceholder: String = "Например: Ringtones, Alarms"
    override val settingsMinTracksAlbumTitle: String = "Минимум треков в альбоме"
    override val settingsMinTracksAlbumSub: String = "Скрывать мелкие синглы во вкладке «Альбомы»"
    override val settingsCoverCacheLimitTitle: String = "Лимит кэша обложек"
    override val settingsCoverCacheLimitSub: String = "Максимальный объём дискового кэша изображений"
    override val settingsAutoScanLrcTitle: String = "Автопоиск .lrc текстов"
    override val settingsAutoScanLrcSub: String = "Подхватывать файлы синхронизации .lrc рядом с треками"
    override val settingsRescanAllBtn: String = "Пересканировать и .lrc"
    override val settingsRebuildDbBtn: String = "Очистить битые пути БД"
    override val settingsKeepPlayingTaskTitle: String = "Не выключать при смахивании"
    override val settingsKeepPlayingTaskSub: String = "Продолжать воспроизведение, если закрыть приложение в недавних"
    override val settingsBatteryOptTitle: String = "Фоновая работа и батарея"
    override val settingsBatteryOptSub: String = "Отключите ограничения батареи, чтобы система не прерывала звук"
    override val settingsBatteryOptBtn: String = "Настройки"
    override val settingsPersistShuffleTitle: String = "Сохранять Shuffle между сессиями"
    override val settingsPersistShuffleSub: String = "Запоминать режим перемешивания при следующем запуске"
    override val settingsQueueHistoryTitle: String = "Показывать историю очереди"
    override val settingsQueueHistorySub: String = "Отображать уже проигранные треки вверху очереди"
    override val settingsResumeBtReconnectTitle: String = "Пауза и возврат для наушников"
    override val settingsResumeBtReconnectSub: String = "Учитывать повторное подключение Bluetooth-гарнитуры"
    override val settingsSmoothCornersTitle: String = "Скруглённые углы (Smooth)"
    override val settingsSmoothCornersSub: String = "Выразительные мягкие скругления карточек и обложек"
    override val settingsShowScrollbarTitle: String = "Полоса прокрутки списков"
    override val settingsShowScrollbarSub: String = "Быстрый индикатор позиции в длинных списках медиатеки"
    override val settingsPlayerFileInfoTitle: String = "Инфо о кодеке в плеере"
    override val settingsPlayerFileInfoSub: String = "Показывать формат, частоту и битрейт под названием трека"
    override val settingsCollageTemplateTitle: String = "Шаблон коллажа на Главной"
    override val settingsCollageTemplateSub: String = "Стиль художественного блока обложек наверху"
    override val settingsAutoSwitchCollageTitle: String = "Смена коллажа при запуске"
    override val settingsAutoSwitchCollageSub: String = "Автоматически подбирать настроение коллажа под время суток"
    override val collageCosmicSwirl: String = "Космический вихрь"
    override val collageVinylStack: String = "Виниловый стек"
    override val collageWaveMosaic: String = "Морская мозаика"
    override val collageBentoGrid: String = "Bento-сетка"
    override val settingsNavBarStyleTitle: String = "Стиль панели навигации"
    override val settingsNavBarStylePill: String = "Парящая капсула"
    override val settingsNavBarStyleDefault: String = "Классическая"
    override val settingsNavBarCompactTitle: String = "Компактная панель навигации"
    override val settingsNavBarCompactSub: String = "Уменьшенная высота нижней панели на телефонах и планшетах"
    override val settingsNavBarRadiusTitle: String = "Скругление углов панели"
    override val settingsDefaultStartTabTitle: String = "Стартовая вкладка"
    override val settingsLibraryGridFoldersTitle: String = "Сетка папок в Медиатеке"
    override val settingsLibraryGridFoldersSub: String = "Показывать вкладку «Папки» карточками в 2–3 колонки"
    override val settingsBackGestureFoldersTitle: String = "Жест «Назад» внутри Медиатеки"
    override val settingsBackGestureFoldersSub: String = "Возвращаться к вкладке «Плейлисты» вместо сворачивания"
    override val settingsTapBgDismissTitle: String = "Тап по фону сворачивает плеер"
    override val settingsTapBgDismissSub: String = "Закрывать развёрнутый плеер касанием затемнённой области"
    override val settingsCapabilitiesOutputs: String = "Аудиовыходы устройства"
    override val settingsCapabilitiesCodecs: String = "Аудиодекодеры системы"
    override val settingsCapabilitiesSpatial: String = "Пространственный звук (Spatializer)"
    override val settingsCapabilitiesHardware: String = "Аппаратный"
    override val settingsCapabilitiesSoftware: String = "Программный"
    override val settingsCapabilitiesRefreshBtn: String = "Обновить"
    override val settingsNavTransitionTitle: String = "Анимация переходов"
    override val settingsNavTransitionSub: String = "Плавный переход страниц между Главной, Поиском и Медиатекой"
    override val navTransitionFade: String = "Растворение"
    override val navTransitionSlide: String = "Слайд"
    override val navTransitionScale: String = "Масштаб"
    override val settingsCoverStyleTitle: String = "Форма обложки в плеере"
    override val settingsCoverStyleSub: String = "Включая вращающийся винил во время воспроизведения"
    override val coverStyleRounded: String = "Плавная"
    override val coverStyleVinyl: String = "Винил"
    override val coverStyleCircle: String = "Круг"
    override val coverStyleSquircle: String = "Squircle"
    override val settingsLyricsFontTitle: String = "Размер шрифта текста песен"
    override val settingsLyricsFontSmall: String = "Мелкий"
    override val settingsLyricsFontNormal: String = "Обычный"
    override val settingsLyricsFontLarge: String = "Крупный"
    override val settingsLyricsCenteredTitle: String = "Текст песен по центру"
    override val settingsLyricsCenteredSub: String = "Центрировать строки на экране синхронизации"
    override val settingsMiniProgressTitle: String = "Прогресс в мини-плеере"
    override val settingsMiniProgressSub: String = "Показывать тонкую линию прогресса под кнопками"
    override val settingsKeepScreenOnTitle: String = "Не гасить экран в плеере"
    override val settingsKeepScreenOnSub: String = "Удобно для чтения текстов и прослушивания за рулём"
    override val settingsDefaultSpeedTitle: String = "Скорость по умолчанию"
    override val settingsShakeToSkipTitle: String = "Встряхнуть для следующего трека"
    override val settingsShakeToSkipSub: String = "Переключать трек лёгким встряхиванием устройства"
    override val settingsSwipeCoverSkipTitle: String = "Свайп по обложке переключает трек"
    override val settingsSwipeCoverSkipSub: String = "Листать обложку влево/вправо в большом плеере"
    override val settingsClearHistoryTitle: String = "История поиска и прослушиваний"
    override val settingsClearHistorySub: String = "Очистить недавние запросы без удаления треков"
    override val settingsClearHistoryBtn: String = "Очистить"
    override val settingsResetDspBtn: String = "Сбросить эквалайзер и DSP"
    override val settingsResetDspSub: String = "Вернуть баланс каналов, усиление и полосы в нейтральное положение"
    override val lyricsJumpToActiveBtn: String = "К текущей строке"
    override val settingsAccentPaletteTitle: String = "Палитра акцентов"
    override val settingsAccentPaletteSub: String = "Выберите цветовую схему или системный Material You"
    override val paletteDynamic: String = "Dynamic"
    override val paletteOcean: String = "Океан"
    override val paletteEmerald: String = "Изумруд"
    override val paletteSunset: String = "Закат"
    override val paletteViolet: String = "Фиолет"
    override val settingsGlassOpacityTitle: String = "Прозрачность стекла"
    override val settingsGlassOpacitySub: String = "Баланс матового блюра и видимости фона мини-плеера"
    override val settingsWidgetAppearanceTitle: String = "Цвет и фон виджетов"
    override val settingsWidgetAppearanceSub: String = "Оформление виджетов на главном экране"
    override val widgetMatchApp: String = "Как тема"
    override val widgetObsidian: String = "Обсидиан"
    override val widgetOcean: String = "Океан"
    override val widgetEmerald: String = "Изумруд"
    override val widgetFrost: String = "Светлый"
    override val settingsWidgetOpacityLabel: String = "Непрозрачность виджетов"
    override val settingsCrossfadeCurveTitle: String = "Кривая громкости кроссфейда"
    override val crossfadeCurveSCurve: String = "S-кривая"
    override val crossfadeCurveLinear: String = "Линейная"
    override val crossfadeCurveLog: String = "Логарифм"
    override val sleepTimerFadeOutTitle: String = "Плавное затухание перед сном"
    override val sleepTimerFadeOutSub: String = "Понижать громкость за 10 секунд до остановки"
    override val eqDeviceProfilesTitle: String = "Профили устройств"
    override val eqSaveForDeviceBtn: String = "Сохранить для устройства"
    override val eqProfileSavedBadge: String = "Авто-профиль"
    override val eqDeleteProfileCd: String = "Удалить профиль"
    override val batchEditTagsTitle: String = "Групповое редактирование тегов"
    override val batchEditTagsSub: String = "Пустые поля сохраняют текущие значения треков"
    override val batchEditApplyBtn: String = "Применить"
    override val batchEditKeepHint: String = "Без изменений"
    override val versionDialogTitle: String = "Волна Audio Client"
    override val versionBuildLabel: String = "Версия сборки"
    override val versionEngineLabel: String = "Аудиодвижок: Media3 ExoPlayer • 64-bit DSP • Hi-Res FLAC"
    override val versionOkBtn: String = "Отлично"
    override val wrappedDismissCd: String = "Скрыть баннер"
    override val abLoopSetABtn: String = "Точка A"
    override val abLoopSetBBtn: String = "Точка B"
    override val abLoopActiveBtn: String = "Повтор A–B"
    override val abLoopClearCd: String = "Сбросить петлю A–B"
    override val appBetaBadge: String = "Волна • Бета-тест"
    override val onboardingTitle: String = "Добро пожаловать в Волну"
    override val onboardingSubtitle: String = "Эстетичный Hi-Res плеер для локальной музыки и вашей коллекции Spotify"
    override val onboardingLocalTitle: String = "Локальная музыка"
    override val onboardingLocalSub: String = "Выберите папку с FLAC, MP3, OGG, WAV или добавьте отдельные файлы"
    override val onboardingSpotifyTitle: String = "Вход в Spotify (по желанию)"
    override val onboardingSpotifySub: String = "Введите свой Spotify Client ID для OAuth PKCE входа или пропустите этот шаг"
    override val onboardingClientIdLabel: String = "Spotify Client ID"
    override val onboardingClientIdHint: String = "Например: a1b2c3d4e5..."
    override val onboardingRedirectHint: String = "Redirect URI в Spotify Dashboard: volna://spotify-callback"
    override val onboardingSaveIdBtn: String = "Сохранить ID"
    override val onboardingClearIdBtn: String = "Очистить"
    override val onboardingSkipBtn: String = "Пропустить"
    override val onboardingStartBtn: String = "Начать слушать"
    override val settingsCustomClientIdTitle: String = "Свой Spotify Client ID"
    override val settingsCustomClientIdSub: String = "Укажите Client ID из Spotify Developer Dashboard для OAuth PKCE входа"
    override val settingsOpenWelcomeBtn: String = "Экран приветствия"
    override val settingsOpenWelcomeSub: String = "Открыть мастер выбора папок и входа Spotify"
    override val settingsSecScanning: String = "Сканирование и папки"
    override val settingsSecFilters: String = "Фильтры и кэш коллекции"
    override val settingsSecTheme: String = "Тема и палитра"
    override val settingsSecNavigation: String = "Навигация и переходы"
    override val settingsSecCollage: String = "Коллаж и обложка плеера"
    override val settingsSecGlassLyrics: String = "Эффекты стекла и текст"
    override val settingsSecPlaybackAudio: String = "Качество и тайминг"
    override val settingsSecPlaybackQueue: String = "Очередь и фоновая работа"
    override val settingsSecPlaybackDsp: String = "Звуковой движок и офлайн"
    override val settingsSecBehaviorControls: String = "Жесты, экран и отклик"
    override val wrappedPillTitle: String = "Итоги года"
    override val dailyMixShuffleCd: String = "Перемешать микс дня"
    override val addBtn: String = "Добавить"
    override val versionBetaBadge: String = "Бета"
    override val settingsPlaylistCoverZoomTitle: String = "Масштаб обложки плейлиста при паузе"
    override val settingsPlaylistCoverZoomSub: String = "Плавно уменьшать обложку плейлиста, пока музыка на паузе"
    override val spotifyEnterClientIdTitle: String = "Подключение Spotify"
    override val spotifySaveAndConnectBtn: String = "Сохранить и войти"
    override val capabilitiesDacLabel: String = "Макс. частота ЦАП"
    override val capabilitiesLowLatencyLabel: String = "Низкая задержка"
    override val storageStatusLabel: String = "Кэш потоков и локальные копии"
    override val aboutEngineTitle: String = "Ядро воспроизведения"
    override val aboutChannelLabel: String = "Канал обновлений"
    override val aboutFormatsTitle: String = "Поддерживаемые форматы"
    override val settingsScanDeviceBtn: String = "Найти музыку на устройстве"
    override val lyricsFindOnlineBtn: String = "Найти текст"
    override val lyricsSearchingOnline: String = "Ищем текст..."
    override val lyricsOnlineNotFound: String = "Текст не найден онлайн"
    override val lyricsOnlineFound: String = "Текст загружен онлайн"
    override val btSheetDeviceTitle: String = "Аудиовыход и наушники"
    override val btSheetCodecLabel: String = "Выходной тракт"
    override val btSheetBatteryTitle: String = "Заряд батареи"
    override val btSheetProfileCardTitle: String = "Профиль звука для устройства"
    override val btSheetNoProfileHint: String = "Сохраните кривую эквалайзера — Волна применит её автоматически"
    override val btSheetOpenEqBtn: String = "Эквалайзер"
    override val btSheetOpenSettingsBtn: String = "Настройки Bluetooth"
    override val btSheetRefreshBtn: String = "Обновить"

    override val confirmDeleteBtn: String = "Удалить"
    override val confirmClearBtn: String = "Очистить"
    override val confirmResetBtn: String = "Сбросить"
    override val confirmRemoveBtn: String = "Убрать"
    override val deleteTrackConfirmTitle: String = "Удалить трек?"
    override val deleteTrackConfirmMsg: String = "Трек исчезнет из вашей медиатеки и скачанных файлов Волны."
    override val deleteBatchConfirmTitle: String = "Удалить выбранные треки?"
    override val deleteBatchConfirmMsg: String = "Выбранные треки будут удалены из коллекции Волны."
    override val deletePlaylistConfirmTitle: String = "Удалить плейлист?"
    override val deletePlaylistConfirmMsg: String = "Плейлист будет удалён безвозвратно. Сами аудиофайлы останутся."
    override val clearQueueConfirmTitle: String = "Очистить очередь?"
    override val clearQueueConfirmMsg: String = "Все следующие треки в очереди будут убраны, кроме текущего."
    override val clearCacheConfirmTitle: String = "Очистить офлайн-кэш?"
    override val clearCacheConfirmMsg: String = "Скачанные потоки и временный кэш будут удалены с устройства."
    override val clearHistoryConfirmTitle: String = "Очистить историю поиска?"
    override val clearHistoryConfirmMsg: String = "Недавние поисковые запросы будут удалены без затрагивания музыки."
    override val resetDspConfirmTitle: String = "Сбросить звук и EQ?"
    override val resetDspConfirmMsg: String = "Полосы эквалайзера, баланс каналов, басы и громкость вернутся в стандарт."
    override val purgeDemoConfirmTitle: String = "Удалить демо-треки?"
    override val purgeDemoConfirmMsg: String = "Встроенные демонстрационные композиции будут полностью удалены из коллекции."
    override val removeFolderConfirmTitle: String = "Убрать папку из автоскана?"
    override val removeFolderConfirmMsg: String = "Волна больше не будет отслеживать новые файлы в этой папке."
    override val deleteEqProfileConfirmTitle: String = "Удалить профиль устройства?"
    override val deleteEqProfileConfirmMsg: String = "Сохранённая настройка эквалайзера для этого устройства будет удалена."
    override val toastEqChanged: String = "Настройки звука обновлены"
    override val toastSettingUpdated: String = "Параметр сохранён"
    override val toastThemeUpdated: String = "Оформление обновлено"
    override val toastProfileRemoved: String = "Профиль устройства удалён"
    override val toastFolderRemoved: String = "Папка убрана из отслеживания"
    override val toastQueueCleared: String = "Очередь очищена"
    override val undoBtn: String = "Отменить"
    override val swipeQueueNextLabel: String = "Следующий"
    override val swipeFavoriteLabel: String = "Любимый"
    override val settingsVisualizerTitle: String = "Визуализатор волн в плеере"
    override val settingsVisualizerSub: String = "Живые звуковые волны прямо в кривой перемотки трека"
    override val settingsVisualizerStyleTitle: String = "Стиль визуализатора"
    override val vizStyleWave: String = "Волны"
    override val vizStyleBars: String = "Эквалайзер"
    override val vizStyleAurora: String = "Сияние"
    override val settingsMotionBlurTitle: String = "Размытие в движении"
    override val settingsMotionBlurSub: String = "Мягкий кинематографичный блюр при смене вкладок и жестах (Android 12+)"
    override val storageTotalUsedLabel: String = "Занято данными Волны"
    override val storageOfflineAudioLabel: String = "Офлайн-треки"
    override val storageBundledAudioLabel: String = "Демо-коллекция"
    override val storageCoverCacheLabel: String = "Кэш обложек"
    override val storageDatabaseLabel: String = "Индекс и БД"
    override val storageClearCoversBtn: String = "Кэш обложек"
    override val storageClearCoversConfirmTitle: String = "Очистить кэш обложек?"
    override val storageClearCoversConfirmMsg: String = "Миниатюры обложек будут удалены из кэша и загрузятся заново при просмотре."
    override val storageTracksCountLabel: String = "файлов"
    override val aboutInteractiveShapesHint: String = "Нажмите на любую фигуру, чтобы она изменила форму"
    override val aboutArchitectureTitle: String = "Архитектура и технологии"
    override val onboardingCapabilitiesTitle: String = "Что умеет Волна прямо сейчас"
    override val onboardingCap1Title: String = "Hi-Res движок и 64-bit DSP"
    override val onboardingCap1Sub: String = "FLAC, WAV, OPUS, OGG, MP3, 5-полосный эквалайзер, профили наушников и LRC-тексты."
    override val onboardingCap2Title: String = "Умная медиатека и миксы"
    override val onboardingCap2Sub: String = "Автопоиск папок, теги, Итоги года, свайп-жесты и гибкий дизайн Material 3 Expressive."
    override val onboardingLimitationsTitle: String = "Особенности Spotify и прав"
    override val onboardingLim1Text: String = "Spotify требует ваш Client ID из Spotify Developer Dashboard. Без входа вся локальная музыка работает без ограничений."
    override val onboardingLim2Text: String = "Офлайн-загрузка потоков Spotify доступна только для треков с открытым preview или ваших локальных файлов."
    override val onboardingSpotifyGuideTitle: String = "Как получить Spotify Client ID за 1 минуту"
    override val onboardingSpotifyStep1: String = "1. Откройте developer.spotify.com/dashboard и нажмите Create app."
    override val onboardingSpotifyStep2: String = "2. В поле Redirect URI добавьте точно: volna://spotify-callback"
    override val onboardingSpotifyStep3: String = "3. Скопируйте Client ID из настроек приложения и вставьте в поле ниже."
    override val onboardingCopyRedirectBtn: String = "Скопировать URI"
    override val onboardingCopiedToast: String = "Скопировано: volna://spotify-callback"
    override val onboardingNextBtn: String = "Далее"
    override val onboardingBackBtn: String = "Назад"
    override val onboardingPageWelcomeLabel: String = "Знакомство"
    override val onboardingPageLocalLabel: String = "Медиатека"
    override val onboardingPageSpotifyLabel: String = "Spotify"
    override val onboardingPageReadyLabel: String = "Звук"
    override val profileEditBtn: String = "Изменить"
    override val profileEditTitle: String = "Редактировать профиль"
    override val profileNameLabel: String = "Ваше имя"
    override val profileNameHint: String = "Например: Алексей"
    override val profilePickPhotoBtn: String = "Выбрать фото"
    override val profileRemovePhotoBtn: String = "Удалить фото"
    override val profileSaveBtn: String = "Сохранить"
    override val profileSavedToast: String = "Профиль обновлён"
    override val filterResetBtn: String = "Сбросить фильтр"
    override val onboardingAudioPermTitle: String = "Доступ к памяти устройства"
    override val onboardingAudioPermGranted: String = "Доступ к аудиотеке разрешён"
    override val onboardingAudioPermBtn: String = "Разрешить и найти"
    override val onboardingSpotifyDevHint: String = "4. В Dashboard → User Management добавьте свой email Spotify (для Dev Mode)."
}

object EnglishStrings : AppStrings {
    override val isEnglish: Boolean = true
    override val appName: String = "Volna"
    override val navHome: String = "Home"
    override val navSearch: String = "Search"
    override val navLibrary: String = "Library"
    override val greetingMorning: String = "Good morning"
    override val greetingDay: String = "Good afternoon"
    override val greetingEvening: String = "Good evening"
    override val greetingNight: String = "Good night"
    override val heroMixTitle: String = "Your\nMix"
    override val heroMixSubtitle: String = "Today's Mix for you"
    override val dailyMixTitle: String = "DAILY MIX"
    override val dailyMixSubtitle: String = "Based on history"
    override val filterAll: String = "All"
    override val filterOffline: String = "Offline"
    override val filterLocal: String = "Local"
    override val filterSpotify: String = "Spotify"
    override val statusOfflineActive: String = "Offline-only"
    override val statusSpotifyConnectedPrefix: String = "Spotify • "
    override val statusLocalReady: String = "Offline • FLAC, MP3, WAV"
    override val actionMix: String = "Mix"
    override val actionFiles: String = "Files"
    override val actionFolder: String = "Folder"
    override val actionEqualizerShort: String = "Sound"
    override val actionOffline: String = "Offline"
    override val actionPlaylist: String = "Playlist"
    override val sectionQuickMixes: String = "Quick Mixes"
    override val sectionMostPlayed: String = "Most Played"
    override val sectionRecent: String = "Recently Played"
    override val sectionPlaylistsForYou: String = "Made For You"
    override val sectionAllMusic: String = "All Music"
    override val sectionDownloaded: String = "Downloaded"
    override val sectionLocalFiles: String = "Local Audio"
    override val sectionSpotifyCatalog: String = "Spotify Catalog"
    override val smartMixLossless: String = "Hi-Res & Lossless"
    override val smartMixTopPlayed: String = "Top Replays"
    override val likedTitle: String = "Liked"
    override val likedFullTitle: String = "Liked Songs"
    override val tracksCountSuffix: String = "tracks"
    override val playsCountSuffix: String = "plays"
    override val emptyCategoryTitle: String = "Nothing here yet"
    override val emptyCategorySubtitle: String = "Import FLAC/MP3/OGG files from your device or connect Spotify."
    override val searchHint: String = "Tracks, artists, formats"
    override val searchClear: String = "Clear search"
    override val searchGenres: String = "Moods & Genres"
    override val searchLocalReady: String = "Available locally & cached"
    override val searchCollection: String = "Tracks in collection"
    override val searchFoundPrefix: String = "Found:"
    override val searchNothingTitle: String = "No results for"
    override val searchNothingConnected: String = "Try changing your query or source filter."
    override val searchNothingOffline: String = "Connect Spotify for global search or tap a genre card above."
    override val libraryTitle: String = "Library"
    override val libraryFormatsSubtitle: String = "Supports FLAC, MP3, OGG, OPUS, WAV, M4A, AAC"
    override val tabPlaylists: String = "Playlists"
    override val tabTracks: String = "Tracks"
    override val tabLiked: String = "Liked"
    override val tabDownloaded: String = "Downloads"
    override val emptyPlaylistsTitle: String = "No playlists yet"
    override val emptyPlaylistsSubtitle: String = "Create a custom playlist or sync your Spotify account."
    override val emptyTracksTitle: String = "No tracks found"
    override val emptyTracksSubtitle: String = "Pick FLAC/MP3/OGG/WAV files or scan a music folder."
    override val emptyLikedTitle: String = "No liked songs yet"
    override val emptyLikedSubtitle: String = "Tap the heart icon on any track to save it here."
    override val emptyDownloadedTitle: String = "No downloaded tracks"
    override val emptyDownloadedSubtitle: String = "Tap the download icon next to a track or import a folder."
    override val playlistLocal: String = "Local"
    override val deletePlaylist: String = "Delete playlist"
    override val removeFromPlaylistMenu: String = "Remove from playlist"
    override val newPlaylist: String = "New Playlist"
    override val playlistNameLabel: String = "Title"
    override val playlistDescLabel: String = "Description (optional)"
    override val createBtn: String = "Create"
    override val cancelBtn: String = "Cancel"
    override val listenBtn: String = "Play"
    override val downloadPlaylistCd: String = "Download entire playlist"
    override val playlistEmptyHint: String = "This playlist is empty. Add tracks from the ⋮ menu on any song."
    override val addToPlaylistTitle: String = "Add to playlist"
    override val playNextMenu: String = "Play next"
    override val addToQueueMenu: String = "Add to queue"
    override val addToPlaylistMenu: String = "Playlist"
    override val trackInfoMenu: String = "Track info"
    override val shareMenu: String = "Share"
    override val deleteTrackMenu: String = "Delete"
    override val shareChooserTitle: String = "Share track"
    override val sheetPlayBtn: String = "Play"
    override val sheetPlaylistBtn: String = "Playlist"
    override val sheetOptionsBtn: String = "EQUALIZER"
    override val sheetInfoBtn: String = "INFO"
    override val sheetOfflineDownloadBtn: String = "Save offline"
    override val sheetOfflineSavedBtn: String = "Available offline • Remove"
    override val badgeOffline: String = "Offline"
    override val badgeFile: String = "File"
    override val badgeSpotifyOffline: String = "Spotify • Offline"
    override val likeCd: String = "Like"
    override val downloadCd: String = "Download offline"
    override val availableOfflineCd: String = "Available offline"
    override val trackActionsCd: String = "Track options"
    override val nowPlayingHeader: String = "Now playing"
    override val collapsePlayerCd: String = "Collapse player"
    override val queueTitle: String = "Play Queue"
    override val queueEmpty: String = "Queue is empty"
    override val queueClearBtn: String = "Clear"
    override val queueShuffleBtn: String = "Shuffle"
    override val queueSavePlaylistBtn: String = "Save as playlist"
    override val queueSavedSnackbar: String = "Saved queue as a new playlist"
    override val moveUpCd: String = "Move up"
    override val moveDownCd: String = "Move down"
    override val removeFromQueueCd: String = "Remove from queue"
    override val nextTrackCd: String = "Next track"
    override val prevTrackCd: String = "Previous track"
    override val playCd: String = "Play"
    override val pauseCd: String = "Pause"
    override val shuffleCd: String = "Shuffle"
    override val repeatCd: String = "Repeat"
    override val toolLyrics: String = "Lyrics"
    override val toolEqualizer: String = "Sound"
    override val toolTimer: String = "Timer"
    override val toolAbLoop: String = "A-B Loop"
    override val toolAbSetA: String = "Point A"
    override val toolAbSetB: String = "A-B Active"
    override val toolStop: String = "Stop"
    override val lyricsUnavailable: String = "No lyrics added yet.\nTap Edit to paste lyrics or synced [mm:ss] lines."
    override val lyricsTapHint: String = "Tap any line to seek"
    override val lyricsEditBtn: String = "Edit"
    override val lyricsEditTitle: String = "Lyrics / LRC Editor"
    override val lyricsEditHint: String = "Supports [mm:ss] timestamps or plain text"
    override val lyricsSaveBtn: String = "Save"
    override val sleepTimerTitle: String = "Sleep Timer"
    override val sleepPauseInPrefix: String = "Pausing in"
    override val minutesUnit: String = "minutes"
    override val minUnitShort: String = "min"
    override val disableTimer: String = "Turn off timer"
    override val trackInfoArtist: String = "Artist"
    override val trackInfoAlbum: String = "Album"
    override val trackInfoFormat: String = "Format"
    override val trackInfoBitrate: String = "Bitrate"
    override val trackInfoSampleRate: String = "Sample rate"
    override val trackInfoDuration: String = "Duration"
    override val trackInfoPlays: String = "Plays"
    override val trackInfoStatusOffline: String = "Status: Available offline"
    override val trackInfoStatusOnline: String = "Status: Online stream"
    override val closeBtn: String = "Close"
    override val accountMenuTitle: String = "Account"
    override val localAccountName: String = "Volna Listener"
    override val localAccountSubtitle: String = "Local library • Offline ready"
    override val spotifyConnectedBadge: String = "Spotify connected"
    override val menuSettings: String = "Settings"
    override val menuSettingsSub: String = "Folders, filters, appearance, equalizer, gestures"
    override val menuEqualizer: String = "Equalizer, 3D & Bass"
    override val menuEqualizerSub: String = "5-band EQ, Bass Boost, Loudness & Spatial"
    override val menuSpotifySync: String = "Sync Spotify Library"
    override val menuSpotifyConnect: String = "Connect Spotify Account"
    override val menuSpotifySyncing: String = "Syncing..."
    override val menuSpotifyDisconnect: String = "Disconnect Spotify"
    override val menuOfflineMode: String = "Offline-only mode"
    override val menuOfflineModeSub: String = "Hide and block uncached online streams"
    override val menuImportFiles: String = "Import audio files"
    override val menuImportFolder: String = "Scan music folder"
    override val accountStatsTracks: String = "Tracks"
    override val accountStatsLiked: String = "Liked"
    override val accountStatsOffline: String = "Offline"
    override val accountStatsPlays: String = "Plays"
    override val accountStatsTime: String = "Listened"
    override val accountStatsFormat: String = "Top Format"
    override val settingsTitle: String = "Settings"
    override val settingsCatMusicTitle: String = "Music Management"
    override val settingsCatMusicSub: String = "Folder auto-scanning, short clip filter & built-in demos"
    override val settingsCatAppearanceTitle: String = "Appearance"
    override val settingsCatAppearanceSub: String = "Theme, Material You colors, cover size, blur & language"
    override val settingsCatPlaybackTitle: String = "Playback"
    override val settingsCatPlaybackSub: String = "Audio quality, crossfade, playback speed & offline mode"
    override val settingsCatBehaviorTitle: String = "Behavior"
    override val settingsCatBehaviorSub: String = "Mini-player gestures & haptic feedback"
    override val settingsCatEqTitle: String = "Equalizer"
    override val settingsCatEqSub: String = "Frequency tuning, bass boost, loudness & 3D spatial sound"
    override val settingsCatStorageTitle: String = "Storage & Cache"
    override val settingsCatStorageSub: String = "Cached streams and local storage"
    override val settingsCatAccountsTitle: String = "Accounts"
    override val settingsCatAccountsSub: String = "Spotify OAuth 2.0 PKCE connection & sync"
    override val settingsCatAboutTitle: String = "About"
    override val settingsCatAboutSub: String = "Volna Audio Client • Material 3 Expressive"
    override val settingsAutoScanTitle: String = "Folder auto-scanning"
    override val settingsAutoScanSub: String = "Automatically scan watched folders on startup"
    override val settingsScanNowBtn: String = "Scan now"
    override val settingsScanningNow: String = "Scanning..."
    override val settingsAddFolderBtn: String = "Add folder"
    override val settingsWatchedFoldersEmpty: String = "No watched folders added yet."
    override val settingsHideShortTitle: String = "Hide short audio clips"
    override val settingsHideShortSub: String = "Filter out 2–15s UI chimes, game SFX & short clips"
    override val settingsMinDurationLabel: String = "Minimum track length"
    override val settingsHideDemoTitle: String = "Hide built-in demo tracks"
    override val settingsHideDemoSub: String = "Show only your own music files and playlists"
    override val settingsPurgeDemoBtn: String = "Remove demo tracks"
    override val settingsMiniGesturesTitle: String = "Mini-player gestures"
    override val settingsMiniGesturesSub: String = "Swipe up to expand, left/right to skip, down to close"
    override val settingsHapticsTitle: String = "Haptic feedback"
    override val settingsHapticsSub: String = "Subtle vibration on chip selection and gestures"
    override val settingsAudioSection: String = "Sound, DSP & Audio Quality"
    override val settingsEqualizerTitle: String = "Equalizer"
    override val settingsEqualizerSub: String = "5-band frequency tuning & presets"
    override val settingsBassBoost: String = "Bass Boost"
    override val settingsLoudnessTitle: String = "Volume & Loudness Boost"
    override val settingsLoudnessSub: String = "Hardware gain enhancer for punchier output"
    override val settingsSpatialTitle: String = "3D Spatial Sound (Virtualizer)"
    override val settingsSpatialSub: String = "Widens stereo soundstage and depth"
    override val settingsSpatialStrength: String = "Spatial Depth"
    override val settingsAudioQuality: String = "Audio Quality"
    override val settingsCrossfadeTitle: String = "Crossfade Transition"
    override val settingsCrossfadeSub: String = "Smooth volume fade between consecutive tracks"
    override val crossfadeOff: String = "Off"
    override val settingsDefaultSpeed: String = "Playback Speed"
    override val settingsAppearanceSection: String = "Appearance, Blur & Cover"
    override val settingsCoverSizeTitle: String = "Player Cover Size"
    override val settingsCoverSizeSub: String = "Adjust rounded-square artwork dimensions"
    override val settingsCoverCompact: String = "Compact"
    override val settingsCoverMedium: String = "Medium"
    override val settingsCoverLarge: String = "Large"
    override val settingsBlurEnabledTitle: String = "Soft Player Blur"
    override val settingsBlurEnabledSub: String = "Subtle atmospheric artwork blur inside full player"
    override val settingsBlurIntensity: String = "Blur Intensity"
    override val settingsAnimationsTitle: String = "UI Animations"
    override val settingsAnimExpressive: String = "Expressive"
    override val settingsAnimStandard: String = "Standard"
    override val settingsAnimMinimal: String = "Minimal"
    override val settingsThemeTitle: String = "Theme"
    override val themeSystem: String = "System"
    override val themeDark: String = "Dark"
    override val themeLight: String = "Light"
    override val settingsDynamicColorTitle: String = "Material You Colors"
    override val settingsDynamicColorSub: String = "Dynamic wallpaper palette (Android 12+)"
    override val settingsLanguageTitle: String = "App Language"
    override val langSystem: String = "System"
    override val langRussian: String = "Русский"
    override val langEnglish: String = "English"
    override val settingsPlaybackStorageSection: String = "Playback & Storage"
    override val settingsOfflineOnlyTitle: String = "Offline-Only Mode"
    override val settingsOfflineOnlySub: String = "Play only local and downloaded tracks"
    override val settingsStorageTitle: String = "Offline Storage"
    override val settingsStorageSub: String = "Clear cached Spotify audio streams"
    override val clearCacheBtn: String = "Clear"
    override val settingsSpotifySection: String = "Spotify Account"
    override val spotifyPkceInfo: String = "Sign in via official OAuth 2.0 PKCE to sync playlists, liked songs, and search."
    override val spotifyNoClientIdInfo: String = "Set SPOTIFY_CLIENT_ID in the Secrets panel (Redirect URI: volna://spotify-callback). Local FLAC/MP3/OGG/WAV files work without a key."
    override val connectSpotifyBtn: String = "Connect Spotify"
    override val syncNowBtn: String = "Sync Now"
    override val disconnectBtn: String = "Log Out"
    override val settingsAboutTitle: String = "Volna Audio Client"
    override val settingsAboutSub: String = "Material 3 Expressive • FLAC / OPUS / OGG / MP3 / WAV / AAC"
    override val qualityAuto: String = "Auto"
    override val qualityNormal: String = "Saver"
    override val qualityHigh: String = "High"
    override val qualityLossless: String = "Lossless"
    override val btGrantPermissionHint: String = "Tap for battery"
    override val btBatteryLeftShort: String = "L"
    override val btBatteryRightShort: String = "R"
    override val btBatteryCaseShort: String = "Case"
    override val stereoBalanceTitle: String = "L / R Channel Balance"
    override val stereoBalanceSub: String = "Shift loudness between left and right earbuds"
    override val stereoLeftChannel: String = "Left (L)"
    override val stereoCenterChannel: String = "Center"
    override val stereoRightChannel: String = "Right (R)"
    override val monoAudioTitle: String = "Mono Audio"
    override val monoAudioSub: String = "Downmix stereo into a single channel for one-earbud use"
    override val normalizeVolumeTitle: String = "Volume Normalization"
    override val normalizeVolumeSub: String = "Even out perceived loudness across tracks"
    override val skipSilenceTitle: String = "Skip Silence"
    override val skipSilenceSub: String = "Shorten silent pauses in tracks and podcasts"
    override val audioPitchTitle: String = "Audio Pitch"
    override val skipStepTitle: String = "Quick Skip Step"
    override val miniLuminousGlowTitle: String = "Luminous Frosted Mini-Player"
    override val miniLuminousGlowSub: String = "Opaque iPhone 6-inspired top-lit frosted dock (text stays crisp)"
    override val adaptivePaletteTitle: String = "Artwork Color Palette"
    override val adaptivePaletteSub: String = "Dynamically tint player accents from album cover"
    override val settingsFrostedPlayerTitle: String = "Frosted Player Backdrop"
    override val settingsFrostedPlayerSub: String = "Soft blurred artwork glass and tint behind the full-screen player"
    override val autoPlayBtTitle: String = "Auto-Play on Bluetooth"
    override val autoPlayBtSub: String = "Resume playback automatically when headphones connect"
    override val drivingModeTitle: String = "Driving / Focus Mode"
    override val drivingModeSub: String = "Oversized high-contrast transport buttons inside player"
    override val drivingModeBadge: String = "Driving"
    override val tabAlbums: String = "Albums"
    override val tabArtists: String = "Artists"
    override val tabFolders: String = "Folders"
    override val sortLabel: String = "Sort"
    override val sortDateAdded: String = "Recent"
    override val sortTitle: String = "Title"
    override val sortArtist: String = "Artist"
    override val sortDuration: String = "Duration"
    override val sortMostPlayed: String = "Most Played"
    override val sortHiRes: String = "Hi-Res"
    override val filterLibraryHint: String = "Filter library..."
    override val selectedCountSuffix: String = "selected"
    override val batchSelectMode: String = "Select"
    override val batchDone: String = "Done"
    override val batchLike: String = "Like"
    override val batchQueue: String = "Queue"
    override val batchDelete: String = "Delete"
    override val smartMixRecentAdded: String = "Recently Added"
    override val smartMixForgottenGems: String = "Forgotten Gems"
    override val smartMixNightChill: String = "Night Chill"
    override val editTrackMenu: String = "Edit Tags & Art"
    override val editTrackTitle: String = "Track & Cover Editor"
    override val editTrackTitleLabel: String = "Track Title"
    override val editTrackArtistLabel: String = "Artist"
    override val editTrackAlbumLabel: String = "Album"
    override val editTrackGenreLabel: String = "Genre"
    override val editTrackPickCoverBtn: String = "Pick New Cover Art"
    override val shareQuoteMenu: String = "Share Lyrics Quote"
    override val shareQuoteChooser: String = "Share song quote"
    override val bookmarksTitle: String = "Timestamp Bookmarks"
    override val addBookmarkBtn: String = "Save Current Moment"
    override val bookmarkEmptyHint: String = "No bookmarks yet. Save favorite moments along the timeline!"
    override val bookmarkSavedMsg: String = "Timestamp saved to bookmarks"
    override val bookmarkLabelPrefix: String = "Moment"
    override val statsInsightsTitle: String = "Listening Insights"
    override val statsOverviewSub: String = "Your audio collection & listening breakdown"
    override val statsTopArtists: String = "Top Artists"
    override val statsFormatsBreakdown: String = "Audio Formats"
    override val statsLosslessShare: String = "Lossless Share"
    override val backupSectionTitle: String = "JSON Backup & Restore"
    override val backupExportBtn: String = "Export JSON"
    override val backupImportBtn: String = "Import JSON"
    override val backupSub: String = "Back up or restore playlists, likes, lyrics, and DSP settings"
    override val playlistSearchHint: String = "Filter playlist..."
    override val playlistEditTitle: String = "Edit Playlist"
    override val playlistAddTracksBtn: String = "Add Tracks"
    override val playlistAddTracksTitle: String = "Add Tracks to Playlist"
    override val playlistEditBtn: String = "Edit"
    override val wrappedBannerTitle: String = "Volna Wrapped"
    override val wrappedBannerSubtitle: String = "Your listening hours, top tracks, and sound persona"
    override val wrappedOpenBtn: String = "Open Recap"
    override val wrappedHoursListened: String = "spent with music"
    override val wrappedTracksDiscovered: String = "unique tracks"
    override val wrappedTopArtistLabel: String = "Artist of the Year"
    override val wrappedTopTracksLabel: String = "Your Top Songs"
    override val wrappedSoundDnaLabel: String = "Your Sound DNA"
    override val wrappedPeakTimeLabel: String = "Peak Listening"
    override val wrappedPersonaTitle: String = "Your Audio Persona"
    override val wrappedPersonaNightOwl: String = "Midnight Listener"
    override val wrappedPersonaNightOwlDesc: String = "Your favorite waves come alive after dark."
    override val wrappedPersonaAudiophile: String = "Hi-Res Audiophile"
    override val wrappedPersonaAudiophileDesc: String = "You gravitate toward pure lossless depth and crisp details."
    override val wrappedPersonaMorningWave: String = "Morning Wave"
    override val wrappedPersonaMorningWaveDesc: String = "You start every morning tuned to your favorite rhythm."
    override val wrappedPersonaMeloman: String = "Sound Explorer"
    override val wrappedPersonaMelomanDesc: String = "Your collection blends moods, genres, and vibrant beats."
    override val wrappedShareBtn: String = "Share Recap"
    override val wrappedEmptyHint: String = "Listen to a few tracks to build your personal year in review!"
    override val lyricsModeSynced: String = "Synced"
    override val lyricsModeStatic: String = "Static"
    override val lyricsImmersiveTitle: String = "Immersive lyrics mode"
    override val lyricsImmersiveSub: String = "Auto-hide top bar and controls when tapping lyrics"
    override val lyricsImmersiveOn: String = "Immersive"
    override val lyricsImmersiveOff: String = "Standard"
    override val splitPlayerDockCd: String = "Hide split player pane"
    override val splitPlayerExpandCd: String = "Expand full screen"
    override val settingsCatCapabilitiesTitle: String = "Device Capabilities"
    override val settingsCatCapabilitiesSub: String = "Audio outputs, DAC sample rates, Spatializer, and hardware codecs"
    override val settingsExcludedFoldersTitle: String = "Excluded Folder Filters"
    override val settingsExcludedFoldersSub: String = "Skip scanning directories matching any keyword below"
    override val settingsAddHintPlaceholder: String = "e.g. Ringtones, Alarms"
    override val settingsMinTracksAlbumTitle: String = "Min tracks per album"
    override val settingsMinTracksAlbumSub: String = "Hide single-track entries in the Albums tab"
    override val settingsCoverCacheLimitTitle: String = "Cover art cache limit"
    override val settingsCoverCacheLimitSub: String = "Maximum disk cache size for artwork thumbnails"
    override val settingsAutoScanLrcTitle: String = "Auto-scan .lrc lyrics"
    override val settingsAutoScanLrcSub: String = "Match sibling .lrc files next to your audio tracks"
    override val settingsRescanAllBtn: String = "Full Rescan & .LRC"
    override val settingsRebuildDbBtn: String = "Rebuild & Prune Index"
    override val settingsKeepPlayingTaskTitle: String = "Keep playing on swipe close"
    override val settingsKeepPlayingTaskSub: String = "Continue audio service when dismissing app from recents"
    override val settingsBatteryOptTitle: String = "Background battery policy"
    override val settingsBatteryOptSub: String = "Disable battery throttling so playback never cuts out"
    override val settingsBatteryOptBtn: String = "Open System"
    override val settingsPersistShuffleTitle: String = "Persist shuffle mode"
    override val settingsPersistShuffleSub: String = "Remember shuffle toggle across app restarts"
    override val settingsQueueHistoryTitle: String = "Show queue history"
    override val settingsQueueHistorySub: String = "Display already played tracks above current track"
    override val settingsResumeBtReconnectTitle: String = "Resume on headset reconnect"
    override val settingsResumeBtReconnectSub: String = "Honor auto-play when Bluetooth audio reconnects"
    override val settingsSmoothCornersTitle: String = "Smooth rounded corners"
    override val settingsSmoothCornersSub: String = "Expressive Pixel-style corner geometry across cards"
    override val settingsShowScrollbarTitle: String = "List scrollbar indicator"
    override val settingsShowScrollbarSub: String = "Show subtle vertical position track in long lists"
    override val settingsPlayerFileInfoTitle: String = "Show codec pill in player"
    override val settingsPlayerFileInfoSub: String = "Display format, sample rate, and bitrate under track info"
    override val settingsCollageTemplateTitle: String = "Home Collage Style"
    override val settingsCollageTemplateSub: String = "Artwork showcase template at the top of Home"
    override val settingsAutoSwitchCollageTitle: String = "Auto-vary collage template"
    override val settingsAutoSwitchCollageSub: String = "Adapt showcase layout subtly to time of day"
    override val collageCosmicSwirl: String = "Cosmic Swirl"
    override val collageVinylStack: String = "Vinyl Stack"
    override val collageWaveMosaic: String = "Wave Mosaic"
    override val collageBentoGrid: String = "Bento Grid"
    override val settingsNavBarStyleTitle: String = "Navigation Bar Style"
    override val settingsNavBarStylePill: String = "Floating Pill"
    override val settingsNavBarStyleDefault: String = "Standard Bar"
    override val settingsNavBarCompactTitle: String = "Compact navigation bar"
    override val settingsNavBarCompactSub: String = "Sleeker bottom bar height for phones and tablets"
    override val settingsNavBarRadiusTitle: String = "Navigation corner radius"
    override val settingsDefaultStartTabTitle: String = "Default startup tab"
    override val settingsLibraryGridFoldersTitle: String = "Grid layout for Folders"
    override val settingsLibraryGridFoldersSub: String = "Show Library Folders as multi-column cards"
    override val settingsBackGestureFoldersTitle: String = "Back gesture switches Library tab"
    override val settingsBackGestureFoldersSub: String = "Return to Playlists tab before exiting Library"
    override val settingsTapBgDismissTitle: String = "Tap scrim dismisses player"
    override val settingsTapBgDismissSub: String = "Tap outside expanded player sheet to collapse"
    override val settingsCapabilitiesOutputs: String = "Audio Output Devices"
    override val settingsCapabilitiesCodecs: String = "Hardware & System Codecs"
    override val settingsCapabilitiesSpatial: String = "Spatial Audio (Spatializer)"
    override val settingsCapabilitiesHardware: String = "Hardware"
    override val settingsCapabilitiesSoftware: String = "Software"
    override val settingsCapabilitiesRefreshBtn: String = "Refresh"
    override val settingsNavTransitionTitle: String = "Tab transition animation"
    override val settingsNavTransitionSub: String = "Smooth page effect when switching between Home, Search, and Library"
    override val navTransitionFade: String = "Fade"
    override val navTransitionSlide: String = "Slide"
    override val navTransitionScale: String = "Scale"
    override val settingsCoverStyleTitle: String = "Player artwork geometry"
    override val settingsCoverStyleSub: String = "Includes spinning turntable vinyl while audio plays"
    override val coverStyleRounded: String = "Rounded"
    override val coverStyleVinyl: String = "Vinyl"
    override val coverStyleCircle: String = "Circle"
    override val coverStyleSquircle: String = "Squircle"
    override val settingsLyricsFontTitle: String = "Lyrics font size"
    override val settingsLyricsFontSmall: String = "Compact"
    override val settingsLyricsFontNormal: String = "Normal"
    override val settingsLyricsFontLarge: String = "Large"
    override val settingsLyricsCenteredTitle: String = "Center-align lyrics"
    override val settingsLyricsCenteredSub: String = "Center lyric lines in the synced lyrics view"
    override val settingsMiniProgressTitle: String = "Mini-player progress line"
    override val settingsMiniProgressSub: String = "Show subtle playback progress bar below mini controls"
    override val settingsKeepScreenOnTitle: String = "Keep screen awake in player"
    override val settingsKeepScreenOnSub: String = "Prevent screen sleep while reading lyrics or driving"
    override val settingsDefaultSpeedTitle: String = "Default playback speed"
    override val settingsShakeToSkipTitle: String = "Shake to skip track"
    override val settingsShakeToSkipSub: String = "Skip to next track with a gentle shake gesture"
    override val settingsSwipeCoverSkipTitle: String = "Swipe artwork to change track"
    override val settingsSwipeCoverSkipSub: String = "Swipe left or right on the full player album cover"
    override val settingsClearHistoryTitle: String = "Search & recent history"
    override val settingsClearHistorySub: String = "Clear recent search chips without deleting tracks"
    override val settingsClearHistoryBtn: String = "Clear"
    override val settingsResetDspBtn: String = "Reset EQ & DSP to flat"
    override val settingsResetDspSub: String = "Restore L/R balance, loudness, pitch, and bands to default"
    override val lyricsJumpToActiveBtn: String = "Sync to current"
    override val settingsAccentPaletteTitle: String = "Accent Palette"
    override val settingsAccentPaletteSub: String = "Choose a curated color mood or system Material You"
    override val paletteDynamic: String = "Dynamic"
    override val paletteOcean: String = "Ocean"
    override val paletteEmerald: String = "Emerald"
    override val paletteSunset: String = "Sunset"
    override val paletteViolet: String = "Violet"
    override val settingsGlassOpacityTitle: String = "Frosted Glass Opacity"
    override val settingsGlassOpacitySub: String = "Balance frosted blur translucency on mini-player and docks"
    override val settingsWidgetAppearanceTitle: String = "Home Widget Appearance"
    override val settingsWidgetAppearanceSub: String = "Background color preset and transparency for home widgets"
    override val widgetMatchApp: String = "Match App"
    override val widgetObsidian: String = "Obsidian"
    override val widgetOcean: String = "Ocean"
    override val widgetEmerald: String = "Emerald"
    override val widgetFrost: String = "Frost"
    override val settingsWidgetOpacityLabel: String = "Widget Opacity"
    override val settingsCrossfadeCurveTitle: String = "Crossfade Volume Curve"
    override val crossfadeCurveSCurve: String = "S-Curve"
    override val crossfadeCurveLinear: String = "Linear"
    override val crossfadeCurveLog: String = "Logarithmic"
    override val sleepTimerFadeOutTitle: String = "Smooth 10s fade-out"
    override val sleepTimerFadeOutSub: String = "Gently lower volume over the final 10 seconds before pause"
    override val eqDeviceProfilesTitle: String = "Audio Output Profiles"
    override val eqSaveForDeviceBtn: String = "Save for this device"
    override val eqProfileSavedBadge: String = "Auto-EQ"
    override val eqDeleteProfileCd: String = "Delete profile"
    override val batchEditTagsTitle: String = "Batch Tag Editor"
    override val batchEditTagsSub: String = "Leave any field blank to keep each track's existing value"
    override val batchEditApplyBtn: String = "Apply"
    override val batchEditKeepHint: String = "Keep existing"
    override val versionDialogTitle: String = "Volna Audio Client"
    override val versionBuildLabel: String = "Build Version"
    override val versionEngineLabel: String = "Engine: Media3 ExoPlayer • 64-bit DSP • Hi-Res FLAC"
    override val versionOkBtn: String = "Got it"
    override val wrappedDismissCd: String = "Dismiss banner"
    override val abLoopSetABtn: String = "Point A"
    override val abLoopSetBBtn: String = "Point B"
    override val abLoopActiveBtn: String = "Loop A–B"
    override val abLoopClearCd: String = "Clear A–B loop"
    override val appBetaBadge: String = "Volna • Beta"
    override val onboardingTitle: String = "Welcome to Volna"
    override val onboardingSubtitle: String = "An expressive Hi-Res player for your local tracks and Spotify collection"
    override val onboardingLocalTitle: String = "Local Music Library"
    override val onboardingLocalSub: String = "Choose a folder with FLAC, MP3, OGG, WAV files or add tracks individually"
    override val onboardingSpotifyTitle: String = "Spotify Account (Optional)"
    override val onboardingSpotifySub: String = "Enter your own Spotify Client ID for OAuth PKCE login, or skip for now"
    override val onboardingClientIdLabel: String = "Spotify Client ID"
    override val onboardingClientIdHint: String = "e.g. a1b2c3d4e5..."
    override val onboardingRedirectHint: String = "Spotify Dashboard Redirect URI: volna://spotify-callback"
    override val onboardingSaveIdBtn: String = "Save ID"
    override val onboardingClearIdBtn: String = "Clear"
    override val onboardingSkipBtn: String = "Skip"
    override val onboardingStartBtn: String = "Start Listening"
    override val settingsCustomClientIdTitle: String = "Custom Spotify Client ID"
    override val settingsCustomClientIdSub: String = "Use your own Spotify Developer Dashboard Client ID for OAuth PKCE login"
    override val settingsOpenWelcomeBtn: String = "Welcome Screen"
    override val settingsOpenWelcomeSub: String = "Reopen initial folder & Spotify setup"
    override val settingsSecScanning: String = "Scanning & Folders"
    override val settingsSecFilters: String = "Filters & Collection Cache"
    override val settingsSecTheme: String = "Theme & Palette"
    override val settingsSecNavigation: String = "Navigation & Motion"
    override val settingsSecCollage: String = "Collage & Player Artwork"
    override val settingsSecGlassLyrics: String = "Glass Effects & Lyrics"
    override val settingsSecPlaybackAudio: String = "Stream & Timing"
    override val settingsSecPlaybackQueue: String = "Queue & Background"
    override val settingsSecPlaybackDsp: String = "Audio Engine & Offline"
    override val settingsSecBehaviorControls: String = "Gestures, Screen & Feedback"
    override val wrappedPillTitle: String = "Year Wrapped"
    override val dailyMixShuffleCd: String = "Shuffle daily mix"
    override val addBtn: String = "Add"
    override val versionBetaBadge: String = "Beta"
    override val settingsPlaylistCoverZoomTitle: String = "Scale playlist artwork on pause"
    override val settingsPlaylistCoverZoomSub: String = "Smoothly shrink playlist cover while music is paused"
    override val spotifyEnterClientIdTitle: String = "Connect Spotify"
    override val spotifySaveAndConnectBtn: String = "Save & Connect"
    override val capabilitiesDacLabel: String = "Max DAC Rate"
    override val capabilitiesLowLatencyLabel: String = "Low-Latency"
    override val storageStatusLabel: String = "Cached streams & offline files"
    override val aboutEngineTitle: String = "Playback Engine"
    override val aboutChannelLabel: String = "Release Channel"
    override val aboutFormatsTitle: String = "Supported Containers"
    override val settingsScanDeviceBtn: String = "Scan device audio"
    override val lyricsFindOnlineBtn: String = "Find lyrics"
    override val lyricsSearchingOnline: String = "Searching..."
    override val lyricsOnlineNotFound: String = "Lyrics not found online"
    override val lyricsOnlineFound: String = "Lyrics loaded online"
    override val btSheetDeviceTitle: String = "Audio Output & Buds"
    override val btSheetCodecLabel: String = "Output path"
    override val btSheetBatteryTitle: String = "Battery status"
    override val btSheetProfileCardTitle: String = "Device Sound Profile"
    override val btSheetNoProfileHint: String = "Save an EQ curve to auto-apply whenever this device connects"
    override val btSheetOpenEqBtn: String = "Equalizer"
    override val btSheetOpenSettingsBtn: String = "Bluetooth Settings"
    override val btSheetRefreshBtn: String = "Refresh"

    override val confirmDeleteBtn: String = "Delete"
    override val confirmClearBtn: String = "Clear"
    override val confirmResetBtn: String = "Reset"
    override val confirmRemoveBtn: String = "Remove"
    override val deleteTrackConfirmTitle: String = "Delete this track?"
    override val deleteTrackConfirmMsg: String = "This track will be removed from your Volna library and offline cache."
    override val deleteBatchConfirmTitle: String = "Delete selected tracks?"
    override val deleteBatchConfirmMsg: String = "All selected tracks will be removed from your Volna collection."
    override val deletePlaylistConfirmTitle: String = "Delete playlist?"
    override val deletePlaylistConfirmMsg: String = "This playlist will be permanently deleted. Your audio files stay safe."
    override val clearQueueConfirmTitle: String = "Clear upcoming queue?"
    override val clearQueueConfirmMsg: String = "All queued tracks after the current song will be removed."
    override val clearCacheConfirmTitle: String = "Clear offline cache?"
    override val clearCacheConfirmMsg: String = "Cached streams and offline copies will be removed from storage."
    override val clearHistoryConfirmTitle: String = "Clear search history?"
    override val clearHistoryConfirmMsg: String = "Recent search chips will be cleared without removing any tracks."
    override val resetDspConfirmTitle: String = "Reset EQ & DSP?"
    override val resetDspConfirmMsg: String = "Equalizer bands, L/R balance, bass boost, and loudness will return to flat."
    override val purgeDemoConfirmTitle: String = "Delete built-in demo tracks?"
    override val purgeDemoConfirmMsg: String = "Preloaded demonstration tracks will be removed from your library."
    override val removeFolderConfirmTitle: String = "Stop watching folder?"
    override val removeFolderConfirmMsg: String = "Volna will no longer auto-scan new audio files from this folder."
    override val deleteEqProfileConfirmTitle: String = "Delete device profile?"
    override val deleteEqProfileConfirmMsg: String = "Saved equalizer settings for this audio output will be removed."
    override val toastEqChanged: String = "Audio & EQ updated"
    override val toastSettingUpdated: String = "Preference saved"
    override val toastThemeUpdated: String = "Appearance updated"
    override val toastProfileRemoved: String = "Device profile removed"
    override val toastFolderRemoved: String = "Folder removed from auto-scan"
    override val toastQueueCleared: String = "Upcoming queue cleared"
    override val undoBtn: String = "Undo"
    override val swipeQueueNextLabel: String = "Play next"
    override val swipeFavoriteLabel: String = "Favorite"
    override val settingsVisualizerTitle: String = "Player Audio Visualizer"
    override val settingsVisualizerSub: String = "Live audio-reactive waves integrated right into the seekbar"
    override val settingsVisualizerStyleTitle: String = "Visualizer Style"
    override val vizStyleWave: String = "Waves"
    override val vizStyleBars: String = "Spectrum"
    override val vizStyleAurora: String = "Aurora"
    override val settingsMotionBlurTitle: String = "Motion Blur Transitions"
    override val settingsMotionBlurSub: String = "Subtle cinematic blur during screen switches and gestures (Android 12+)"
    override val storageTotalUsedLabel: String = "Used by Volna"
    override val storageOfflineAudioLabel: String = "Offline Audio"
    override val storageBundledAudioLabel: String = "Demo Audio"
    override val storageCoverCacheLabel: String = "Cover Cache"
    override val storageDatabaseLabel: String = "Library DB"
    override val storageClearCoversBtn: String = "Clear Covers"
    override val storageClearCoversConfirmTitle: String = "Clear artwork cache?"
    override val storageClearCoversConfirmMsg: String = "Cached album thumbnails will be removed and reloaded automatically as needed."
    override val storageTracksCountLabel: String = "files"
    override val aboutInteractiveShapesHint: String = "Tap any expressive shape to morph it"
    override val aboutArchitectureTitle: String = "Architecture & Stack"
    override val onboardingCapabilitiesTitle: String = "What Volna Can Do"
    override val onboardingCap1Title: String = "Hi-Res Engine & 64-bit DSP"
    override val onboardingCap1Sub: String = "FLAC, WAV, OPUS, OGG, MP3, 5-band EQ, Bluetooth profiles, and synced .lrc lyrics."
    override val onboardingCap2Title: String = "Smart Library & Expressive UI"
    override val onboardingCap2Sub: String = "Watched folders, batch tag editing, Wrapped recap, and fluid Material 3 Expressive motion."
    override val onboardingLimitationsTitle: String = "Spotify & Access Notes"
    override val onboardingLim1Text: String = "Spotify login requires your own Developer Client ID via OAuth PKCE. Local Hi-Res playback works 100% offline."
    override val onboardingLim2Text: String = "Offline downloads apply to your local files and Spotify tracks that provide an audio stream preview."
    override val onboardingSpotifyGuideTitle: String = "1-Minute Spotify Client ID Setup"
    override val onboardingSpotifyStep1: String = "1. Open developer.spotify.com/dashboard and choose Create app."
    override val onboardingSpotifyStep2: String = "2. Set Redirect URI to exact value: volna://spotify-callback"
    override val onboardingSpotifyStep3: String = "3. Copy the generated Client ID and paste it below."
    override val onboardingCopyRedirectBtn: String = "Copy URI"
    override val onboardingCopiedToast: String = "Copied: volna://spotify-callback"
    override val onboardingNextBtn: String = "Next"
    override val onboardingBackBtn: String = "Back"
    override val onboardingPageWelcomeLabel: String = "Welcome"
    override val onboardingPageLocalLabel: String = "Library"
    override val onboardingPageSpotifyLabel: String = "Spotify"
    override val onboardingPageReadyLabel: String = "Sound"
    override val profileEditBtn: String = "Edit"
    override val profileEditTitle: String = "Edit Profile"
    override val profileNameLabel: String = "Display Name"
    override val profileNameHint: String = "e.g. Alex"
    override val profilePickPhotoBtn: String = "Choose Photo"
    override val profileRemovePhotoBtn: String = "Remove Photo"
    override val profileSaveBtn: String = "Save"
    override val profileSavedToast: String = "Profile updated"
    override val filterResetBtn: String = "Reset filter"
    override val onboardingAudioPermTitle: String = "Device Audio Access"
    override val onboardingAudioPermGranted: String = "Audio library access granted"
    override val onboardingAudioPermBtn: String = "Allow & Scan"
    override val onboardingSpotifyDevHint: String = "4. Add your Spotify email in Dashboard → User Management (required in Dev Mode)."
}

fun resolveAppStrings(languagePref: String): AppStrings {
    return when (languagePref) {
        "en" -> EnglishStrings
        "ru" -> RussianStrings
        else -> if (Locale.getDefault().language == "ru") RussianStrings else EnglishStrings
    }
}

val LocalAppStrings: ProvidableCompositionLocal<AppStrings> = compositionLocalOf { RussianStrings }

@Composable
fun rememberAppStrings(): AppStrings = LocalAppStrings.current
