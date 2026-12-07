# Tadami iOS Porting Plan (`PORTING_PLAN.md`)

**Upstream:** `andarcanum/Tadami-Aniyomi-fork`
**Fork:** `benjamin-brinkerhoff/Tadami-Aniyomi-fork`
**Branch:** `ios-port`
**Target Architecture:** Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP) with Swift/UIKit/Metal interop (`UIKitView`, `libmpv`/`MPVKit`, `WKWebView`/`JavaScriptCore`, `AVSpeechSynthesizer`, `WidgetKit`).
**Parity Requirement:** Strict 1:1 visual, behavioral, data, achievement, and Easter egg parity with Android Tadami, while keeping `./gradlew assembleDebug` green at every phase.

---

## 1. Repository & Module Audit

| Module | Main Source Files | `android.*` Import Files | Current KMP Status | iOS Porting Strategy |
| :--- | :---: | :---: | :--- | :--- |
| `:app` | 2,452 `.kt` | 645 | Android-only | Split into shared CMP `:shared` (`commonMain` + `androidMain` + `iosMain`) and thin platform entry points (`:app` Android, `iosApp/` SwiftUI+UIKit host). |
| `:domain` | 434 `.kt` | 1 | JVM/Android | Convert to KMP (`commonMain`); remove 1 `Context`/SAF leak (`UniFile`) via `expect/actual` file handle abstraction. |
| `:data` | 174 `.kt`, 97 `.sq` | 17 | Android library | Convert to KMP (`commonMain` + `androidMain` + `iosMain`); migrate all 4 SQLDelight DBs (`Database`, `AnimeDatabase`, `NovelDatabase`, `AchievementsDatabase`) to `NativeSqliteDriver` on iOS. |
| `:core:common` | 72 `.kt` | 23 | Android library | Convert to KMP; replace `OkHttp`/`Jsoup`/`WebView`/`UniFile`/`SharedPreferences`/`QuickJS` with `expect/actual` abstractions (`Ktor` or bridged HTTP, `KSoup`, `WKWebView`, `NSFileManager`/`okio`, `NSUserDefaults`, `JavaScriptCore`). |
| `:core:archive` | 8 `.kt` | 4 | Android library | Convert to KMP; replace `libarchive` Android AAR + `UniFile` with C-interop `libarchive` (or `ZIPFoundation`/libarchive XCFramework) on iOS (`EPUB`, `CBZ`, `CBR`, `7z`). |
| `:core:subscaleview` | 14 `.kt` | 9 | Android View | Keep on Android; implement native iOS tiled deep-zoom manga canvas (`CATiledLayer` + `UIScrollView` or Metal-backed CMP tile renderer) with identical zoom/pan/crop-border behavior. |
| `:core-metadata` | 5 `.kt` | 0 | Pure Kotlin | Direct KMP `commonMain` target (zero Android dependencies). |
| `:source-api` | 119 `.kt` | 6 | **Already KMP** (`commonMain` + `androidMain`) | Add `iosArm64` / `iosSimulatorArm64` targets; replace `Injekt`/`OkHttp`/`Jsoup`/`SharedPreferences` in `androidMain` with KMP equivalents and plug in iOS extension runtime. |
| `:source-local` | 37 `.kt` | 13 | **Already KMP** (`commonMain` + `androidMain`) | Add iOS targets; implement `iosMain` local file system (`LocalMangaSource`, `LocalAnimeSource`, `LocalNovelSource`, EPUB/FB2/CBZ/MP4/MKV) using `NSFileManager` + Files app document picker. |
| `:presentation-core` | 50 `.kt` | 5 | Android Compose | Migrate to Compose Multiplatform (`commonMain`); replace 5 Android-only imports (haptics, window insets, `Context` helpers) with `expect/actual`. |
| `:presentation-widget` | 19 `.kt` | 12 | AndroidX Glance | Keep Glance on Android; build native Swift `WidgetKit` extension in `iosApp` backed by App Group shared SQLite/JSON snapshot for 1:1 widget parity. |
| `:i18n` | 134 `.xml` | 0 | **moko-resources** (`0.26.1`) | Already uses `dev.icerock.moko:resources` — enable iOS targets directly to share all localized strings. |
| `:i18n-aniyomi` | 90 `.xml` | 0 | **moko-resources** (`0.26.1`) | Enable iOS targets directly to share all Tadami/Aniyomi/Aurora/Achievement/Easter egg strings. |
| `:macrobenchmark` | 4 `.kt` | 1 | Android-only | Keep Android-only (iOS uses XCTest performance metrics if needed). |
| `private-modules` (`:private-gemini-bridge`) | Not in repo | — | Optional local.properties hook | Preserve optional Gradle hook in `settings.gradle.kts` without breaking public/iOS builds. |

