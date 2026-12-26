# Changelog

All notable changes to Dink are documented here. Format loosely follows
[Keep a Changelog](https://keepachangelog.com/); versions match the app `versionName`.

## [1.6.1] - 2026-12-26

### Fixes
- Confirmation dialogs (Exit Dink, Remove folder, Delete share) now close with one press of
  Back. They used to need two.

### Under the hood
- Updated the libraries Dink is built on, including the ones behind the interface, playback
  and network shares. Your library, settings and saved shares carry over.
- Security: updated a bundled library (Guava) with a known vulnerability (CVE-2026-102554).
  Dink doesn't appear to use the affected feature.

## [1.6.0] - 2026-11-21

### Folders
- **Folders is now a folder tree.** Browse your shares and storage the way they're laid out
  on disk: each source at the top, then its folders, with songs inside. Folder rows show how
  many tracks they hold (including subfolders), and runs of single, empty folders collapse
  into one row ("Music / Artists") so you reach your music in fewer presses.
- OK opens or closes a folder; Right opens it or steps into it; Left closes it or jumps back
  to the parent folder. OK on a song plays that folder from that song.
- Hold OK on a folder for **Play folder**, **Shuffle folder** or **Open as list** (every song
  in it and its subfolders). Open folders and your place in the list are kept when you leave
  and come back.

### Fixes
- Holding OK to open a song or folder menu no longer picks the menu's first option the
  moment you let go (it used to start playing a folder straight away, or jump into the
  playlist picker).
- Menu options are now vertically centred.

### Updates
- **New Settings → Updates tab.** Shows the version you're running, checks GitHub for newer
  releases, and lists recent versions. Pick one to read its release notes full screen: Up /
  Down scrolls, Left / Right steps to the older / newer version, Back closes.
- **In-app update (GitHub/sideload build).** When a newer version is out, a dot appears on
  Settings in the side menu and on the Updates tab. "Download & install" fetches the APK,
  checks its checksum and that it's signed by the same key as the installed app, then hands it
  to Android's installer, which always asks you to confirm. Playback stops while installing. If
  your TV hasn't allowed Dink to install apps yet, Dink opens that setting (or tells you where
  to find it).
- **Automatic checking.** "Automatically check for updates" (on by default) looks when the app
  opens (at most every 6 hours) and once a day in the background. It only checks, it never
  installs by itself. Turn it off to stop the background checks.
- The Google Play build has no installer: updates arrive through Play, and the Updates tab is
  just the release notes.

## [1.5.0] - 2026-10-12

### Radio
- **Pick a song, get a station.** Choosing a song in Home → "Across your sources" now
  plays it straight away and follows it with similar music from your library instead of
  just the ten random songs on the shelf. More songs are added automatically as the queue
  runs low, so it keeps going until you stop it.
- "Similar" means the same artist, the same genre, the same album artist, a nearby release
  year, or the same artist/album folder. A few random picks keep it fresh, and one artist
  never plays twice in a row or more than three times in a batch.
- New **Radio** button on Now Playing: turn what's playing into a station (the current song
  keeps playing, what's next is replaced), or turn radio off to keep the queue as it is.
  The queue panel shows "UP NEXT · RADIO" while a station is on.
- A station survives a restart: it's restored (paused) and keeps refilling.
- Long stations stay gapless past 100 tracks.

### Library
- **Genre is now read from your files** (ID3v2, ID3v1, APE, FLAC/Vorbis and MP4 tags, and
  Android's media index for local files). Tags listing several genres ("Rock; Indie",
  "Heavy Metal | Hard Rock") match on any of them.
- Tracks imported before this version get their genre filled in once, in the background,
  starting a minute after launch. It reads only the tags (no downloads), runs gently so
  music keeps streaming, and carries on where it left off on the next launch. A large
  library can take a few launches to finish. Radio works throughout.
- Pressing "Re-read tags" while that runs pauses it and starts your rescan straight away.

## [1.4.0] - 2026-10-12

### Search
- **Artists and albums are results you can open.** Searching an artist name shows the
  artist itself (opening the same page as the Artists screen) instead of a dump of every
  song they've recorded; albums open their album page. Back returns to your search with
  the query, scroll and highlighted row intact.
- New **All** tab (now the default) shows Artists, Albums and Songs together; the
  Artists / Albums / Songs tabs show more of one kind.
- Matching ignores case, accents and punctuation ("motorhead" finds Motörhead; "acdc",
  "ac dc" and "ac - dc" find AC/DC), and closer matches are listed first.
- The first search after launch no longer flashes "Nothing matches" while it warms up.

### Exit
- **Exit now actually stops the music.** It used to close the screen but leave playback
  running with no app visible. Your place is saved and restored (paused) next launch.
- The Exit button is visibly highlighted when selected.

### Library
- Band names with a slash or "&" (AC/DC, Simon & Garfunkel) stay one artist however
  many tracks they have; a small act is no longer filed under "AC". A "feat." guest never
  decides where a track is filed. Your library is regrouped once on first launch.
