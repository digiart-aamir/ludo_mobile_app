# Ludo app — fix report (15 December 2026)

Source: https://github.com/digiart-aamir/ludo_mobile_app (1 commit, a85fa0d).
Nothing was pushed. No accounts created, no keys/ad IDs invented.

## What the app actually is
Native Android, Kotlin + Jetpack Compose (AGP 8.3.2, Kotlin 1.9.23, compileSdk 34,
minSdk 24), ~2,600 lines. Local game only: Play vs Computer and Pass & Play, 2–4 players,
custom Canvas board/gotis/dice. **There is no online multiplayer, no Firebase, no AdMob,
no internet permission in the repo at all.** The "Online Room" screen only invented a
6-digit number on the same phone.

Safety check first: build files, wrapper and sources were read before running anything.
No install hooks, shell scripts, curl/wget, obfuscated code or secrets were found;
repositories are google()/mavenCentral() only.

## Bugs found and fixed
1. **Fake online mode / soft-lock** (`OnlineLobbyScreen.kt`, `LudoViewModel.kt`): creating a
   room set status LOBBY, then "Start match as host" opened a board where the dice could
   never roll. Joining accepted any 6 characters and started a local game. Removed the fake
   flow; Home now honestly shows "Online Room — coming soon / needs the backend".
2. **Bot coroutine races** (`LudoViewModel.kt`): every step launched a new coroutine and
   nothing was cancelled, so a bot turn scheduled in the old match could roll/move in a
   restarted or new match; multiple bot checks could also stack. Rewritten: one cancellable
   job, cancelled on start/reset, bot turns run sequentially until a human is up.
3. **Human could play the bot's tokens** (`LudoBoard.kt`): movable highlighting/clicks did
   not check whose turn it was. Now human turns only, in UI and ViewModel.
4. **Token animation identity** (`LudoBoard.kt`): tokens were rendered grouped by position
   with no `key`, so animations could attach to the wrong goti. Keyed by colour+id.
5. **Home-base gotis off-centre by half a cell** (`BoardCoordinates.kt`): slot coordinates
   were socket centres used as top-lefts. Fixed; finished gotis now sit side by side in the
   centre instead of stacking exactly.
6. **Green/Blue start arrows pointed backwards** (`LudoBoard.kt`). Fixed.
7. **2-player games used adjacent corners** (Red/Green). Now Red vs Yellow, opposite;
   score cards follow board corners instead of player index (`GameScreen.kt`).
8. **No state survival**: process death lost the match. Added `GameStateCodec` +
   SavedStateHandle; a restored match resumes, including on a bot turn.
9. **Build only worked on one Mac** (`gradle.properties`): hardcoded
   `org.gradle.java.home=/Users/macbookpro/...` removed. Missing `app/proguard-rules.pro`
   (referenced by the release build) added.
10. **Repo bloat**: 1,360 of 1,405 tracked files were `app/build/` output (228 MB) plus
    `.idea/`. Removed from the deliverable; `.gitignore` now covers build output, APK/AAB,
    keystores and google-services.json.
11. Smaller: dice face was `random()` during composition (now a timer); dice disabled
    unless PLAYING; engine validates player count/colours and dice 1–6; capture guard for
    home-stretch; bot now also takes the home stretch and moves threatened gotis;
    Pass & Play names editable for every player (16-char limit); back-to-home clears the
    stack even when restored straight into a game.

Rules that were already correct and are kept: 52-cell track, 6 to leave base, safe stars
(8 tiles), capture + extra turn, extra turn on 6 and on reaching home, three sixes forfeit,
exact roll to finish, private home stretch. No blockade rule (two gotis on one cell do not
block) — that is a rules variant, not added silently.

## Verification — honest status
- **Core logic compiled and tested for real**: Kotlin 1.9.23 + JDK 17, model+domain+tests.
  **16/16 JUnit tests pass** (6 original + 10 new in `LudoRulesTest.kt`), including
  **27 complete bot-vs-bot matches** (25 four-player seeds + 2- and 3-player) all finishing
  with a winner — i.e. the rules cannot soft-lock — plus safe-tile, exact-finish, three-sixes,
  home-stretch, extra-turn, board-geometry and save/restore round-trip tests.
- **Full Android/APK build NOT verified here**: this sandbox's proxy breaks Gradle's
  dependency downloads (AGP/Compose artifacts could not be resolved), after setting up
  JDK 17, Android SDK 34 and Gradle 8.14.8. All sources were parse-checked with kotlinc
  (no syntax errors; remaining errors are only the missing Compose/AndroidX libraries),
  but that is not a build. **First thing to do in Android Studio: Sync, Run, and send me any
  red error — Compose API mismatches, if any, will show there.**
- Not device-tested: board sizing on small phones, touch targets (~one cell), animations.

## How to run
Open the folder in Android Studio (JDK 17), let it sync (it will download Gradle 8.14.8 and
dependencies), Run on a phone/emulator. Unit tests: `./gradlew testDebugUnitTest`.
Debug APK: `./gradlew assembleDebug`.

## Still missing before "perfect" / Play Store
1. **Online join-by-code**: needs a backend you own — Firebase project (Realtime Database +
   anonymous auth) and its `google-services.json`, then room sync can be built on this engine.
2. **AdMob**: your AdMob account and real ad unit IDs; none were invented.
3. Release signing keystore, Play Console ($25, 12 testers × 14 days), privacy policy,
   real applicationId (currently `com.example.ludomobileapp`), store icon/screenshots.
4. Nice-to-have not done: sound, step-by-step goti movement (it glides directly), chat,
   blockade rule option, targetSdk update.
