<p align="center">
  <img src="docs/media/hero-fork.jpg" alt="Foldman: a walkman for foldables, showing the cover-screen player and the unfolded deck" width="100%">
</p>

> **Modified fork.** This is an unofficial fork of [deveshrai/Foldman](https://github.com/deveshrai/Foldman) (Apache 2.0), adapted for the Samsung Galaxy Z Fold. Changes on top of the original:
> - **Large libraries:** PLAY no longer stalls with thousands of songs (bulk tag refresh instead of one timeline rebuild per song).
> - **Unfolded layout:** the library is a rack of albums (folders) on the left, the player on the right. Tap an album to open it, slide an album or a tape to the right to play it.
> - **Folded screen:** dark slate player; the tape follows the hinge angle and ejects as the phone opens (playback stops, then resumes when you close it).
> - **PHONES** lights up green when headphones are connected.
> - **Spotify** as a source (new in v1.1): Foldman drives the Spotify app's media session, like YT Music. The window shows what Spotify is playing: cover, title, artist, album and a progress bar.
> - **Screen stays awake while a tape plays** (new in v1.2); it sleeps normally when paused, stopped, or when you leave Foldman.
> - **Web radio** as a source (new in v1.3): eight French stations ready, search about 50 000 more or paste a stream URL, star the ones you keep. AMS changes station. The window becomes a radio display: station name, song title scrolling past, and a spectrum analyser that follows the real audio.
>
> See [Five ways to load a tape](#five-ways-to-load-a-tape).
>
> Debug-signed builds only; uninstall the official Foldman before installing. Not tested beyond one Z Fold. Original project and credits: deveshrai.

<p align="center">
  <a href="https://github.com/houdini1er/Foldman/releases/latest"><img alt="Download" src="https://img.shields.io/github/v/release/houdini1er/Foldman?label=download&color=f0722b&style=for-the-badge"></a>
  <a href="LICENSE"><img alt="Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-2f6fb5?style=for-the-badge"></a>
  <img alt="Android 11+" src="https://img.shields.io/badge/Android-11%2B-3d9c5a?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Kotlin and Jetpack Compose" src="https://img.shields.io/badge/Kotlin-Compose-7f52ff?style=for-the-badge&logo=kotlin&logoColor=white">
</p>

<p align="center"><b>Foldman turns a folding phone into a cassette player.</b><br>
Folded, it's a portable player in your hand. Unfold it and it lays down into a deck.<br>
Play your own music files or internet radio, or drive YT Music, Apple Music and Spotify from real piano keys.</p>

<p align="center">
  <a href="https://github.com/deveshrai/Foldman/wiki"><b>📖 Wiki</b></a> ·
  <a href="https://github.com/deveshrai/Foldman/wiki/Using-Foldman">Using Foldman</a> ·
  <a href="https://github.com/deveshrai/Foldman/wiki/Troubleshooting">Troubleshooting</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="PRIVACY.md">Privacy</a> ·
  <a href="CONTRIBUTING.md">Contributing</a>
</p>

---

<p align="center">
  <img src="docs/media/reels.gif" alt="Close-up of the cassette: reels playing, fast-forwarding with motion blur, stopping, playing, pausing and rewinding" width="520">
</p>

## The tape moves the way the keys say

Every key is a latching mechanism, and the cassette behind the window follows it, frame by frame.

| Key | What the mechanism does | What you see |
| --- | --- | --- |
| **PLAY** | Latches down, tape runs at 4.76 cm/s | Reels turn at speed ÷ radius: the nearly empty reel spins fast, the full one slowly, and they swap as the song plays. OPERATE LED on. Counter rolls. |
| **PAUSE** | Latches with PLAY still down | Reels hold still. LED blinks slowly. |
| **STOP·EJECT** | Releases everything | Reels coast to a stop. LED off. Press again with the tape stopped and the cassette pops. |
| **FF / REW** | Latches and winds at 12× | Reels spin up with inertia to a motion-blurred blur, the counter races, the LED flickers. The tape winds straight through into the next or previous song, and the auto-stop thunks at the end of the tape. |
| **AMS ⏮ ⏭** | Skips to the previous or next song | |

The keys click (the sounds are synthesised, not samples) and buzz under your thumb. The tape counter is geared to the take-up reel, the VU needles follow the real audio on local files, and the tape packs on the reels show how far through the song you are. While a tape plays, the screen stays on.

## Folded and unfolded

Foldman reads the hinge and rebuilds itself for each posture, without stopping the music.

<table>
  <tr>
    <td align="center" width="34%"><img src="docs/media/cover-fork.jpg" alt="Cover screen: the upright player, PHONES LED green with headphones connected" width="100%"><br><b>Folded</b><br><sub>An upright portable. The tape stands on end behind a small window; keys, volume and the PHONES socket run down the silver side strip. The LED turns green when headphones are connected.</sub></td>
    <td align="center" width="66%"><img src="docs/media/unfolded-fork.jpg" alt="Unfolded: the album rack on the left, the player on the right" width="100%"><br><b>Unfolded</b><br><sub>The library is an album rack on the left: tap an album to open it, slide an album or a tape to the right to load it. The player stays on the right.</sub></td>
  </tr>
</table>

## Five ways to load a tape

| | Source | How it works |
| --- | --- | --- |
| 🗂 | **Local folder** | Pick any folder on the phone. MP3, FLAC, M4A, OGG, Opus, WAV and more play through Media3 in the background, with the system media controls and headphone keys. Album art comes from the files' embedded art or a `cover.jpg` / `folder.png` beside them, and each sub-folder becomes an album. |
| 📻 | **Web radio** (new in this fork) | Internet radio played by Foldman's own player, so it keeps going in the background with the media notification. Eight French stations are saved to start with (FIP, France Inter, France Info, France Culture, France Musique, Mouv', TSF Jazz, Radio Nova). Search the free [Radio Browser](https://www.radio-browser.info) directory (about 50 000 stations) or paste a stream URL, and tap ☆ to keep a station. The window turns into a radio display: a green LCD with the station name and the song title scrolling past, above a spectrum analyser that follows the real audio. When the station sends it, the song title is shown there and in the notification. AMS steps through the list; REW/FF do nothing on a live broadcast, and the counter reads LIVE. |
| 🍎 | **Apple Music** | Sign in through Apple's MusicKit, browse your library playlists inside Foldman, and stream them in-app. Apple's player runs in its own process: if Apple's native code crashes, the music picks up again on the same song a few seconds later, and Foldman never closes. |
| 🟢 | **Spotify** (new in this fork) | Foldman drives the Spotify app's own media session, like YT Music: play, pause, REW/FF, skip (AMS), the queue, and a now-playing display in the window (cover, title, artist, album and a progress bar) in place of the cassette. You pick what to play in Spotify itself; Foldman can't browse your Spotify library. Needs notification access, and no Spotify developer key. If the music cuts out when Spotify is in the background, set Spotify's battery to *Unrestricted* (Settings → Apps → Spotify → Battery). |
| ▶️ | **YT Music** (and Apple Music without MusicKit) | Foldman drives the app's own media session: the keys, REW/FF, skip, artwork on the label and the queue all work on it, and you pick what to play in the app itself. |

<p align="center">
  <img src="docs/media/spotify-fork.gif" alt="Unfolded, split screen with Spotify: Foldman drives the Spotify app, and the cassette rack also holds web radio stations" width="720"><br>
  <sub>Unfolded, split screen next to Spotify: the keys drive the Spotify app, and you pick songs in Spotify.</sub>
</p>

<p align="center">
  <img src="docs/media/displays-fork.jpg" alt="Left: the Spotify display, with the cover, title, artist and a progress bar. Right: the web radio display, with the station name, the song scrolling past and a spectrum analyser." width="560"><br>
  <sub>Left: with Spotify, the window shows what the app is playing. Right: with web radio, it shows the station, the song title scrolling past and a spectrum analyser that follows the real audio.</sub>
</p>

The album art is printed on the cassette label, so you only see it around the reels, the way you would on a real tape. Its colours also tint the paper strip with the handwritten title.

## Install

1. Download the **`Foldman-…-debug.apk`** from the [latest release of this fork](https://github.com/houdini1er/Foldman/releases/latest) (the official app's releases are at [deveshrai/Foldman](https://github.com/deveshrai/Foldman/releases/latest)) and open it on your phone. You'll need to allow installs from your browser or file manager.
2. **For YT Music or Spotify:** open Foldman → YT Music (or Spotify) → *Grant access*. Android only shares other apps' playback with apps that have notification access. If the switch is greyed out, go to **App info → ⋮ → Allow restricted settings** first; Android does this for apps installed outside the Play Store.
3. **For Spotify:** install the Spotify app and sign in, then pick a source in Foldman → Spotify. Foldman controls the Spotify app (play, pause, skip, queue, artwork); choose what to play in Spotify itself. No Spotify developer account or key is needed.
4. **For web radio:** nothing to set up. Open Foldman → Web radio and pick a station.
5. **For Apple Music:** install Apple Music and sign in with a subscribed Apple ID, then choose Foldman → Apple Music → *Sign in to Apple Music*.

Works on Android 11 and later, on 64-bit ARM phones. It's designed for the Galaxy Z Fold 8 and runs on any foldable or regular phone. Samsung's **Auto Blocker** can stop sideloaded installs, so switch it off in Settings → Security and privacy if the install is refused.

## Build from source

```bash
git clone https://github.com/deveshrai/Foldman.git
cd Foldman
./gradlew :app:assembleDebug
```

You'll need JDK 17+ and the Android SDK (compile SDK 37). The APK lands in `app/build/outputs/apk/debug/`. With no extra setup, local files, web radio, YT Music and Spotify work fully, and Apple Music runs through media-session control.

<details>
<summary><b>Optional: Apple Music inside Foldman (MusicKit)</b></summary>

<br>

Apple ships MusicKit for Android as two AARs that you download with an Apple Developer account. They're not on Maven and aren't in this repo. Foldman finds them at runtime, so the code needs no changes.

1. **Media ID:** at developer.apple.com, go to Certificates, IDs & Profiles → Identifiers → **+** → *Media IDs*, and create one (e.g. `media.your.app`) with **MusicKit** ticked.
2. **Key:** under Keys → **+**, tick *Media Services (MusicKit, ShazamKit, Apple Music Feed)*, configure it with that Media ID, register it, and **download the `.p8`** (Apple only offers it once). Note the Key ID and your Team ID.
3. **Developer token:** copy `apple-music.properties.example` to `apple-music.properties` (git-ignored), fill in the IDs and the path to the `.p8`, then run:
   ```bash
   python3 tools/make_apple_token.py
   ```
   It signs a 180-day token (Apple's maximum is six months) and saves it in that file, and the build bakes it into the app. It needs only the Python and `openssl` that come with macOS.
4. **SDK:** download *Android MusicKit* from [developer.apple.com → Downloads → More](https://developer.apple.com/download/all/?q=android%20musickit), then copy `musickitauth-release-*.aar` and `mediaplayback-release-*.aar` into `app/libs/`.
5. Rebuild.

Never commit the `.p8`. `*.p8`, `apple-music.properties`, `signing.properties` and `app/libs/*.aar` are all git-ignored.

**Notes on Apple's SDK, which dates from 2021:**
- Its sign-in callback screen predates Android 12's rules for screens other apps can open, so Foldman declares it in its manifest.
- Its native code doesn't cope with Android's tagged memory pointers, so Foldman turns those off with `allowNativeHeapPointerTagging="false"`.
- It contains Android Studio's template robot icon under the default icon name, so Foldman's icon layers are named `foldman_icon_*` to keep the robot out.

</details>

Release builds, signing and version numbers are covered in [Release process](https://github.com/deveshrai/Foldman/wiki/Release-process).

## How it's put together

```mermaid
flowchart LR
    subgraph UI["Jetpack Compose UI"]
        Screen["FoldmanScreen<br/>posture from the hinge"] --> Deck["Cassette · Keys · Gauges<br/>Canvas-drawn, physics-driven"]
        Screen --> Panels["Library · Now playing · Tape shelf"]
    end
    VM["DeckViewModel<br/>transport state machine<br/>REW/FF winding"] --> Screen
    VM --> Local["LocalBackend<br/>Media3 controller"]
    VM --> Remote["RemoteBackend<br/>other apps' media sessions"]
    VM --> Kit["AppleKitBackend<br/>MusicKit client"]
    VM --> Radio["RadioBackend<br/>Media3 controller"]
    Local --> Service["PlaybackService<br/>ExoPlayer + media notification"]
    Radio --> Service
    Radio --> Directory["Radio Browser<br/>station search"]
    Kit -- "Messenger IPC" --> ApplePlayer["ApplePlayerService<br/>own :apple process"]
    Remote --> Apps["YT Music · Spotify · Apple Music apps"]
    Kit --> API["Apple Music API<br/>library playlists"]
```

- **[`ui/ReelMotion.kt`](app/src/main/java/dev/foldman/ui/ReelMotion.kt):** the tape transport as a small physics model. Tape speed is constant, so each reel turns at *v ÷ r*; pack radii follow conservation of tape area, and the reels spin up and coast down.
- **[`ui/Cassette.kt`](app/src/main/java/dev/foldman/ui/Cassette.kt):** the cassette, drawn in millimetres to the real 100.4 × 63.8 mm Compact Cassette and seen through the case window.
- **[`deck/DeckViewModel.kt`](app/src/main/java/dev/foldman/deck/DeckViewModel.kt):** keys → transport state (stop vs. pause latches, winding through songs, auto-stop).
- **[`radio/`](app/src/main/java/dev/foldman/radio):** the web radio source (stations share the local player, tagged so the two tapes never mix) and the Radio Browser directory client.
- **[`apple/`](app/src/main/java/dev/foldman/apple):** MusicKit reached by reflection (so the app builds without Apple's SDK), the Apple Music API client, and the crash-isolated player service.
- **[`art/icon.svg`](art/icon.svg):** the launcher icon's source. Run `python3 tools/svg_to_icon.py` to regenerate the adaptive and themed icon layers.

## Known limitations

- **In-app Apple Music isn't a background service yet.** It has no lock-screen controls, and Android may stop it if Foldman stays in the background for a long time. Local music doesn't have this problem.
- **Another app taking over the audio stops Foldman.** Opening the Apple Music app, for example, can resume its own song; press PLAY in Foldman to take the audio back.
- **The developer token in release builds expires on 19 April 2027.** In-app Apple Music stops working after that until there's a new release. Driving the Apple Music app keeps working.
- **Streaming sources:** pick music inside YT Music, Spotify or the Apple Music app (Foldman browses only your Apple Music *library* playlists). REW/FF winds within the current song: rewinding stops at its start, and fast-forwarding past its end skips to the next song and stops. The VU needles animate rather than reading the audio, because Android doesn't let one app read another's.
- **Web radio:** the song title only shows for stations that send it (ICY metadata); otherwise the label shows the station name. Some stations in the directory are offline or geo-blocked. Searching sends what you type to radio-browser.info.
- Songs you uploaded to Apple Music yourself can't be streamed through MusicKit; they're greyed out.
- Tags (title and artist) are read for the first 600 local files; files after that show their file names.

More detail is in the wiki under [Sources](https://github.com/deveshrai/Foldman/wiki/Sources) and [Troubleshooting](https://github.com/deveshrai/Foldman/wiki/Troubleshooting).

## Roadmap

- [ ] Background playback for in-app Apple Music (a foreground service with a media notification)
- [ ] Side B: auto-reverse at the end of a playlist
- [ ] Tape hiss and wow-and-flutter as optional effects
- [ ] More shell colours and cassette types (chrome, metal)

Ideas and bug reports are welcome in [Issues](https://github.com/deveshrai/Foldman/issues).

## License

Foldman is released under the [Apache License 2.0](LICENSE). You can use, change and redistribute it, including commercially, but you must keep the copyright notice and the [NOTICE](NOTICE) file crediting the original project.

Copyright © 2026 [Devesh Rai](https://github.com/deveshrai).

<sub>Foldman is an independent project, not affiliated with or endorsed by Sony, Apple, Google, Spotify or Samsung. "Walkman" is a trademark of Sony; Apple Music and MusicKit are trademarks of Apple; YouTube Music is a trademark of Google; Spotify is a trademark of Spotify AB; Galaxy Z Fold is a trademark of Samsung. Release builds include Apple's MusicKit for Android SDK, used under the Apple Developer Program License Agreement; it is not part of this repository's source.</sub>
