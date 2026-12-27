# Ludo Club — Online Rooms (Firebase)

Online rooms use Firebase Realtime Database, project `ludo-master-18d1c`.
No login: create a room, share the 6-character code, friends join with
their name. Up to 4 players (red, yellow, green, blue seats). The host
starts the match; dice rolls, token moves and turns sync live to every
phone. Offline modes (vs Computer, Pass & Play) work exactly as before.

`app/google-services.json` is already in place, registered for package
`com.example.ludomobileapp`. Do not rename the package or Firebase will
stop matching this app; if you ever rename it, register a new Android app
in Firebase and download a fresh google-services.json.

## One-time Firebase console steps (Abdullah)

1. Open https://console.firebase.google.com and select **Ludo-Master**.
2. Left menu: **Build → Realtime Database → Create Database**.
3. Location: choose the closest (e.g. Singapore `asia-southeast1`).
4. Start in **test mode**, then Enable.
5. Open the **Rules** tab and replace the rules with the ones below, then
   **Publish**. (Test mode rules expire after 30 days; these do not.)

```json
{
  "rules": {
    "rooms": {
      "$code": {
        ".read": true,
        ".write": true
      }
    }
  }
}
```

These rules let anyone with the app read/write rooms only — fine for
playing with friends. They are not anti-cheat: a modified app could write
a fake game state. Do not store anything private in the database.

Note: if you pick a database location other than the default, the app
still finds it through google-services.json only when the database URL is
present there. If rooms fail to connect after creating the database,
re-download google-services.json from Project settings and replace
`app/google-services.json` with it.

## Build and test with two phones

1. Open the project in Android Studio, let Gradle sync (first sync
   downloads the Firebase libraries), then Run on phone 1.
2. Install the same build on phone 2 (Run again, or Build → Build APK(s)
   and share the APK).
3. Phone 1: **Online Room → your name → CREATE ROOM**. Note the code.
4. Phone 2: **Online Room → your name → type the code → JOIN ROOM**.
   Both phones should show both players in the lobby.
5. Phone 1 (host): **START MATCH**. Both phones open the board.
6. Red rolls first. Only the current player's phone can roll/move; the
   other phone shows "WAITING FOR ...". Dice, moves, captures and extra
   turns appear live on both.
7. Try a third/fourth phone joining before the host starts.

## Known limitations

- If a player leaves or loses internet mid-match, their seat stays and
  the match waits on their turn. There is no reconnect/rejoin yet
  (rejoining the same room code after the match started is refused), no
  chat, and no rematch button — create a new room for the next game.
- The host leaving the lobby closes the room for everyone.
- Dice are rolled on the current player's phone and trusted by others.
- Rooms are never cleaned up automatically; old rooms stay in the
  database until deleted in the console. Harmless at friend scale.
- AdMob is not connected; no ad IDs were invented.
