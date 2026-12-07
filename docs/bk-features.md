# BK features to watch on upstream merges

BK-only features and fixes that upstream Silo may later provide. On each merge,
check whether upstream has caught up. If it has, compare the two and keep the
better one. Never drop a BK feature without testing its replacement.

| Feature | BK files | Upstream area to watch |
|---|---|---|
| Trailer player (in-app YouTube player) | `android-shared/.../common/ui/YoutubeTrailerActivity.kt` | `YoutubeTrailerLauncher.kt` (upstream launcher differs from ours) |
| Trailer caption-off on play | `YoutubeTrailerActivity.kt` (`setOption('captions', 'track', {})`) | Any upstream trailer caption handling |
| Live AI subtitles | `TvLiveSubtitleOverlay.kt`, `TvPlayerViewModel.kt`, `PlaybackLiveSubtitles.kt`, `TvPlayerScreen.kt` | None upstream yet |
| Theme colours, Xmas look | `androidTvApp/.../ui/theme/Accent.kt`, `Looks.kt`, `Selected.kt` | None upstream yet |
| TV logo and setup mark (PNGs) | `androidTvApp/src/androidMain/res/drawable/silo_mark.png`, `silo_wordmark.png` | Upstream ships vectors with the same names. The sync script drops the vectors. |
| BK app label and TV manifest | `androidTvApp/src/androidMain/AndroidManifest.xml` (`bk_app_name`) | Keep BK's label, keep upstream's `largeHeap` |
| TV player subtitle imports | `androidTvApp/.../screens/player/TvPlayerHud.kt` (`EpisodeLabel`, `EpisodeCodeStyle`) | Dropped by `keep_ours` merges. Check the imports after each merge. |
| Release name in the app version (e.g. "1.0.1 - BK Dec 6 v1") | `build-apk.yml`, `build-lab.yml` (`siloVersionName`) | Any upstream check on `siloVersionName` in `androidApp`/`androidTvApp` `build.gradle.kts`. Keep it ASCII: it is sent as the `X-Silo-Client-Version` header. |