- Untagged local files no longer group under an artist called `<unknown>`.

### Playback
- With the same song queued twice, shuffle, resume and restore keep the right copy.
- Saved position and queue are written in order and atomically, so a power cut or a
  quick relaunch can't restore a stale or empty session; a reshuffle is now remembered.
- If the saved track was removed, resume starts the fallback track from the beginning.

### Navigation and focus
- Home: Back from an album, or picking Home in the side menu, lands on Continue Playing
  instead of the menu.
- Settings: Left on Theme / EQ options moves between options instead of opening the menu.
- An artist's album wall keeps its scroll and selected album when you come back from an
  album. Back from a share returns to its card; deleting a playlist keeps focus nearby.
- The app no longer resets to Home on a theme/display change.

### Reliability
- A song whose filename contains words like "Reset" or "Connection" no longer drops the
  SMB connection for other reads.
- Re-read tags can't get stuck after an interrupted run; play counts keep saving after a
  write error.
- Search no longer rebuilds its index on every play-count change.

## [1.3.1] - 2026-09-30

### Removed
- The unfinished Google Drive (cloud) source. It was never reachable in a release —
  Google's TV sign-in can't grant access to browse files — so nothing changes in the app;
  this removes the dead code and deletes any sign-in data it may have stored.

## [1.3.0] - 2026-09-30

Fixes from a full codebase audit, a second review pass and on-device testing.

### Playback
- **Playback runs in the background service**, so the remote's media keys and a cold
  start work reliably even without the app on screen; skipping, shuffle and the resume
  position are recorded more reliably.
- **Fewer stream drops on SMB.** Stale connections are detected and replaced instead of
  hanging, a missing file is skipped in under a second, and reads are buffered ahead for
  smoother start and seek.
- **Music keeps playing after you leave the app.** Playback now holds a foreground
  service, so pressing Home or removing Dink from Recents no longer risks Android
  stopping it; tracks keep advancing in the background.
- The system Now Playing card shows a title for tracks whose tags can't be read while
  streaming; replaying the current song no longer blanks its lyrics.
- Fixed a crash when the remote's Play key arrived with no saved session.
- Updated the audio engine (Media3 1.11).

### Library and sources
- **Your library can't be wiped by a flaky network or a slow boot.** Imports and monitor
  passes only remove tracks after a complete scan, library saves are safer (fsync, backup
  copy, corrupt-file recovery), and an empty local-media scan at launch no longer removes
  your local tracks.
- **Play counts and "recently played" stick.** Plays are saved promptly and no longer
  lost when a library scan runs at the same time.
- **Albums are grouped by album artist + title.** Two different "Greatest Hits" stay
  separate, and compilations stay one album. Dink now reads the album-artist tag; use
  Settings → Library → *Force full re-tag* to pick it up for tracks already imported.
- **Background scans read tags properly when the app isn't open**, no longer replace good
  tags with file names after a failed read, and finish in seconds once caught up. A
  renamed or deleted monitored folder is reported on the share instead of blocking
  cleanup of its other folders.
- Saved share passwords are no longer reset by a one-off keystore error.
- The SMB share card shows the real track count, size and last sync.
- Deleting a share or removing a folder mid-import is now safe, with a confirmation first.
- Old tags (ID3v1 / APEv2) with accented characters read correctly; NAS housekeeping
  folders (@eaDir, #recycle) are skipped.
- Faster search, section loading and cover-art caching; cover art no longer gets stuck
  as "no art" after a network blip.

### Lyrics
- **Online lyrics are now off by default**, behind a single *Online lyrics* switch.
  The Genius and Musixmatch providers were removed.
- Lyrics are found in .lrc/.txt files next to tracks on SMB shares and in embedded tags,
  lookups are cancelled when you skip, and results are cached. Instrumental tracks are
  recognised.
- Fixes for LRC timing offsets and encodings, and for special characters and emoji in
  lyrics from web sources.

### Interface
- Back navigation, focus after opening items and empty screens (Playlists, Now Playing)
  behave consistently; Back in the side menu offers to exit.
- Fixed a crash on Home after scrolling a shelf and moving up or down.
- "Saved", "Deleted" and "Imported" messages now appear only once the change is stored.
- Settings, toasts and key repeat polish; Now Playing and the mini player redraw less.

### Other
- Dink is now listed for Android TV only.
- Release builds no longer carry development cloud sign-in credentials, and backups
  exclude caches.
- Smaller download (about half the size) and a security update to the SMB encryption
  library.

## [1.2.4] - 2026-07-13

### Fixed
- **Home screen no longer bounces when moving between the hero buttons.** Changing focus
  between Continue Playing / Add to Queue / View Album kicked off a scroll tug-of-war;
  the page now only scrolls when something is actually off screen.
- **It's clear there's more below the hero.** The first shelf's header now peeks above
  the fold instead of the hero filling the screen exactly; long titles use a slightly
  smaller size on compact screens so everything fits.
- **Album cards go to the album.** "New in your library" cards and the hero's View Album
  button open that album's track list; Back returns to Home. Previously they dumped you
  on the top-level Albums screen.
- **Fresh-start play works.** The hero waits for the saved session to finish restoring,
  so Continue Playing always acts on the real resume track — no more dead presses, and
  no more brief flash of the alphabetically-first song ("!…") at launch.
- **Mini player shows cover art** (the tile was always empty), and the hero's source
  line shows the parent folder instead of the full network path.

### Added
- **The remote's play button works even when Dink isn't running.** A media-button press
  with the app closed rebuilds the last session (queue + position) and resumes playback;
  opening the app afterwards picks the session up without interrupting it.

### Changed
- **Faster, smoother launch.** Credential-store setup, library restore bookkeeping and
  the local-media import moved off the UI thread; the restored (paused) queue is handed
  to the audio engine on first play instead of during launch; the Home shelves render a
  beat after the hero so the first paint isn't one long stall.

## [1.2.3] - 2026-07-13

### Fixed
- **Home hero no longer cuts off the song title.** Focusing Continue Playing (or the
  other hero buttons) scrolled the page so the top of the song name — and the RESUME
  pill and source line above it — slid off the top of the screen. The hero now sizes
  itself to the visible area and the page stays pinned to the top while focus is in
  the hero, so the whole resume card is always readable. Very long song titles trim
  to two lines with an ellipsis instead of pushing the buttons off screen.

## [1.2.2] - 2026-07-06

### Fixed
- **Dink now respects other apps' audio.** Starting playback in another app (for example
  SmartTube) pauses Dink instead of both playing over each other. Previously Dink never
  requested audio focus, so it talked over other apps and the two "playing" sessions
  fought over the remote's media keys, making playback hard to stop. Dink stays paused
  when the other app finishes and picks up focus again when you press play.
