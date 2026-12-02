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
        :root { --control-ink: #263b35; --control-muted: #596d65; --control-border: #c6d0c9; --control-surface: #fff; --control-tint: #edf2ee; --control-focus: #235e52; }
        * { box-sizing: border-box; }
        [hidden] { display: none !important; }
        html { font-size: 16px; }
        /* iOS WebKit scales this with Dynamic Type; every size below is in rem. */
        @supports (font: -apple-system-body) { html { font: -apple-system-body; } }
        body { margin: 0; background: #faf7f0; color: #263b35; font-family: system-ui; font-size: 1rem; -webkit-user-select: none; user-select: none; -webkit-touch-callout: none; }
        /* Taps on controls never start a selection; lyrics and typed text stay selectable. */
        main { max-width: 720px; margin: auto; padding: 16px; }
        label, input { display: block; }
        input { width: 100%; padding: 12px; margin: 8px 0; font: inherit; }
        input:not([type="checkbox"]) { min-height: 48px; border: 1px solid var(--control-border); border-radius: 10px; background: var(--control-surface); color: var(--control-ink); }
        button { appearance: none; -webkit-appearance: none; min-height: 44px; padding: 10px 14px; border: 1px solid var(--control-border); border-radius: 10px; background: var(--control-surface); color: var(--control-ink); font: 600 0.9375rem/1.3 system-ui; cursor: pointer; touch-action: manipulation; }
        button:not(:disabled):active { background: var(--control-tint); box-shadow: inset 0 0 0 1px var(--control-border); }
        button:disabled { background: transparent; color: var(--control-muted); opacity: 0.55; cursor: default; }
        .button-primary:not(:disabled) { background: var(--control-ink); color: #faf7f0; border-color: var(--control-ink); }
        .button-primary:not(:disabled):active { background: var(--control-focus); border-color: var(--control-focus); box-shadow: none; }
        button:focus-visible, input:focus-visible, summary:focus-visible { outline: 2px solid var(--control-focus); outline-offset: 3px; }
        input[type="checkbox"] { accent-color: var(--control-ink); }
        #lyrics-panel-close, #find-another-song { background: transparent; }
        #lyrics-panel-open { background: var(--control-tint); }
        section { overflow-wrap: anywhere; }
        .visually-hidden { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; }
        #practice-screen { overflow-y: auto; position: fixed; inset: 0; width: 100%; height: 100dvh; max-width: 720px; margin: auto; padding: 12px; display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: auto clamp(200px, 30dvh, 300px) auto minmax(0, 1fr); gap: 8px; }
        .practice-header { min-width: 0; }
        .practice-toolbar { display: flex; align-items: center; gap: 12px; min-width: 0; }
        .practice-toolbar button { flex-shrink: 0; }
        #song-result { margin: 0; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 600; }
        .player-alert { margin: 4px 0 0; max-height: 5em; overflow-y: auto; }
        #viewport { min-width: 200px; min-height: 200px; background: #000; }
        #player, iframe { display: block; width: 100%; height: 100%; border: 0; }
        .playback-meta { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
        #position { margin: 0; font-variant-numeric: tabular-nums; }
        .repeat-option { display: flex; align-items: center; gap: 6px; min-height: 32px; }
        #repeat-song { width: 20px; height: 20px; padding: 0; margin: 0; }
        #lyric-workspace { min-width: 0; min-height: 0; display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: minmax(6.5rem, 1fr) auto auto; gap: 8px; }
        #lyric-window { position: relative; min-height: 0; overflow-y: auto; overscroll-behavior: contain; overflow-anchor: none; text-align: left; }
        #lyrics-timing { padding-inline: 12px; }
        .lyric-row { white-space: pre-wrap; margin: 0; line-height: 1.5; overflow-wrap: anywhere; min-height: 1.5em; padding-block: 14px; font-size: 1.35rem; font-weight: 700; color: #596d65; transition: color 240ms ease; }
        button.lyric-row { display: block; width: 100%; padding-inline: 0; border: 0; border-radius: 6px; background: transparent; text-align: inherit; font-family: inherit; }
        button.lyric-row:focus-visible { outline-offset: -2px; }
        button.lyric-row:not(:disabled):active { background: var(--control-tint); box-shadow: none; }
        .pronunciation-layer { display: block; margin-top: 6px; font-size: 1rem; font-weight: 500; color: #235e52; }
        .lyric-row.is-current { color: #263b35; }
        @media (prefers-reduced-motion: reduce) { .lyric-row { transition: none; } }
        #lyrics-placeholder { margin: 12px 0; color: #596d65; }
        .lyric-meta { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 6px; font-size: 0.875rem; }
        .lyric-meta a { color: #235e52; }
        #lyrics-offset-value { margin: 0; font-variant-numeric: tabular-nums; }
        .practice-controls { display: grid; gap: 8px; padding-top: 8px; border-top: 1px solid var(--control-border); }
        .control-row { display: grid; grid-template-columns: 36px minmax(0, 1fr); align-items: center; gap: 8px; }
        .control-caption { color: var(--control-muted); font-size: 0.6875rem; font-weight: 600; line-height: 1.4; }
        .transport-controls, .sync-controls { display: grid; gap: 6px; }
        .transport-controls { grid-template-columns: repeat(2, minmax(0, 1fr)); }
        .sync-controls { grid-template-columns: repeat(3, minmax(0, 1fr)); }
        #lyrics-sync { border-top: 1px solid var(--control-border); }
        #lyrics-sync summary { min-height: 44px; padding: 12px 4px; font-size: 0.8125rem; font-weight: 600; cursor: pointer; }
        #lyrics-sync p { margin: 0 0 8px; color: var(--control-muted); font-size: 0.75rem; }
        #sync-status { margin-top: 8px; }
        #sync-status:empty { display: none; }
        @media (max-width: 599px) and (max-height: 620px) {
          .lyric-row { font-size: 1.2rem; padding-block: 8px; }
          .pronunciation-layer { font-size: 0.875rem; }
          .practice-controls:has(#lyrics-sync[open]) > .control-row { display: none; }
          /* The caption hides on short screens; the timing save result stays visible. */
          #lyrics-sync p:not(#sync-status) { display: none; }
        }
        .practice-controls button { min-width: 0; padding: 8px 4px; font-size: 0.8125rem; font-variant-numeric: tabular-nums; }
        .transport-controls button { background: var(--control-tint); }
        .practice-controls button:disabled { background: transparent; }
        #lyrics-panel { width: min(560px, calc(100% - 24px)); max-height: calc(100dvh - 24px); padding: 16px; border: 1px solid #c6d0c9; border-radius: 16px; background: #faf7f0; color: #263b35; overflow-y: auto; overscroll-behavior: contain; }
        #lyrics-panel::backdrop { background: rgb(0 0 0 / 45%); }
        .panel-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 12px; position: sticky; top: -16px; padding: 8px 0; background: #faf7f0; }
        .panel-toolbar h2 { margin: 0; font-size: 1.2rem; }
        @media (min-width: 600px) and (max-height: 480px) {
          #practice-screen { max-width: none; grid-template-columns: minmax(200px, 1fr) minmax(0, 1fr); grid-template-rows: auto minmax(200px, 1fr) auto; }
          .practice-header { grid-column: 1 / -1; }
          #viewport { grid-column: 1; grid-row: 2; }
          .playback-meta { grid-column: 1; grid-row: 3; }
          #lyric-workspace { grid-column: 2; grid-row: 2 / 4; }
        }
        #lyric-window, input { -webkit-user-select: text; user-select: text; -webkit-touch-callout: default; }
        #catalog-list { display: grid; gap: 12px; margin-block: 20px; }
        #catalog-list button { text-align: left; padding: 16px; }
        .catalog-detail { display: block; margin-top: 6px; font-size: 0.8125rem; font-weight: 400; color: var(--control-muted); }
        .song-info { flex: 1 1 6rem; font-size: 0.75rem; min-width: min(100%, 6rem); }
        #song-credits { max-height: 1.5em; overflow-y: auto; margin: 4px 0; white-space: pre-wrap; }
        #practice-credits, #lyrics-panel-open { flex-shrink: 0; max-width: 100%; padding: 4px 8px; font-size: 0.75rem; }
        #credits-list section { margin-block: 24px; }
        #credits-list p { white-space: pre-wrap; }
        </style>
        <body><main>
        __CATALOG__
        <section id="discovery-screen" aria-labelledby="discovery-heading">
        <h1 id="discovery-heading" tabindex="-1">노래 찾기</h1>
        <p>연습할 곡을 골라 주세요.</p>
        <p id="catalog-status" role="status" aria-live="polite"></p>
        <div id="catalog-list"></div>
        <section aria-label="앱 정보"><button id="catalog-credits" type="button">저작권 안내</button></section>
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
        <button id="credits-back" type="button">돌아가기</button>
        <h1 id="credits-heading" tabindex="-1">저작권 안내</h1>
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
        function showCredits(origin) {
          creditsOrigin = { practice: !practiceScreen.hidden, focus: origin };
          pause(); practiceScreen.hidden = true; discoveryScreen.hidden = true; creditsScreen.hidden = false;
          const list = document.getElementById('credits-list'); list.replaceChildren();
          for (const song of catalogSongs) {
            const section = document.createElement('section'), heading = document.createElement('h2'), text = document.createElement('p');
            heading.textContent = song.title + ' · ' + song.artist; text.textContent = song.credits;
            section.append(heading, text); list.append(section);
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
          const button = document.createElement('button'); button.type = 'button'; button.textContent = song.title;
          const detail = document.createElement('span'); detail.className = 'catalog-detail';
          detail.textContent = song.artist + (song.videoId ? '' : ' · 데모 영상 준비 중'); button.append(detail);
          button.addEventListener('click', () => openCatalogSong(song.id)); catalogList.append(button);
        }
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