### Already Multiplatform-Ready Libraries in Repo
`Kotlin 2.4.21`, `kotlinx.coroutines 1.11.0`, `kotlinx.serialization 1.12.0` (JSON + Protobuf), `SQLDelight 2.4.1`, `Coil 3.6.3`, `Voyager 1.1.0-beta03`, `moko-resources 0.26.1`, `Haze 2.0.1`, `multiplatform-markdown-renderer 0.46.0`, `reorderable 3.1.0`, `Okio 3.18.2`.

---

## 2. Explicit Android-Only Dependency Audit

| Category | Modules & File Count | Concrete Android APIs Found | iOS Native / KMP Replacement |
| :--- | :--- | :--- | :--- |
| **DI (`Injekt`)** | `app` (597), `source-api` (9), `data` (3), `source-local` (2), `presentation-widget` (2) | `uy.kohesive.injekt.*` (JVM-only fork `mihonapp:injekt`) | Provide a KMP `commonMain` source-compatible `Injekt` facade (backed by Koin or lightweight KMP registry) so 600+ call sites compile unchanged on Android & iOS. |
| **`Context` & `SharedPreferences`** | `app` (299 + 19), `core/common` (16 + 2), `source-local` (12), `source-api` (4 + 4), `data` (2 + 3) | `android.content.Context`, `SharedPreferences`, `androidx.preference` | `expect/actual` `PreferenceStore` backed by `NSUserDefaults` (and Keychain for auth tokens), preserving exact preference keys (including frozen Easter egg keys). |
| **Extension Loading (`PackageManager` & `DexClassLoader`)** | `app` (15 + 4), `core/common` (1) | `PackageManager`, `DexClassLoader`, `PathClassLoader`, `Shizuku`, `Dhizuku`, `PackageInstaller` | **Cannot execute `.dex`/`.apk` on iOS.** Replaced by iOS `source-api` runtime (see Section 6). |
| **Networking & HTML Parsing** | `app` (152), `core/common` (18), `source-api` (8), `data` (2), `source-local` (2) | `okhttp3.*` (Brotli, DoH, Zstd), `org.jsoup.*`, `Conscrypt` | `Ktor Client` (`Darwin` engine on iOS, `OkHttp` on Android) behind `NetworkHelper` + `Ksoup` (`com.fleeksoft.ksoup`) for HTML/CSS selector parity. |
| **WebView & Cloudflare / JS** | `app` (21), `core/common` (6), `app` JS runtime (2) | `android.webkit.WebView`, `CookieManager`, `app.cash.quickjs:quickjs-android:0.9.2` | `WKWebView` + `WKHTTPCookieStore` (Cloudflare bypass & novel reader web mode) and native `JavaScriptCore` (`JSContext`) for LNReader JS plugins. |
| **Background Work & Services** | `app` (31 WorkManager, 47 Notification/Service) | `androidx.work.WorkManager`, `NotificationCompat`, `ForegroundInfo`, `NovelTtsPlaybackService` | `BGTaskScheduler` (`BGAppRefreshTask`, `BGProcessingTask`), `UNUserNotificationCenter`, and iOS `AVAudioSession` background audio + `MPNowPlayingInfoCenter` for TTS & downloads. |
| **Anime Video Player** | `app` (20 MPV, 4 Media3/ExoPlayer) | `tadami-mpv-lib` (`is.xyz.mpv.MPVLib`), `AniyomiMPVView`, `androidx.media3:media3-exoplayer` | `MPVKit` (`libmpv` XCFramework with MoltenVK/Metal, libass, FFmpeg, Anime4K GLSL shaders) wrapped in `UIKitView`, with `AVPlayer` fallback. |
| **Manga Reader & Legacy Views** | `app` (71 Views/Activities), `core/subscaleview` (9) | `ReaderActivity`, `SubsamplingScaleImageView`, `PhotoView`, `DirectionalViewPager`, `FlexibleAdapter`, `ImageDecoder` | Native iOS/Compose reader host preserving LTR, RTL, Vertical, Webtoon, Continuous Vertical, double-page spread, crop borders, zoom, and custom gestures. |
| **Novel TTS** | `app` (4) | `android.speech.tts.TextToSpeech`, `AudioManager` focus, `NovelTtsPlaybackService` | `AVSpeechSynthesizer` + `AVAudioSession` + `MPRemoteCommandCenter` (lock screen/Control Center controls, word-range highlight callbacks, sleep timer). |
| **Shaders & Blur (`AGSL` / `RenderEffect`)** | `app` (22) | `android.graphics.RuntimeShader`, `RenderEffect`, `ShaderBrush` (Aurora Event Horizon, GlitchStack, InkWater, RiftCorrupt, WeepingVoid, AuroraShaders, LatticeFx, ReaderRenderEffects, ColorFilterPage) | **Skiko `org.jetbrains.skia.RuntimeEffect` (SkSL)** — Compose Multiplatform on iOS uses Skia/Metal, so AGSL shaders port nearly 1:1 to SkSL (`RuntimeEffect.makeForShader`) with identical uniforms and animations! Haze 2.0.1 natively supports iOS Skia blur. |
| **Storage & SAF** | `app` (41), `source-local` (22), `core/common` (5), `core/archive` (3), `domain` (1) | `UniFile`, `DocumentFile`, `ACTION_OPEN_DOCUMENT`, `StorageManager` | `NSFileManager` sandbox (`Documents/`, `Caches/`) + `UIDocumentPickerViewController` with security-scoped bookmarks (`startAccessingSecurityScopedResource`). |
| **Cloud Sync & Auth** | `app` (2 Drive, 2 Biometric) | `com.google.api.services.drive`, `GoogleSignIn`, `androidx.biometric` | Google Drive REST v3 via `Ktor` + `ASWebAuthenticationSession` OAuth2 PKCE; Face ID / Touch ID via `LocalAuthentication` (`LAContext`). |
| **Database Driver** | `app` (1) | `AndroidSqliteDriver`, `RequerySQLiteOpenHelperFactory` | `app.cash.sqldelight:native-driver` (`NativeSqliteDriver`) for all 4 databases (`tachiyomi.db`, `anime.db`, `novel.db`, `achievements.db`). |

