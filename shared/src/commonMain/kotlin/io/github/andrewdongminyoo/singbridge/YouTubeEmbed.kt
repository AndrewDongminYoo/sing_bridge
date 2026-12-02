package io.github.andrewdongminyoo.singbridge

fun youtubeEmbedHtml(appId: String): String = buildYoutubeEmbedHtml(appId)

internal fun buildYoutubeEmbedHtml(appId: String, catalogHtml: String = youtubeCatalogHtml()): String {
    require(Regex("[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)+").matches(appId))
    return """
        <!doctype html>
        <html lang="ko">
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>
        :root {
          --color-primary: #245e52;
          --color-background: #faf7ef;
          --color-text: #203b34;
          --color-secondary: #60756c;
          --color-border: #d8e1d9;
          --color-subtle: #e9f0e9;
          --color-accent: #e8be62;
          --color-notice: #f6edd5;
          --color-surface: #fff;
          --color-video: #000;
          --color-scrim: rgb(0 0 0 / 45%);
          --color-clear: transparent;
          --radius-control: 12px;
          --radius-card: 20px;
          --radius-badge: 6px;
          --space-4: 0.25rem;
          --space-8: 0.5rem;
          --space-12: 0.75rem;
          --space-16: 1rem;
          --space-24: 1.5rem;
          --space-32: 2rem;
          --type-title: 1.5rem/2.125rem;
          --type-content-title: 1.25rem/1.75rem;
          --type-section: 1.125rem/1.75rem;
          --type-body: 0.875rem/1.375rem;
          --type-label: 0.875rem/1.375rem;
          --type-caption: 0.75rem/1.125rem;
          --type-lyric-jp: 1.125rem/1.8125rem;
          --type-lyric-kr: 1.25rem/1.875rem;
          --touch-target: max(48px, 3rem);
        }
        * { box-sizing: border-box; }
        [hidden] { display: none !important; }
        html { font-size: 16px; }
        /* iOS WebKit scales this with Dynamic Type; every size below is in rem. */
        @supports (font: -apple-system-body) { html { font: -apple-system-body; } }
        body { margin: 0; background: var(--color-background); color: var(--color-text); font: var(--type-body) system-ui; -webkit-user-select: none; user-select: none; -webkit-touch-callout: none; }
        /* Taps on controls never start a selection; lyrics and typed text stay selectable. */
        main { max-width: 720px; margin: auto; padding: var(--space-24); }
        label, input { display: block; }
        input { width: 100%; padding: var(--space-12); margin: var(--space-8) 0; font: inherit; }
        input:not([type="checkbox"]) { min-height: var(--touch-target); border: 1px solid var(--color-border); border-radius: var(--radius-control); background: var(--color-surface); color: var(--color-text); }
        button { appearance: none; -webkit-appearance: none; min-height: var(--touch-target); padding: var(--space-8) var(--space-12); border: 1px solid var(--color-border); border-radius: var(--radius-control); background: var(--color-surface); color: var(--color-primary); font: 700 var(--type-label) system-ui; cursor: pointer; touch-action: manipulation; }
        button:not(:disabled):active { background: var(--color-subtle); box-shadow: inset 0 0 0 1px var(--color-border); }
        button:disabled { background: var(--color-subtle); color: var(--color-secondary); cursor: default; }
        .button-primary:not(:disabled) { background: var(--color-primary); color: var(--color-background); border-color: var(--color-primary); }
        .button-primary:not(:disabled):active { background: var(--color-text); border-color: var(--color-text); box-shadow: none; }
        button:focus-visible, input:focus-visible, summary:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 3px; }
        input[type="checkbox"] { accent-color: var(--color-primary); }
        #lyrics-panel-close, #find-another-song { background: var(--color-clear); }
        #lyrics-panel-open { background: var(--color-subtle); }
        section { overflow-wrap: anywhere; }
        .visually-hidden { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; }
        #practice-screen { overflow-y: auto; position: fixed; inset: 0; width: 100%; height: 100dvh; max-width: 720px; margin: auto; padding: var(--space-12); display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: auto clamp(200px, 30dvh, 300px) auto minmax(0, 1fr); gap: var(--space-8); }
        .practice-header { min-width: 0; }
        .practice-toolbar { display: flex; align-items: center; gap: var(--space-12); min-width: 0; }
        .practice-toolbar button { flex-shrink: 0; }
        #song-result { margin: 0; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font: 700 var(--type-label) system-ui; }
        .player-alert { margin: var(--space-4) 0 0; max-height: 5em; overflow-y: auto; }
        #viewport { min-width: 200px; min-height: 200px; background: var(--color-video); }
        #player, iframe { display: block; width: 100%; height: 100%; border: 0; }
        .playback-meta { display: flex; align-items: center; justify-content: space-between; gap: var(--space-8); }
        #position { margin: 0; font: var(--type-caption) system-ui; font-variant-numeric: tabular-nums; }
        .repeat-option { display: flex; align-items: center; gap: var(--space-8); min-height: var(--touch-target); }
        #repeat-song { width: 20px; height: 20px; padding: 0; margin: 0; }
        #lyric-workspace { min-width: 0; min-height: 0; display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: minmax(6.5rem, 1fr) auto auto; gap: var(--space-8); }
        #lyric-window { position: relative; min-height: 0; overflow-y: auto; overscroll-behavior: contain; overflow-anchor: none; text-align: left; }
        #lyrics-timing { padding-inline: var(--space-12); }
        .lyric-row { white-space: pre-wrap; margin: 0; overflow-wrap: anywhere; min-height: 1.5em; padding-block: var(--space-12); font: 700 var(--type-lyric-jp) system-ui; color: var(--color-secondary); transition: color 240ms ease; }
        button.lyric-row { display: block; width: 100%; min-height: var(--touch-target); padding-inline: 0; border: 0; border-radius: var(--radius-badge); background: var(--color-clear); text-align: inherit; font-family: inherit; }
        button.lyric-row:focus-visible { outline-offset: -2px; }
        button.lyric-row:not(:disabled):active { background: var(--color-subtle); box-shadow: none; }
        .pronunciation-layer { display: block; margin-top: var(--space-4); font: 700 var(--type-lyric-kr) system-ui; color: var(--color-primary); }
        .lyric-row.is-current { color: var(--color-text); }
        @media (prefers-reduced-motion: reduce) { .lyric-row { transition: none; } }
        #lyrics-placeholder { margin: var(--space-12) 0; color: var(--color-secondary); }
        .lyric-meta { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: var(--space-8); }
        .lyric-meta a { color: var(--color-primary); }
        #lyrics-offset-value { margin: 0; font-variant-numeric: tabular-nums; }
        .practice-controls { display: grid; gap: var(--space-8); padding-top: var(--space-8); border-top: 1px solid var(--color-border); }
        .control-row { display: grid; grid-template-columns: calc(var(--space-32) + var(--space-4)) minmax(0, 1fr); align-items: center; gap: var(--space-8); }
        .control-caption { color: var(--color-secondary); font: var(--type-caption) system-ui; }
        .transport-controls, .sync-controls { display: grid; gap: var(--space-8); }
        .transport-controls { grid-template-columns: repeat(2, minmax(0, 1fr)); }
        .sync-controls { grid-template-columns: repeat(3, minmax(0, 1fr)); }
        #lyrics-sync { border-top: 1px solid var(--color-border); }
        #lyrics-sync summary { min-height: var(--touch-target); padding: var(--space-12) var(--space-4); font: 700 var(--type-label) system-ui; cursor: pointer; }
        #lyrics-sync p { margin: 0 0 var(--space-8); color: var(--color-secondary); font: var(--type-caption) system-ui; }
        #sync-status { margin-top: var(--space-8); }
        #sync-status:empty { display: none; }
        @media (max-width: 599px) and (max-height: 620px) {
          .lyric-row { padding-block: var(--space-8); }
          .practice-controls:has(#lyrics-sync[open]) > .control-row { display: none; }
          /* The caption hides on short screens; the timing save result stays visible. */
          #lyrics-sync p:not(#sync-status) { display: none; }
        }
        .practice-controls button { min-width: 0; padding: var(--space-8) var(--space-4); font-variant-numeric: tabular-nums; }
        .transport-controls button { background: var(--color-subtle); }
        #lyrics-panel { width: min(560px, calc(100% - var(--space-24))); max-height: calc(100dvh - var(--space-24)); padding: var(--space-16); border: 1px solid var(--color-border); border-radius: var(--radius-card); background: var(--color-background); color: var(--color-text); overflow-y: auto; overscroll-behavior: contain; }
        #lyrics-panel::backdrop { background: var(--color-scrim); }
        .panel-toolbar { display: flex; align-items: center; justify-content: space-between; gap: var(--space-12); position: sticky; top: calc(-1 * var(--space-16)); padding: var(--space-8) 0; background: var(--color-background); }
        .panel-toolbar h2 { margin: 0; font: 700 var(--type-section) system-ui; }
        @media (min-width: 600px) and (max-height: 480px) {
          #practice-screen { max-width: none; grid-template-columns: minmax(200px, 1fr) minmax(0, 1fr); grid-template-rows: auto minmax(200px, 1fr) auto; }
          .practice-header { grid-column: 1 / -1; }
          #viewport { grid-column: 1; grid-row: 2; }
          .playback-meta { grid-column: 1; grid-row: 3; }
          #lyric-workspace { grid-column: 2; grid-row: 2 / 4; }
        }
        #lyric-window, input { -webkit-user-select: text; user-select: text; -webkit-touch-callout: default; }
        .song-info { flex: 1 1 6rem; font: var(--type-caption) system-ui; min-width: min(100%, 6rem); }
        #song-credits { max-height: 1.5em; overflow-y: auto; margin: var(--space-4) 0; white-space: pre-wrap; }
        #practice-credits, #lyrics-panel-open { flex-shrink: 0; max-width: 100%; padding: var(--space-4) var(--space-8); font: 700 var(--type-caption) system-ui; }
        .page-title { margin: 0; font: 700 var(--type-title) system-ui; }
        .section-title { margin: 0; font: 700 var(--type-section) system-ui; }
        .section-row, .credits-header { display: flex; align-items: center; gap: var(--space-8); }
        .section-row { justify-content: space-between; flex-wrap: wrap; margin-block: var(--space-24) var(--space-12); }
        .caption, .catalog-detail { color: var(--color-secondary); font: var(--type-caption) system-ui; }
        #catalog-status { margin: 0; color: var(--color-secondary); }
        #catalog-status:not(:empty) { margin-block-end: var(--space-12); }
        #catalog-count:empty { display: none; }
        #catalog-list, #credits-list { display: grid; gap: var(--space-12); }
        .catalog-card, .credits-card {
          padding: var(--space-16); border: 1px solid var(--color-border); border-radius: var(--radius-card);
          background: var(--color-surface); color: var(--color-text);
        }
        .catalog-card {
          display: flex; align-items: center; gap: var(--space-12); text-align: start;
          font: var(--type-body) system-ui;
        }
        .catalog-copy { display: grid; gap: var(--space-4); flex: 1; min-inline-size: 0; }
        .content-title { margin: 0; font: 700 var(--type-content-title) system-ui; }
        .catalog-mode { color: var(--color-primary); }
        .catalog-tile {
          display: grid; place-items: center; flex: none; inline-size: 3rem; block-size: 3rem;
          border-radius: var(--radius-control); background: var(--color-subtle);
        }
        .text-action, .icon-action {
          display: inline-flex; align-items: center; gap: var(--space-4); border: 0; background: var(--color-clear);
        }
        .text-action { padding-inline: 0; margin-block-start: var(--space-8); }
        .icon-action { flex: none; justify-content: center; min-inline-size: var(--touch-target); padding: 0; }
        .credits-header { margin-block-end: var(--space-16); }
        .credits-card p { margin: var(--space-4) 0 0; }
        .credits-card dl { display: grid; gap: var(--space-12); margin: var(--space-12) 0 0; }
        .credits-card dd { margin: var(--space-4) 0 0; white-space: pre-wrap; }
        /* Material Symbols Outlined: see composeResources/files/LICENSE-material-symbols.txt. */
        .catalog-icon {
          display: block; flex: none; inline-size: 1.5rem; block-size: 1.5rem; background: var(--color-primary);
          -webkit-mask: var(--icon) center / contain no-repeat; mask: var(--icon) center / contain no-repeat;
        }
        /* cspell:ignore Csvg Cpath */
        .icon-music { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M400-120q-66 0-113-47t-47-113q0-66 47-113t113-47q23 0 42.5 5.5T480-418v-422h240v160H560v400q0 66-47 113t-113 47Z'/%3E%3C/svg%3E"); }
        .icon-chevron { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M504-480 320-664l56-56 240 240-240 240-56-56 184-184Z'/%3E%3C/svg%3E"); background: var(--color-secondary); }
        .icon-back { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='m313-440 224 224-57 56-320-320 320-320 57 56-224 224h487v80H313Z'/%3E%3C/svg%3E"); }
        .icon-info { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M440-280h80v-240h-80v240Zm40-320q17 0 28.5-11.5T520-640q0-17-11.5-28.5T480-680q-17 0-28.5 11.5T440-640q0 17 11.5 28.5T480-600Zm0 520q-83 0-156-31.5T197-197q-54-54-85.5-127T80-480q0-83 31.5-156T197-763q54-54 127-85.5T480-880q83 0 156 31.5T763-763q54 54 85.5 127T880-480q0 83-31.5 156T763-197q-54 54-127 85.5T480-80Zm0-80q134 0 227-93t93-227q0-134-93-227t-227-93q-134 0-227 93t-93 227q0 134 93 227t227 93Zm0-320Z'/%3E%3C/svg%3E"); }
        </style>
        <body><main>
        __CATALOG__
        <section id="discovery-screen" aria-labelledby="discovery-heading">
        <h1 id="discovery-heading" class="page-title" tabindex="-1">노래 찾기</h1>
        <div class="section-row">
        <h2 class="section-title">연습할 노래</h2>
        <span id="catalog-count" class="caption"></span>
        </div>
        <p id="catalog-status" role="status" aria-live="polite"></p>
        <div id="catalog-list"></div>
        <section aria-label="앱 정보">
        <button id="catalog-credits" class="text-action" type="button">
        <span class="catalog-icon icon-info" aria-hidden="true"></span>저작권 안내
        </button>
        </section>
        </section>
        <section id="practice-screen" aria-labelledby="practice-heading" hidden>
        <header class="practice-header">
        <h1 id="practice-heading" class="visually-hidden" tabindex="-1">노래 연습</h1>
        <div class="practice-toolbar">
        <button id="find-another-song" type="button">곡 목록</button>
        <p id="song-result"></p>
        </div>
        <p id="status" class="visually-hidden" role="status" aria-live="polite"></p>
        </header>
        <div id="viewport"><div id="player"></div></div>
        <div class="playback-meta">
        <p id="position">0:00 / 0:00</p>
        <label class="repeat-option"><input id="repeat-song" type="checkbox" checked>한 곡 반복</label>
        </div>
        __LYRICS__
        </section>
        <section id="credits-screen" aria-labelledby="credits-heading" hidden>
        <header class="credits-header">
        <button id="credits-back" class="icon-action" type="button" aria-label="돌아가기">
        <span class="catalog-icon icon-back" aria-hidden="true"></span>
        </button>
        <h1 id="credits-heading" class="page-title" tabindex="-1">저작권 안내</h1>
        </header>
        <div id="credits-list"></div>
        </section>
        </main>
        <script>
        const songResult = document.getElementById('song-result');
        const repeatSong = document.getElementById('repeat-song');
        const status = document.getElementById('status');
        const position = document.getElementById('position');
        const back = document.getElementById('back');
        const forward = document.getElementById('forward');
        const catalogStatus = document.getElementById('catalog-status');
        const discoveryScreen = document.getElementById('discovery-screen');
        const practiceScreen = document.getElementById('practice-screen');
        const creditsScreen = document.getElementById('credits-screen');
        let player = null, ready = false, apiReady = false, foreground = true, visible = false;
        let currentSession = null, creditsOrigin = null, apiFailed = false;
        function playerStatus(message, prominent = false) {
          status.textContent = message;
          status.className = prominent ? 'player-alert' : 'visually-hidden';
        }
        function controls(enabled) { back.disabled = forward.disabled = !enabled; }
        function pause() { if (player && typeof player.pauseVideo === 'function') player.pauseVideo(); }
        function canPlay() { return foreground && !document.hidden && !practiceScreen.hidden && !lyricsPanel.open && visible; }
        function isCurrent(session) { return currentSession === session && !session.failed; }
        function stopSession() {
          const previous = currentSession;
          currentSession = null; ready = false;
          if (previous) {
            previous.controller.abort();
            clearTimeout(previous.lyricTimer); clearTimeout(previous.playerTimer);
          }
          pause();
          if (player) player.destroy();
          player = null;
          controls(false); resetLyrics();
          position.textContent = '0:00 / 0:00';
        }
        function showCatalog() {
          stopSession(); visible = false;
          practiceScreen.hidden = true; creditsScreen.hidden = true; discoveryScreen.hidden = false;
          window.scrollTo?.(0, 0); document.getElementById('discovery-heading').focus();
        }
        document.getElementById('find-another-song').addEventListener('click', showCatalog);
        repeatSong.addEventListener('change', function() { if (ready && player) player.setLoop(repeatSong.checked); });
        window.singBridgePause = function() { foreground = false; pause(); };
        window.singBridgeResume = function() { foreground = true; };
        document.addEventListener('visibilitychange', function() { if (document.hidden) pause(); });
        new IntersectionObserver(function(entries) {
          visible = entries[0].intersectionRatio >= 0.5;
          if (!visible) pause();
        }, { threshold: [0, 0.5, 1] }).observe(document.getElementById('viewport'));
        window.singBridgeYouTubeApiFailed = function() {
          if (apiReady) return;
          apiFailed = true;
          catalogStatus.textContent = 'YouTube에 연결하지 못했어요. 연결을 확인하고 앱을 완전히 종료한 뒤 다시 실행해 주세요.';
        };
        const apiTimer = setTimeout(window.singBridgeYouTubeApiFailed, 15000);
        window.onYouTubeIframeAPIReady = function() {
          clearTimeout(apiTimer); apiReady = true; apiFailed = false; catalogStatus.textContent = '';
        };
        function failPlayer(session, message) {
          if (!isCurrent(session)) return;
          session.failed = true; session.controller.abort();
          clearTimeout(session.playerTimer); clearTimeout(session.lyricTimer);
          ready = false; pause();
          if (player) player.destroy();
          player = null; controls(false); resetLyrics();
          position.textContent = '0:00 / 0:00';
          setLyricStatus('영상 재생이 중단되어 가사 연습을 종료했어요.');
          playerStatus(message, true);
        }
        function matchesSessionVideo(session) {
          if (!isCurrent(session) || !player) return false;
          const videoUrl = player.getVideoUrl();
          const videoId = videoUrl ? new URL(videoUrl).searchParams.get('v') : null;
          if (!videoId || videoId === session.song.videoId) return true;
          failPlayer(session, '선택한 곡이 아닌 영상으로 바뀌어 연습을 멈췄어요. 곡 목록에서 다시 선택해 주세요.');
          songResult.textContent = ''; document.getElementById('song-credits').textContent = '';
          return false;
        }
        function applySessionLyrics(session) {
          if (!isCurrent(session) || !ready || !session.lyricsLoaded || session.controller.signal.aborted) return;
          applyCatalogLyrics(session.song, session.payload);
        }
        async function openCatalogSong(songId) {
          const song = catalogSongs.find(item => item.id === songId);
          if (!song) { catalogStatus.textContent = '목록에서 연습할 곡을 골라 주세요.'; return; }
          if (!song.videoId) { catalogStatus.textContent = '데모 영상을 준비 중이에요. 업로드가 끝나면 연습할 수 있어요.'; return; }
          if (!apiReady) {
            catalogStatus.textContent = apiFailed
              ? 'YouTube에 연결하지 못했어요. 연결을 확인하고 앱을 완전히 종료한 뒤 다시 실행해 주세요.'
              : 'YouTube에 연결하고 있어요. 잠시 후 다시 선택해 주세요.';
            return;
          }
          stopSession();
          const session = { song, controller: new AbortController(), failed: false, lyricsLoaded: false, payload: null };
          currentSession = session;
          discoveryScreen.hidden = true; creditsScreen.hidden = true; practiceScreen.hidden = false;
          songResult.textContent = song.title + ' · ' + song.artist;
          document.getElementById('song-credits').textContent = song.credits;
          document.getElementById('practice-heading').focus();
          catalogStatus.textContent = ''; playerStatus('영상을 준비하고 있어요…');
          const container = document.createElement('div'); container.id = 'player';
          document.getElementById('viewport').replaceChildren(container);
          session.playerTimer = setTimeout(function() {
            if (isCurrent(session) && !ready) failPlayer(session, '영상을 준비하지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }, 15000);
          player = new YT.Player('player', {
            videoId: song.videoId,
            playerVars: { autoplay: 0, controls: 1, fs: 0, playsinline: 1, rel: 0, loop: repeatSong.checked ? 1 : 0,
              playlist: song.videoId, origin: '__APP_ORIGIN__' },
            events: {
              onReady: function() {
                if (!isCurrent(session)) return;
                clearTimeout(session.playerTimer); ready = true; controls(true);
                player.setLoop(repeatSong.checked);
                if (!canPlay()) pause();
                playerStatus('재생 버튼을 눌러 연습을 시작하세요.'); applySessionLyrics(session);
              },
              onStateChange: function(event) {
                if (!isCurrent(session) || !matchesSessionVideo(session)) return;
                if (event.data === 1 && !canPlay()) { pause(); return; }
                const messages = { '0': repeatSong.checked ? '같은 곡을 다시 재생해요.' : '재생이 끝났어요.', '1': '재생 중', '2': '일시정지', '3': '영상을 불러오는 중…' };
                if (messages[event.data]) playerStatus(messages[event.data]);
              },
              onAutoplayBlocked: function() {
                if (!isCurrent(session)) return;
                playerStatus('영상 안의 재생 버튼을 눌러 주세요.', true);
              },
              onError: function(event) {
                failPlayer(session, event.data === 153
                  ? 'YouTube가 앱 연결을 확인하지 못했어요. 곡 목록에서 다시 선택해 주세요. (153)'
                  : '이 곡의 영상을 재생할 수 없어 연습을 멈췄어요. 곡 목록으로 돌아가 주세요.');
              }
            }
          });
          session.lyricTimer = setTimeout(function() {
            if (!isCurrent(session) || session.lyricsLoaded) return;
            session.controller.abort(); setLyricStatus('가사를 불러오지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }, 15000);
          try {
            const payload = await catalogLyricSource.load(song.id, session.controller.signal);
            if (!isCurrent(session) || session.controller.signal.aborted) return;
            session.payload = validateCatalogLyrics(song, payload); session.lyricsLoaded = true;
            clearTimeout(session.lyricTimer); applySessionLyrics(session);
          } catch (_) {
            if (!isCurrent(session) || session.controller.signal.aborted) return;
            clearTimeout(session.lyricTimer); setLyricStatus('가사를 불러오지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }
        }
        function catalogDisplayMode(song) {
          return song.displayMode === 'original-with-hangul' ? '원문 + 한글 읽기' : '원문만 제공';
        }
        function catalogIcon(name) {
          const icon = document.createElement('span');
          icon.className = 'catalog-icon icon-' + name;
          icon.setAttribute('aria-hidden', 'true');
          return icon;
        }
        function creditField(label, value) {
          const field = document.createElement('div');
          const term = document.createElement('dt'), description = document.createElement('dd');
          term.className = 'caption'; term.textContent = label; description.textContent = value;
          field.append(term, description);
          return field;
        }
        function showCredits(origin) {
          creditsOrigin = { practice: !practiceScreen.hidden, focus: origin };
          pause(); practiceScreen.hidden = true; discoveryScreen.hidden = true; creditsScreen.hidden = false;
          const list = document.getElementById('credits-list'); list.replaceChildren();
          for (const song of catalogSongs) {
            const section = document.createElement('section'), heading = document.createElement('h2');
            const artist = document.createElement('p'), fields = document.createElement('dl');
            section.className = 'credits-card';
            heading.className = 'content-title'; heading.textContent = song.title;
            artist.className = 'caption'; artist.textContent = song.artist;
            fields.append(creditField('제공되는 가사', catalogDisplayMode(song)), creditField('저작권 안내', song.credits));
            if (song.videoId) fields.append(creditField('영상', '공식 YouTube 영상'));
            section.append(heading, artist, fields); list.append(section);
          }
          document.getElementById('credits-heading').focus(); window.scrollTo?.(0, 0);
        }
        function closeCredits() {
          creditsScreen.hidden = true;
          practiceScreen.hidden = !creditsOrigin?.practice; discoveryScreen.hidden = !!creditsOrigin?.practice;
          creditsOrigin?.focus?.focus(); creditsOrigin = null;
        }
        document.getElementById('catalog-credits').addEventListener('click', function() { showCredits(this); });
        document.getElementById('practice-credits').addEventListener('click', function() { showCredits(this); });
        document.getElementById('credits-back').addEventListener('click', closeCredits);
        const catalogList = document.getElementById('catalog-list');
        for (const song of catalogSongs) {
          const button = document.createElement('button'); button.type = 'button'; button.className = 'catalog-card';
          const tile = document.createElement('span'); tile.className = 'catalog-tile';
          tile.append(catalogIcon('music'));
          const copy = document.createElement('span'); copy.className = 'catalog-copy';
          const title = document.createElement('span'); title.className = 'content-title'; title.textContent = song.title;
          const detail = document.createElement('span'); detail.className = 'catalog-detail';
          detail.textContent = song.artist + (song.videoId ? '' : ' · 데모 영상 준비 중');
          const mode = document.createElement('span'); mode.className = 'catalog-mode'; mode.textContent = catalogDisplayMode(song);
          copy.append(title, detail, mode);
          button.append(tile, copy, catalogIcon('chevron'));
          button.addEventListener('click', () => openCatalogSong(song.id)); catalogList.append(button);
        }
        if (catalogSongs.length) document.getElementById('catalog-count').textContent = '샘플 ' + catalogSongs.length + '곡';
        if (!catalogSongs.length) catalogStatus.textContent = '아직 연습할 곡이 없어요.';
        function time(seconds) {
          const value = Math.max(0, Math.floor(Number.isFinite(seconds) ? seconds : 0));
          return Math.floor(value / 60) + ':' + String(value % 60).padStart(2, '0');
        }
        function seek(delta) {
          if (!ready || !canPlay()) return;
          const duration = player.getDuration(), current = player.getCurrentTime();
          if (!Number.isFinite(duration) || duration <= 0 || !Number.isFinite(current)) return;
          player.seekTo(Math.max(0, Math.min(duration, current + delta)), true);
        }
        back.addEventListener('click', function() { seek(-5); });
        forward.addEventListener('click', function() { seek(5); });
        setInterval(function() {
          if (ready && !matchesSessionVideo(currentSession)) return;
          refreshLyrics();
          if (!ready) return;
          position.textContent = time(player.getCurrentTime()) + ' / ' + time(player.getDuration());
        }, 250);
        </script>
        <script src="https://www.youtube.com/iframe_api" onerror="window.singBridgeYouTubeApiFailed()"></script>
        </body></html>
    """.trimIndent().replace("__APP_ORIGIN__", "https://$appId")
        .replace("__LYRICS__", youtubeLyricsHtml())
        .replace("__CATALOG__", catalogHtml)
}
