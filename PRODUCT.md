# SingBridge

SingBridge is a song-practice app for Korean-speaking users who want to sing Japanese songs.
It brings an official video, synchronized original lyrics, and repeated listening into one practice experience on Android and iOS.
Where a song's permissions allow it, manually authored Hangul readings help users follow the Japanese lyrics.

This document is the single source of truth for the product's audience, value, experience, business model, and boundaries.
Product decisions are maintained here.

## Who it serves and what it helps them do

The primary user wants to practice a Japanese song, including passages they cannot comfortably read or follow at full speed.
Their task is to listen to a phrase, locate its words, try singing it, and return to it as often as needed.

SingBridge keeps those actions together so the user can concentrate on practice without repeatedly finding the same point in a video or moving between separate lyric and playback screens.
Its value is a clear, repeatable practice flow: know where you are in the song, return to the phrase you want, and choose how much reading support to show.

The product focuses on Japanese songs for Korean-speaking users.
A song remains useful for practice when only its original lyrics are permitted; Hangul readings are optional support, not a promise attached to every song.

## The practice experience

### Choose a catalog song

**노래 찾기** presents a selected catalog of songs available for practice.
Each song identifies its title, artist, video, lyric display mode, and credits.
The user chooses from this catalog rather than assembling a practice session from arbitrary video links and public lyric search results.

### Listen and follow

Selecting a song opens its visible official YouTube player.
Playback starts when the user chooses to play.
Timed lyrics highlight the current passage and follow the video's playback position.

A song has one of two lyric experiences:

- **Original only:** Japanese lyrics without Hangul readings.
- **Original with Hangul:** Each original line has its manually authored Hangul reading directly below it.

The original-only experience does not deliver hidden Hangul readings to the app.
The song's permissions determine its display mode.

### Rehearse and repeat

The user can tap a lyric to seek to that phrase and begin playback, move backward or forward, and repeat the song.
Timing adjustment aligns the lyric display with the user's practice session.
That adjustment lasts only for the session.
Lyrics can be hidden when the user wants to practice without reading them.

Opening a song, returning from another screen, or bringing the app back to the foreground does not start playback automatically.
Leaving practice or backgrounding the app pauses playback.
If the selected video becomes unavailable or another video replaces it, the app ends that song's practice with an explanation.
It does not continue showing lyrics against an unrelated recording.

### Understand the song's credits

The current song's credit text appears alongside its lyrics.
A full credits screen is accessible from practice and the app information area.
Opening credits pauses playback; returning preserves the session's timing adjustment without resuming automatically.

## Personal-file practice

**내 노래** lets users import their own audio and a matching LRC file, which contains lyrics with line timestamps.
**파일 연습** provides local playback, seeking, current-line highlighting, selected-line repeat, and lyric hiding.
The last imported song can be restored when the app is reopened.
Imported lyrics display their original text without generated pronunciation.

This is a separate practice mode for user-supplied files.
It does not provide a way to save or export catalog lyrics, and catalog subscription access does not redefine this local-file flow.

## Content and trust

A song enters the catalog only with permission covering the app's use of its lyrics.
Finding lyrics in a public database does not establish that permission.
Song availability must respect the applicable territory, license term, and access conditions.
The associated video must support official embedded playback in South Korea on Android and iOS and must not be designated as made for kids.

The following principles apply to catalog content:

- Original lyrics are the baseline; Hangul readings require permission for that song.
- The app does not generate or edit catalog pronunciation through AI, or send catalog lyrics to external AI services.
- Catalog lyrics are not available for offline storage, download, saved practices, export, or sharing.
- Required copyright, writer, and publisher information remains visible through the song's credits.
- Lyric text is excluded from analytics events, logs, and crash reports.
- If lyrics cannot be loaded, the video can still be used without stale or substituted lyric text.

The catalog is an online practice experience.
Personal-file practice has its own local storage and playback behavior.

## Business model and access

An active monthly subscription provides access to catalog lyrics.
Users without an active subscription can browse the catalog and use its video player; the lyric area explains the subscription requirement.
A subscription grants access for practice, not ownership of the lyrics.

Catalog access is bounded by each song's permissions as well as the user's subscription.
The app records per-song lyric displays for rights reporting, separately from overall app usage.
Reports must avoid duplicate counting and must not contain lyric text.
The reporting unit must be agreed with the rights holder and cover cases such as repetition, reopening a song, and reading lyrics without starting playback.

## Product boundaries

SingBridge is centered on practicing songs in a licensed catalog and practicing personal audio files.
It does not serve as a general video or lyric search engine, or a tool for users to create and distribute pronunciation layers.

Catalog breadth is governed by permission and suitability for practice.
The product does not promise access to every requested Japanese song or identical lyric support across all songs.

## What a good experience means

A user can select a song, understand the available lyric support, follow the current phrase, and return to a difficult passage with little interruption.
Reading support stays legible and usable on small screens and with larger text.
Playback responds predictably to navigation, interruptions, and errors.
Subscription requirements and song credits are understandable within the practice experience.

Product evaluation should establish whether this flow helps the intended audience practice effectively and return to practice.
Lyric display counts support rights reporting; they alone do not demonstrate user satisfaction or learning progress.