---

## 3. Complete Achievements System Audit

- **Definitions Source:** `app/src/main/assets/achievements/achievements.json` — **116 total achievements** across 5 categories and 10 rule types:
  - **Categories:** `manga` (10), `novel` (11), `anime` (9), `both` (67), `secret` (19).
  - **Types:** `event` (11), `quantity` (24), `diversity` (8), `streak` (4), `library` (7), `meta` (14), `balanced` (12), `time_based` (3), `feature_based` (17), `secret` (16).
  - **Notable Special / Rank / Secret IDs:** `rank_up_1`..`rank_up_10` (XP thresholds 100 → 250,000), `trinity_initiate/master/legend`, `event_horizon_cartographer`, `reading_immersion_bronze/silver/gold/platinum`, `anime_novel_hybrid_bronze/silver/gold`, `cross_media_champion_bronze/silver/gold`, `save_5_quotes`, `persistent_clicker`, `secret_hall_unlocked`, `time_paradox`, `void_broadcast_unlocked`, `aurora_heart`, `lattice_resonance`, `crystal_memorial_v1`, plus 14 anime/manga trope secrets (`secret_crybaby`, `secret_harem_king`, `secret_isekai_truck`, `secret_chad`, `secret_shonen`, `secret_deku`, `secret_eren`, `secret_lelouch`, `secret_saitama`, `secret_jojo`, `secret_onepiece`, `secret_goku`, `secret_shadow_monarch`, `secret_weeb_awakening`).