- **Mid-track stream errors fixed at the root.** Playback streams over its own dedicated
  SMB connection so background library walks, imports, cover art and tag reads can no
  longer close the connection under a live track. Transient network errors mid-stream now
  retry instead of skipping to the next song, and the idle-connection cleanup no longer
  evicts a connection that still has a file open.
- **Now Playing polish.** Focus returns to the queue after selecting an upcoming track,
  and the source badge shows SMB/CLOUD correctly for remote tracks instead of LOCAL.

## [1.2.1] - 2026-07-02

### Fixed
- **Playback no longer locks up after a network hiccup.** A transient error mid-stream
  (for example the NAS dropping an idle SMB connection) left the player in a dead state:
  play/pause did nothing and the only way out was picking a new song. The player now
  re-prepares the audio engine when recovering, so the automatic skip to the next track
  works and the play button always resumes.

## [1.2] - 2026-07-02

### Changed
- **Artists and Albums are now de-duplicated.** Grouping keys are normalised (case,
  punctuation, diacritics, leading "The", "feat." collaborators) so the same artist or
  album no longer appears several times under slightly different spellings. Collaboration
  tracks are attributed to the primary artist, and the most common raw spelling is shown.
  On a typical library this collapsed 543 artists down to 224. Keys are precomputed at
  import so the library grid loads without recomputing them each time.
- **Selecting an artist now opens that artist's albums** instead of a flat track list, so
  large discographies are easier to browse. Back returns to the previous screen with your
  scroll position and focus restored.

### Added
- **Session resume.** Relaunching Dink restores your last track, queue, and position
  (paused) so you can pick up where you left off.

### Fixed
- Tightened the library grid: smaller titles, more rows on screen, and names no longer
  clip. Down-navigation no longer drifts to the leftmost column.

## [1.1] - 2026-07-01

### Fixed
- Tracks tagged only with **ID3v1** or **APEv2** (older rips and ExactAudioCopy CDs)
  now show their real title / artist / album instead of the filename. Media3 reads
  only ID3v2-at-start, so these came through as filenames; a new tail-tag reader now
  parses ID3v1 and APEv2 over SMB without downloading the file. (~800 tracks fixed on
  a typical library.)
- Corrupt or mis-encoded tags no longer overwrite clean folder-derived names. Text is
  decoded UTF-8-first with a Latin-1 fallback, fields that still look like mojibake are
  rejected, and re-tag now self-heals any previously mangled name from the file path.

### Changed
- **Re-tag no longer re-checks the same tracks every run.** Each track is marked once it
  has been read, so a second press finishes instantly instead of re-scanning the whole
  library. A new **Force full re-tag** button (Settings → Library) re-reads everything —
  use it after editing tags on the server.
- Embedded-tag read timeout raised from 3s to 10s, so slow SMB reads (large embedded
  cover art on a busy NAS) complete instead of timing out.

## [1.0] - 2026-06-30

- Initial release: Android TV internet music player with SMB, cloud and local/USB/SD
  sources, embedded tag + cover-art reading over the network, lyrics (sidecar + online
  providers), audio EQ, D-pad navigation, and an in-app About/licenses screen.
