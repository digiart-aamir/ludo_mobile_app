# Ludo Club — professional UI overhaul (15 December 2026)

Nothing pushed. No Firebase/AdMob, no invented IDs, applicationId unchanged
(`com.example.ludomobileapp`). Game logic, ViewModel, model and tests untouched.

## Why

The fixed app still looked like flat dark Material cards with emoji icons and a
default font. The 8 December AI concepts were inspected and rejected: generic
purple, and the board image had wrong geometry. Everything below is drawn in
code — Compose Canvas/vector in the app, Python PIL for previews/icons. No
AI-generated raster, stock art or emoji.

## Identity: "The Royal Table"

Deep teal-green felt (#16665A/#0B3D36/#05231F) with diamond stitching and
vignette, walnut wood with code-drawn grain, brass trim/studs, ivory/cream
plaques, jewel player colours. System SansSerif only, heavy weights with
letterspacing and layered gold/shadow treatment — no font was downloaded, so
typography is strong system-font styling, not a custom display face.

- **Logo/splash**: brass shield crest with dice, pawns flanking, huge LUDO in
  ivory-to-brass gradient over hard shadow layers, red ribbon "CLUB",
  tagline. 800 ms splash, then existing navigation (restored match still
  opens on the board). Felt window background, no white launch flash.
- **Home**: cream mode plaques with brass rims and drawn medallions (pawn +
  robot head; four pawns; globe + padlock, muted, COMING SOON — online still
  honestly unavailable), gold rim + red wax seal when selected, walnut setup
  panel, player-count chips showing the actual seats (2 = red/yellow
  opposite), cream name fields with seat pawns, big green 3D START MATCH
  button with pressed sink.
- **Game**: walnut top rail, brass coin back/restart buttons (48dp), cream
  status plaque, player pills at board corners with code-drawn avatars (bots
  get antenna/chip detail), active gold rim + TURN tag, home dots, dice in a
  walnut tray.
- **Board**: thick walnut frame outside the playing surface, brass trim and
  studs, ivory beveled cells, jewel corner bases with diamond pattern, cream
  platforms, sunken sockets, jewel home stretches/starts, brass safe stars,
  centre triangles with brass medallion. Exact existing 15x15 coordinates —
  no cell moved.
- **Pawns/dice/victory**: glossy pawn with brass collar and shadow, pulsing
  brass ring + lift when movable; ivory 3D-feel dice, recessed pips, red ace,
  original roll animation, semantics labels; victory plaque with drawn brass
  trophy, winner pawn, confetti, game buttons.

Behaviour preserved: setup/bot counts, name defaults and 16-char limit,
human-only movable tokens, token identity keys and animations, stack badges,
2-player opposite corners, restored-game start, back/reset. The engine's win
message emoji is dropped at display time only (domain untouched).

## Previews and store assets

`previews/preview-1-home.png`, `preview-2-game.png` (1080x1920) are
**code-drawn previews of the design, not device screenshots** — same palette,
layout and exact board geometry, but Compose spacing/typography on a real
phone will differ somewhat. `preview-3-victory.png` is illustrative: its
standings list is preview content, the app's victory dialog is a plaque with
trophy, winner and buttons. Drawing script: `previews/draw_ludo_art.py`.

Launcher icon redrawn in the same identity (adaptive + legacy mipmaps,
manifest points at `@mipmap/ic_launcher`). `store-assets/play-icon-512.png`
(512x512) and `feature-graphic-1024x500.png` (claims only Vs Computer /
Pass & Play).

## Verification — honest status

- **Core logic re-tested after the overhaul: 16/16 JUnit tests pass**
  (Kotlin 1.9.23/JDK 17, model+domain+tests), including the 27 complete
  bot-vs-bot matches. Logic files unchanged.
- All 22 main sources parse-checked with kotlinc: no syntax errors; remaining
  errors are unresolved Compose/AndroidX references, because no Compose
  libraries are cached here. That is **not** a type-check.
- **Full Android/APK build NOT verified**: the sandbox proxy still blocks
  Gradle dependency downloads (same as FIX-REPORT). Not device-tested.
- First Android Studio Sync/Run is the real test. Likely first places to look
  if red appears: Material3 `OutlinedTextFieldDefaults.colors` container
  params, `TextStyle.copy(brush=...)`, `Modifier.shadow(spotColor=...)`,
  `selectable`/`clickable(role=...)`, `Path.quadraticBezierTo`/`clipPath`.
  All believed correct for Compose BOM 2024.04.01 / Material3 1.2.1.
- Layout risk: game chrome is taller than the flat UI (dice tray, pills), so
  on a short phone (~360x640) the board shrinks to height; frame takes 26dp
  of width (cell ~20.5dp on 360dp). Check small phone + large font scale.

## Still missing

Android Studio build/device pass, real applicationId, Firebase project +
google-services.json for online, real AdMob IDs, signing/Play Console,
sound. Graphics are custom code-drawn work, not a human game artist's
hand-painted set — final polish needs a phone in hand.