- **Event Bus & Triggers (`domain/.../AchievementEvent.kt`):** `ChapterRead`, `NovelChapterRead`, `EpisodeWatched`, `LibraryAdded`, `LibraryRemoved`, `MangaCompleted`, `AnimeCompleted`, `NovelCompleted`, `SessionEnd`, `AppStart`, and `FeatureUsed` (`SEARCH`, `ADVANCED_SEARCH`, `FILTER`, `DOWNLOAD`, `BACKUP`, `RESTORE`, `SETTINGS`, `STATS`, `THEME_CHANGE`, `LOGO_CLICK`, `SECRET_HALL_UNLOCKED`, `QUOTE_SAVED`).
- **Persistence:** Dedicated SQLDelight DB `achievements.db` (`AchievementsDatabase`: `achievementsQueries`, `achievementProgressQueries`, `activityLogQueries`, `userProfileQueries`, `crystalMemorialQueries`) + Protobuf backup fields (`@ProtoNumber(600..604)` in `Backup.kt`).
- **UI & Unlockables:** `AchievementScreen`, `AchievementUnlockBanner`, `AchievementGroupNotification`, `AchievementHeatmapCard`, `AchievementDetailDialog`, `AchievementStatsComparison`, `SettingsTreasuryScreen` (unlockable themes, navbar styles, nickname badges, shader effects), and localized text resolution via `AchievementTextResolverImpl` (`i18n-aniyomi`).

---

## 4. Complete Easter Eggs & Secret Systems Audit

All **6 distinct Easter egg systems** found in the repository must be ported intact:

1. **Aurora Heart / Aurora Prime Quest (`aurora_heart`)**
   - **Files:** `eu/kanade/domain/easteregg/aurora/*` (15 files), `eu/kanade/presentation/easteregg/aurora/*` (13 files).
   - **Frozen Persistence Keys (`AuroraPrefKeys.kt` — must stay byte-for-byte identical in `NSUserDefaults`):** Store `"render_pipeline_cache"`, keys `rp_warm`, `rp_pass`, `rp_shader`, `rp_baked`, `rp_blob`, `rp_trace`, `rp_rev`, `rp_frames`, `rp_hdr`, `rp_shown`, `rp_lamp`, `rp_pend`.
   - **Mechanics & UI:** Multi-stage night/echo quest (`AuroraNights`, `AuroraEchoBus`, `AuroraEchoQueue`), interactive `AuroraConstellationPad` + `AuroraRiddleScreen`, `AuroraCodexScreen`, `AuroraUnlockedScreen`, `AuroraShinkaiCinematics`, `AuroraShaders` (AGSL → SkSL), `AuroraSensory` (iOS CoreHaptics).
   - **Rewards:** `AuroraPrimeColorScheme`, `AuroraNavbarCelestial`, `ic_badge_aurora_heart.png`, `ic_reward_navbar_aurora_celestial.png`, `ic_reward_nickname_aurora_crown.png`.
2. **Crystal Memorial Campaign (`crystal_memorial_v1`)**
   - **Files:** `domain/.../easteregg/crystal/*`, `data/.../easteregg/crystal/*`, `app/.../easteregg/crystal/*` (37 presentation + 6 domain files), `app/src/main/assets/easteregg/crystal/*` (`scene.json`, `title_catalog.json`, `knit_v8.png`, `living_corner_v4/v8.svg`, Cormorant Garamond / Great Vibes / Manrope fonts).
   - **Persistence:** `crystal_memorialQueries` in `achievements.db` + `BackupCrystalMemorial` (`@ProtoNumber(604)`).
   - **Mechanics & UI:** Living-corner feline canvas (`CrystalLivingCornerCanvas`), touch/paw trail (`CrystalMemorialTouch`, `CrystalPawsBackground`), `CrystalMemorialAudio` (port via `AVAudioPlayer`), `CrystalCollectionScreen`, `CrystalRewardCeremony`, profile cosmetics.
