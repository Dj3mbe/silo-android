# BK features to watch on upstream merges

BK-only features and fixes that upstream Silo may later provide. On each merge,
check whether upstream has caught up. If it has, compare the two and keep the
better one. Never drop a BK feature without testing its replacement.

| Feature | BK files | Upstream area to watch |
|---|---|---|
| Trailer player (in-app YouTube player) | `android-shared/.../common/ui/YoutubeTrailerActivity.kt` | `YoutubeTrailerLauncher.kt` (upstream launcher differs from ours) |
| Trailer caption-off on play | `YoutubeTrailerActivity.kt` (`setOption('captions', 'track', {})`) | Any upstream trailer caption handling |
| Live AI subtitles play on without a pause | Silo's own (#1435). BK's only edit: `mayPause` is false in `TvPlayerViewModel.kt`, so the film doesn't stop for the first lines | Upstream changes to `LiveSubtitleCoordinator.Playback` |
| AI subtitle fixes: audio sources by server track, retry after a lost reply, replan when the finished track never arrives | `aiAudioSources()` and `AI_SUBTITLE_READY_FALLBACK_MS` in `TvPlayerViewModel.kt`; `SubtitleAiCreateV2Api.kt` | Any upstream fix for the same cases |
| Theme colours, looks and glass, kept the same as EmbX's | `androidTvApp/.../ui/theme/Accent.kt`, `Looks.kt`, `Selected.kt`, `Glass.kt`; `TvThemeColorsPanel.kt`, `TvColorPalette.kt` (custom grid, with BK's classic colours) | None upstream yet |
| TV logo and setup mark (PNGs) | `androidTvApp/src/androidMain/res/drawable/silo_mark.png`, `silo_wordmark.png` | Upstream ships vectors with the same names. The sync script drops the vectors. |
| BK app label and TV manifest | `androidTvApp/src/androidMain/AndroidManifest.xml` (`bk_app_name`) | Keep BK's label, keep upstream's `largeHeap` |
| TV player subtitle imports | `androidTvApp/.../screens/player/TvPlayerHud.kt` (`EpisodeLabel`, `EpisodeCodeStyle`) | Dropped by `keep_ours` merges. Check the imports after each merge. |
| Release name in the app version (e.g. "1.0.1 - Dec 6 v1") | `build-apk.yml`, `build-lab.yml` (`siloVersionName`) | Any upstream check on `siloVersionName` in `androidApp`/`androidTvApp` `build.gradle.kts`. Keep it ASCII: it is sent as the `X-Silo-Client-Version` header. |
| BK config (support link, Home announcement) | `android-shared/.../common/ui/BkConfig.kt`; `BkConfig.load()` in `MainTvActivity.kt` and `MainActivity.kt`; file `bk-config.json` on the `bk-config` branch | None upstream yet |
| Home announcement banner | TV `TvBkAnnouncementPill.kt`, placed in `TvMainShell.kt` after the offline pill; phone `BkPhoneAnnouncement.kt`, item in `HomeScreen.kt` | Upstream edits around the offline pill in `TvMainShell.kt` or the phone Home header item |
| TV top bar: search icon inside the crown pill, tabs centred without Silo's spacer | `TvSiloWordmark` and the end of the tab row in `TvTopMenuBar.kt`; 2 dp padding inside the scrolling tab strip so the focus outline isn't cut off | Upstream edits to the tab row. Silo keeps an invisible search-size `Spacer` after the last tab; BK removes it, or the tabs sit left of centre |
| TV player layout: buttons at the foot of the screen, menus at the right, no Next Episode button, a show's next episodes as the first row, one row at a time; Return to and the skip pills over the timeline | `TvBkPlayerLayout.kt`; edits marked `BK:` in `TvPlayerControls.kt`, `TvPlayerControlsLayer.kt`, `TvPlayerScreen.kt`, `TvPlayerHud.kt` (`LocalHudMenuBottom`) and `menusAtEnd` in `TvPlayerTransportCluster.kt` | Silo moving its player controls. Films and episodes only: channels keep Silo's layout |
| Rainbow progress bar (on by default, TV only), the accent colour when it is off | `android-shared/.../common/ui/BkProgressBar.kt`; `WatchProgressBar.kt`, `TvPlayerScrubber.kt` (`playedBrush`), the switch in `TvThemeColorsPanel.kt`, `init` in `SiloTvApplication.kt` | Any upstream progress bar colour |
| TV player focus in the theme colour | `FocusAccent` borders in `TvPlayerTransportCluster.kt`, `TvPlayerShelf.kt`, `TvPlayerHud.kt`, `TvIntroAutoSkipBanner.kt`, and the channel list's `ListRow` and `PanelButton` (`TvChannelListParts.kt`, `TvChannelCards.kt`); full guide and On Now cards in `TvGuideGrid.kt`, `TvLiveTvOnNow.kt` | Silo uses plain white |
| Live TV guide keeps Silo's grey for the programme on now | `SelectedContainer` in TV `theme/Color.kt` (BK's theme colours had removed it) | Silo moving the guide to another colour |
| Support QR code (TV) and Get help (phone) | TV `TvBkSupportGroup.kt`, first item and entry focus of `TvDiagnosticsSettingsPane.kt` (Silo's two `firstFocusRequester` rows set to null); phone `SettingsScreen.kt` About row | Upstream changes to the Diagnostics pane or its first-focus rows |
| TV Settings footer: crown and "BingeKings" in the accent colour (no version; the version lives in Server › About) | `TvBkRailFooter.kt`, called from `SettingsRail` in `TvSettingsScreen.kt` (Silo's footer is "Silo <version>") | Upstream edits to that footer |
| What's new after an update | `BkConfig.whatsNewToShow`; TV `TvBkWhatsNew.kt`, called in `TvMainShell.kt` beside the announcement; phone `BkPhoneWhatsNew.kt`, called in `HomeScreen.kt`; notes under `whats_new` in `bk-config.json` | None upstream yet |
| Recent searches | `android-shared/.../common/ui/BkRecentSearches.kt`; TV `TvBkRecentSearches.kt`, wired in `TvSearchScreen.kt` (idle empty state, `recordReturn`, `submitQuery`, content focus); phone `BkRecentSearchesRow.kt`, wired in `SearchScreen.kt` | Any upstream recent-search or search-history feature. Silora has one. |
| TV search: Request chip, People chip and the filter status line | `TvSearchScreen.kt` (`requestsOnly`, `showPeople`, `libraryItems`, `libraryPeople`, `searchFilterStatus`), `hideEmptyState` in `TvCatalogGrid.kt`; strings `search_requestsOnlyChip`, `search_filterOnly*`, `search_filterStatus` | Any upstream request-only or people filter in search |
| TV voice search: spoken text in the field, status messages, pulsing mic | `TvVoiceSearch.kt`, `LegacyTvVoiceSearch.kt`, `TvListeningPulse.kt`; field, mic and `voiceStatus` in `TvSearchScreen.kt` | Upstream changes to the voice search controller or mic button |
| TV search in the theme accent: background glow, field outline, spinner | `theatreGlassCanvas(FocusAccent)` in `TvSearchScreen.kt`; the `accentColor` parameter in `TheatreGlassTokens.kt` (default is Silo's blue, used by Settings) | Upstream changes to `theatreGlassCanvas` |

## Release routine

When a `custom` build finishes and before its release is unticked: write its
What's new note under `whats_new` in `bk-config.json` (key: the release name,
e.g. "BK Dec 10 v1"). Skip it for releases with nothing worth telling people;
the update then installs with no note.
| Diagnostics go only to the user's own server | `BkDiagnostics.kt` (`useOwnServer()` at launch in `MainTvActivity.kt` / `MainActivity.kt`); TV `TvDiagnosticsDestinations` in `TvDiagnosticsViewModel.kt`; phone "Send reports to" options in `DiagnosticsSettingsScreen.kt` | Upstream changes to the destination picker or the hosted default |
| Diagnostics feature state hidden while available; pending reports hidden while empty | `TvDiagnosticsSettingsPane.kt` and phone `DiagnosticsSettingsScreen.kt` (conditional `item`s) | Upstream changes to those sections |
| "Stop & Send" label for timed capture | the `brandCatalog` filter in the TV and phone `build.gradle.kts` (rewrites "Stop &amp; Review") | Upstream renaming or rewording that string |
| Crash reports keep the error on slow devices: it is saved first, and the logs get 1 s instead of 0.15 s | `FileCrashMarkerWriter.write` in `CrashCapture.kt` | Upstream changes to the crash marker or its time budget |
| Report IDs shown as BK- | `BkDiagnostics.reportId`, used in TV `TvDiagnosticsReportScreen.kt` and `TvDiagnosticsSettingsPane.kt`, phone `DiagnosticsReportScreen.kt` and `DiagnosticsSettingsScreen.kt`. The server keeps SILO- IDs; admin search takes the 12 characters after the dash | Upstream changes to where the reference ID is shown |
| Silo's privacy policy rows hidden | TV `TvSettingsScreen.kt` (Server › About), phone `SettingsScreen.kt` (About) and `DiagnosticsSettingsScreen.kt`; TV Diagnostics shows it only for the hosted destination BK no longer offers | Upstream changes to those About rows; bring back with a BK privacy page if one is made |
| Timed capture: Stop & Send takes Diagnostics' entry focus while capturing | `TvDiagnosticsSettingsPane.kt` (Silo's one Start/Stop row also takes `firstFocusRequester` while capturing; `TvBkSupportGroup` gets none) | Upstream changes to the timed capture rows |
| HEVC level override (TV only) | `android-shared/.../common/player/BkHevcLevel.kt` (applied in `MediaCodecCapabilitiesProbe.probe()`, loaded in `MainTvActivity.kt`); row `TvBkHevcLevelRow.kt`, after Force HDR Passthrough in `TvSettingsScreen.kt` | Any upstream HEVC level option, or changes to `probe()` / the Playback video rows |
| Settings menu icons in the theme accent (dark accents lifted toward white) | `bkMenuIconTint()` in `TvBkRailFooter.kt`, used for the rail icon tint in `TvSettingsScreen.kt` | Upstream changes to the rail row's icon |
| Known fix, not added: screensaver closing playback between episodes | DavyFlix `fff64d64a` holds FLAG_KEEP_SCREEN_ON through short gaps in `isPlaying` (60 s), so the screensaver can't start at an episode change and stop playback via ON_STOP | Add if a user reports the screensaver ending a show mid-binge |
| Option menus up to 380 dp tall, so longer menus show their last row whole | `TvOptionDialog.kt` (default of Silo's `maxListHeight`, 300 dp there) | Silo raising that default. The detail page's More Actions already asks for no limit (#1695) |
| Home header shows time left ("23m left") when partway through | `TvBkTimeLeft.kt`, appended in `TvMarqueeContent.from` (`TvFocusMarqueeModel.kt`) | Upstream adding time left or progress to the header facts |
| Phone player: left-edge swipe sets brightness (test) | Silo draft #1439, merged as is: `PlayerGestureHandler.kt`, `PlayerOverlay.kt`, `PlayerScreen.kt` | Retire this row when Silo merges #1439; remove it if Silo closes it and BK doesn't keep it |