3. **Lattice Protocol (`lattice_resonance`)**
   - **Files:** `eu/kanade/domain/easteregg/lattice/*` (7 files), `eu/kanade/presentation/easteregg/lattice/*` (10 files).
   - **Persistence:** Store `"render_pipeline"` (`KEY_START_COUNT`, `KEY_SYNTH_DONE`, `KEY_WHISPER_SHOWN`, `KEY_REV`, `KEY_C1..C3`, `KEY_TOPOLOGY`), PBKDF2 vault verification (`LatticeVault` — port PBKDF2 via CommonCrypto `CCKeyDerivationPBKDF` on iOS).
   - **Mechanics & UI:** 3 carriers (`ANIME`, `MANGA`, `NOVEL`), obsidian grid puzzle (`LatticeObsidianBoard`, `LatticeGridScreen`), `LatticeFx` / `LatticeShaders` (AGSL → SkSL), `LatticeRewardsScreen` (`showCircuitNavbar`).
4. **Secret Hall of Fame (`secret_hall_unlocked`)**
   - **Files:** `SecretHallOfFameScreen.kt`, `SecretHallQuery.kt`, `SecretHallSceneConfig.kt`, `app/src/main/assets/local/secret_hall_scene.json`.
   - **Note:** `SecretHallQuery.kt` currently uses JVM `Class.forName` reflection to load `SecretHallGateImpl`; on KMP/iOS replace with direct `expect/actual` or DI binding so it never silently falls back.
5. **About Screen Easter Egg & Hidden Features**
   - **Files:** `AboutEasterEggOverlay.kt`, `AboutEasterEggStateMachine.kt`, `AboutHiddenFeatureConfig.kt`.
   - **Mechanics:** Multi-tap streak on logo (`Idle` → `Primed` → secondary signal → `GlyphRain` → `PageMaterializing` → `PrologueVisible` → `Dismissing`) + `persistent_clicker` (`LOGO_CLICK` ×10).
6. **Reader / Misc Secret Triggers & Hidden Screens**
   - `void_broadcast_unlocked` (triggered in `ReaderActivity.kt`, shader effects `WeepingVoidShader` / `GlitchStackShader` / `RiftCorruptShader` / `RiftDatamosh`, unlocked in `SettingsTreasuryScreen`).
   - `time_paradox` (`TimeParadoxRule.kt`).
   - 14 Secret Achievement Rules (`SecretRules.kt`: `SaitamaRule` = 1 manga + 1 anime + 1 novel, `JojoRule`, `HaremKingRule`, `IsekaiTruckRule`, `CrybabyRule`, etc.) + all 12 `ic_badge_secret_*.png` assets.
   - `ReelsHiddenScreen.kt` (`reels_hidden.sq`).

---

## 5. Aurora UI, Theme Tokens, Animations & Customization Toggles

- **Core Theme & Surface System:** `AuroraTheme.kt` (`AuroraColors` dynamic derivation from any `ColorScheme` + `Aniview` gradients), `AuroraSurfaceTokens.kt`, `AuroraColorScheme.kt`, `AuroraPrimeColorScheme.kt`, `AuroraHeaderIconStyle.kt`, `AuroraAdaptiveLayout.kt` / `AuroraAdaptiveSpec.kt` (iPhone + iPad adaptive layouts).
- **Blur & Shaders:** `AuroraBlurPolicy.kt` (replace Android API 31/low-RAM/Battery Saver checks with iOS `NSProcessInfo.processInfo.isLowPowerModeEnabled` + `UIAccessibility.isReduceTransparencyEnabled`), `AuroraGlassBar.kt`, `AuroraFrostDialog.kt`, `AuroraEventHorizonShader.kt`, `AuroraAsymmetricTabSpring.kt`, `AuroraSpringClick.kt`, `AuroraTitleStagger.kt`.
- **Aurora Screens (1:1 CMP Port):**
  - **Home Hub:** `HomeScreen.kt`, `HomeHubTab.kt`, `GreetingProvider.kt`, `HomeGreetingSession.kt`, `HomeHeaderLayoutEditorScreen.kt`, `HomeHubHeaderSections.kt`, `HomeHubContentSections.kt`, `HomeHubRecentSections.kt`, `HomeHubDiscoverySection.kt` (Anime, Manga, Novel hubs).
  - **Library:** `AnimeLibraryAurora.kt`, `MangaLibraryAuroraContent.kt`, `NovelLibraryAurora.kt`, `AuroraLibraryListRow.kt`, `AuroraLibraryCardStyleUi.kt`, `AuroraLibraryCardProgress.kt`.
  - **Updates, Browse & Details:** `AnimeUpdatesAurora.kt`, `MangaUpdatesAurora.kt`, `NovelUpdatesAurora.kt`, `GlobalAnimeSearchAurora.kt`, `ExtensionDetailsAurora.kt`, `AnimeScreenAurora.kt`, `MangaScreenAurora.kt`, `NovelScreenAurora.kt`, `AnimeSeriesAuroraContent.kt`, `MangaSeriesAuroraContent.kt`, `NovelSeriesAuroraContent.kt`, `MoreScreenAurora.kt`, `SettingsAuroraContent.kt`, `StatsAuroraContent` (Anime/Manga/Novel), `AuroraReaderSheet.kt`, `NovelReaderAuroraUi.kt`, `ReelsAuroraFrostDrawer.kt`.
- **Customization Toggles (`UiPreferences.kt` — all preserved with identical keys):**
  - `pref_app_theme` (default `AppTheme.AURORA`), `pref_theme_mode_key`, `pref_theme_dark_amoled_key`, `e_ink_theme_mode`.
  - `aurora_show_anime_section`, `aurora_show_manga_section`, `aurora_show_novel_section`.
  - `aurora_library_immersive_mode`, `aurora_library_swipe_switches_categories`.
  - `bottom_nav_appearance` (`BottomNavAppearance.Aurora`), `bottom_rail_nav_style`, `aurora_more_menu_order`, `aurora_more_menu_hidden`, `navigation_transition_mode`.
  - `aurora_entry_translation_enabled`, `aurora_entry_translation_source_languages`.
  - `show_celestial_navbar`, `show_circuit_navbar`, `animated_aurora_background`, `aurora_dark_rim_light_enabled`, `aurora_finished_stamp_enabled`, `disable_home_header_scroll_hide`.

---

## 6. iOS `source-api` Extension Runtime Strategy (Decision Required)

Android `.apk` extensions contain Dalvik/ART `.dex` bytecode loaded via `DexClassLoader` and `PackageManager`. iOS forbids dynamic native/DEX execution and has no ART runtime.

### Part A — Native Novel (Ranobe) & JS Extensions (No Ambiguity — Built In)
Tadami's novel extension system (`app/.../extension/novel/runtime/*`) already runs LNReader-style JavaScript plugins via `QuickJS` + `WebView` cookie/fetch bridges.
- **iOS Implementation:** Replace `QuickJS` with Apple's built-in **`JavaScriptCore` (`JSContext`)** + **`WKWebView` (`NovelWebViewFetchBridge`)** + `WKHTTPCookieStore`. All existing LNReader repos, plugin installers, overrides (`novel-plugin-overrides.json`), and JS sources will run natively on iOS with 1:1 parity.

### Part B — Aniyomi/Tachiyomi Manga & Anime Extensions (Choose Preferred Approach)
To give real, working Manga & Anime extension support on iOS (never empty stubs), we propose three concrete architectures for `source-api`:

1. **Option 1 (Recommended Hybrid — Best UX & 100% Ecosystem Coverage): Native JS/WASM Source Runtime + Built-In Suwayomi / Remote Extension Bridge**
   - **On-device native:** Run JS/WASM manga & anime sources directly on iOS via `JavaScriptCore` / `WasmKit` (compatible with Aidoku `.aix` / Paperback / Mangayomi JS-Dart-like or Tadami-JS source repos) with zero external server required.
   - **Full Aniyomi/Tachiyomi `.apk` repo compatibility:** Built-in first-class **Suwayomi / Tadami-Bridge** client (Tadami already has a `suwayomi` tracker module!) that connects to a self-hosted or local-network JVM bridge running real Aniyomi/Tachiyomi `.apk` extensions transparently inside the exact same Browse/Library/Updates UI.
2. **Option 2: Pure On-Device JS/WASM Extension Runtime + Automated Kotlin→JS/WASM Source Transpiler**
   - Build a CI pipeline/converter (modeled on `tools/lnreader-plugin-converter`) that compiles open-source Tachiyomi/Aniyomi Kotlin extension repos into JS/WASM bundles hosted on a compatible `index.min.json` repo, executed locally on iOS via `JavaScriptCore` / `WKWebView`.
   - *Trade-off:* Fully offline/standalone on iOS, but requires source-code compilation of upstream extension repos (cannot directly load arbitrary closed-source `.apk` binaries).
3. **Option 3: Local/Self-Hosted Extension Bridge Only (Suwayomi / Aniyomi-Server)**
   - Fastest to ship for 100% existing `.apk` compatibility, but requires a companion server (Mac/PC/VPS) for online manga/anime browsing (while local sources & LNReader JS novels still work offline).

---

## 7. Data, Trackers & Backup Parity

- **4 SQLDelight Databases on iOS (`NativeSqliteDriver`):** `tachiyomi.db`, `anime.db`, `novel.db`, `achievements.db` — identical `.sq` schemas and migrations.
- **100% Protobuf Backup Parity (`.tachibk` / `.proto.gz`):** `kotlinx.serialization.protobuf` is already KMP-native; all `@ProtoNumber` fields in `Backup.kt` and `LegacyBackup` (Manga, Anime, Novel, Series, Highlights, BookStates, Achievements `600..604`, Crystal Memorial, Feeds, Extension Stores/Repos, Preferences) restore seamlessly between Android and iOS, plus LNReader backup import (`LNReaderBackup.kt`).
- **All 16 Trackers Preserved:** AniList, MyAnimeList, Kitsu, Shikimori, Bangumi, MangaUpdates, MangaBaka, Simkl, Trakt, TMDB, NovelList, NovelUpdates, Komga, Kavita, Jellyfin, Suwayomi — OAuth callbacks handled via `ASWebAuthenticationSession` + custom URL schemes (`tadami://`).
- **Cloud Sync:** Google Drive sync (`GoogleDriveSyncService`) ported via Ktor + `ASWebAuthenticationSession`.

---

## 8. Phased Execution Plan & CI/CD

| Phase | Scope | Verification Gate |
| :--- | :--- | :--- |
| **Phase 1** | KMP Gradle build-logic setup, `iosApp/` Xcode project (`SwiftUI` + `ComposeUIViewController`), GitHub Actions macOS workflow building & uploading unsigned `.ipa` on every push. | `./gradlew assembleDebug` passes + macOS CI produces unsigned `Tadami-unsigned.ipa`. |
| **Phase 2** | Shared `:core-metadata`, `:core:common`, `:domain`, `:data` (4 SQLDelight DBs on `NativeSqliteDriver`), Protobuf backup/restore, Google Drive sync, all 16 trackers, KMP `Injekt` facade. | KMP unit tests pass on JVM & iOS Simulator (`iosSimulatorArm64Test`), backup round-trip test passes. |
| **Phase 3** | `:source-local` iOS (`NSFileManager`, EPUB/CBZ/CBR/MP4/MKV) + `:source-api` iOS extension runtime (LNReader `JavaScriptCore`/`WKWebView` + confirmed Manga/Anime extension strategy). | Live smoke tests for local sources, LNReader JS plugins, and Manga/Anime extension runtime. |
| **Phase 4** | CMP migration of `:i18n`, `:i18n-aniyomi`, `:presentation-core`, Aurora UI screens/toggles, SkSL shader ports, Achievements (all 116), all 6 Easter eggs, `WidgetKit` widgets. | Unit/UI parity tests for all 116 achievements, all 6 Easter egg state machines, and Aurora visual snapshots. |
| **Phase 5** | Native iOS Media Engines: Manga Reader (LTR/RTL/Webtoon/zoom/crop), Anime Player (`MPVKit`/`libmpv` + ASS/SSA + Anime4K + gestures + `AVPlayer` fallback), Novel Reader (`WKWebView`/native reflow + `AVSpeechSynthesizer` TTS). | End-to-end playback, reading, TTS lock-screen controls, and progress/achievement trigger verification on iOS. |
| **Phase 6** | Full parity audit against `PORTING_PLAN.md`, performance/memory profiling, visual & regression fixes, final unsigned `.ipa` + Android `.apk` verification. | Zero regressions; every item in Sections 1–7 checked off. |
