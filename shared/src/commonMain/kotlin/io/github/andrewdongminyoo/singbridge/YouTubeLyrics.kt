package io.github.andrewdongminyoo.singbridge

internal fun youtubeLyricsHtml(): String = """
    <section id="lyric-workspace" aria-label="가사 연습">
    <div id="lyric-window" tabindex="0" aria-label="가사">
    <p id="lyrics-placeholder">가사를 불러오고 있어요…</p>
    <div id="lyrics-timing" role="group" aria-label="시간에 맞춘 가사" hidden></div>
    <p id="lyrics-plain" class="lyric-plain"></p>
    </div>
    <div class="lyric-meta">
    <section id="song-info" class="song-info" aria-label="곡 정보 · 저작권">
    <p id="song-credits"></p>
    <p id="lyrics-offset-value" role="status" aria-live="polite" aria-label="가사 시간 조정">원래 시간</p>
    </section>
    <button id="practice-credits" type="button">저작권 안내</button>
    <button id="lyrics-panel-open" type="button">가사·설정</button>
    </div>
    <footer class="practice-controls" aria-label="연습 조작">
    <div class="control-row" role="group" aria-labelledby="transport-caption">
    <span id="transport-caption" class="control-caption">재생<br>이동</span>
    <div class="transport-controls">
    <button id="back" type="button" disabled>5초 뒤로</button>
    <button id="forward" type="button" disabled>5초 앞으로</button>
    </div>
    </div>
    <details id="lyrics-sync">
    <summary>가사 싱크 조절</summary>
    <p>노래 위치는 그대로 두고 가사 표시 시점만 바꿔요.</p>
    <div class="sync-controls" role="group" aria-label="가사 표시 시점 조절">
    <button id="lyrics-earlier" type="button" disabled>0.5초 일찍</button>
    <button id="lyrics-later" type="button" disabled>0.5초 늦게</button>
    <button id="lyrics-reset" type="button" disabled>초기화</button>
    </div>
    <p id="sync-status" role="status" aria-live="polite"></p>
    </details>
    </footer>
    <dialog id="lyrics-panel" aria-labelledby="lyrics-panel-heading">
    <div class="panel-toolbar">
    <h2 id="lyrics-panel-heading">가사·설정</h2>
    <button id="lyrics-panel-close" type="button">닫기</button>
    </div>
    <p id="lyrics-status" role="status" aria-live="polite"></p>
    <button id="toggle-lyrics" type="button">가사 숨기기</button>
    <details><summary>시간 직접 입력</summary>
    <label for="lyrics-offset">가사 시간 조정 (초)</label>
    <input id="lyrics-offset" type="number" min="-600" max="600" step="0.1" value="0" disabled>
    <p>양수는 가사를 늦게, 음수는 일찍 보여 줍니다. ±600초까지 조정할 수 있어요.</p>
    </details>
    </dialog>
    </section>
    <script>
    const lyricsPanel = document.getElementById('lyrics-panel');
    function openLyricsPanel() {
      pause();
      lyricsPanel.showModal();
    }
    document.getElementById('lyrics-panel-open').addEventListener('click', openLyricsPanel);
    document.getElementById('lyrics-panel-close').addEventListener('click', () => lyricsPanel.close());
    const lyricsOffset = document.getElementById('lyrics-offset');
    const lyricsEarlier = document.getElementById('lyrics-earlier');
    const lyricsLater = document.getElementById('lyrics-later');
    const lyricsReset = document.getElementById('lyrics-reset');
    const lyricWindow = document.getElementById('lyric-window');
    const lyricList = document.getElementById('lyrics-timing');
    let lyricRows = [], activeLyricIndex = -1, followDirty = true;
    let manualUntil = 0, lyricPointerDown = false;
    let lyricGesture = null;
    function suspendLyricFollow() { manualUntil = Date.now() + 4000; followDirty = true; }
    lyricWindow.addEventListener('wheel', suspendLyricFollow, { passive: true });
    lyricWindow.addEventListener('pointerdown', function(event = {}) {
      lyricGesture = { id: event.pointerId, x: event.clientX, y: event.clientY,
        scrollTop: lyricWindow.scrollTop, cancelled: lyricPointerDown || event.isPrimary === false };
      lyricPointerDown = true; suspendLyricFollow();
      lyricWindow.scrollTo({ top: lyricWindow.scrollTop, behavior: 'instant' });
    });
    function releaseLyricPointer() {
      if (!lyricPointerDown) return;
      lyricPointerDown = false; suspendLyricFollow();
    }
    window.addEventListener('pointerup', releaseLyricPointer);
    window.addEventListener('pointermove', function(event) {
      if (lyricPointerDown && lyricGesture && event.pointerId === lyricGesture.id &&
          Math.hypot(event.clientX - lyricGesture.x, event.clientY - lyricGesture.y) > 8) lyricGesture.cancelled = true;
    });
    window.addEventListener('pointercancel', function() {
      if (lyricGesture) lyricGesture.cancelled = true;
      releaseLyricPointer();
    });
    lyricWindow.addEventListener('scroll', function() {
      if (lyricPointerDown && lyricGesture && Math.abs(lyricWindow.scrollTop - lyricGesture.scrollTop) > 4) lyricGesture.cancelled = true;
    }, { passive: true });
    lyricWindow.addEventListener('keydown', function(event) {
      if (['ArrowUp', 'ArrowDown', 'PageUp', 'PageDown', 'Home', 'End', ' '].includes(event.key)) suspendLyricFollow();
    });
    if (typeof ResizeObserver !== 'undefined') new ResizeObserver(function() {
      followDirty = true;
    }).observe(lyricWindow);
    let lyricLines = [], lyricAdjustment = 0, lyricsHidden = false;
    const lyricsStatus = document.getElementById('lyrics-status');
    function setLyricStatus(message) {
      lyricsStatus.textContent = message;
      document.getElementById('lyrics-placeholder').textContent = message;
    }
    function resetLyrics() {
      document.getElementById('lyrics-sync').open = false;
      if (lyricsPanel.open) lyricsPanel.close();
      lyricWindow.scrollTop = 0;
      lyricLines = []; lyricAdjustment = 0; lyricsHidden = false;
      lyricsOffset.value = '0'; lyricsOffset.disabled = true;
      document.getElementById('toggle-lyrics').textContent = '가사 숨기기';
      setLyricStatus('가사를 불러오고 있어요…');
      renderTimedLyrics(); refreshLyrics();
    }
    function applyCatalogLyrics(song, payload) {
      const valid = validateCatalogLyrics(song, payload);
      lyricLines = groupCatalogLyrics(valid?.lines || []);
      lyricsOffset.disabled = !lyricLines.length;
      setLyricStatus(lyricLines.length ? '' : '이 곡의 가사가 아직 없어요. 영상은 재생할 수 있어요.');
      renderTimedLyrics(); refreshLyrics();
    }
    document.getElementById('toggle-lyrics').addEventListener('click', function() {
      lyricsHidden = !lyricsHidden;
      this.textContent = lyricsHidden ? '가사 보기' : '가사 숨기기';
      refreshLyrics();
    });
    function renderTimedLyrics() {
      lyricRows = []; activeLyricIndex = -1; followDirty = true;
      manualUntil = 0; lyricPointerDown = false; lyricGesture = null;
      lyricList.replaceChildren();
      for (let i = 0; i < lyricLines.length; i++) {
        const row = document.createElement(lyricLines[i].text ? 'button' : 'p');
        row.id = 'lyric-line-' + i; row.className = 'lyric-row';
        for (const part of lyricLines[i].parts) {
          const target = lyricLines[i].parts.length === 1 ? row : document.createElement('span');
          target.textContent = part.text;
          if (part.hangul) {
            const reading = document.createElement('span'); reading.className = 'pronunciation-layer';
            reading.textContent = part.hangul; target.append(reading);
          }
          if (target !== row) { target.style.display = 'block'; row.append(target); }
        }
        if (lyricLines[i].text) {
          row.type = 'button'; row.title = '이 구절부터 재생';
          row.addEventListener('click', function(event) {
            if (event.detail > 0 && lyricGesture?.cancelled) return;
            if (lyricsHidden || lyricRows[i] !== row || !ready || !canPlay() || !player) return;
            const duration = player.getDuration(), target = Math.max(0, lyricLines[i].time + lyricAdjustment);
            if (!Number.isFinite(duration) || duration <= 0 || !Number.isFinite(target) || target >= duration) return;
            player.seekTo(target, true); player.playVideo();
            manualUntil = 0; lyricPointerDown = false; followDirty = true;
            refreshLyrics();
          });
        } else row.setAttribute('aria-hidden', 'true');
        lyricRows.push(row); lyricList.append(row);
      }
    }

    function followLyric(index) {
      if (activeLyricIndex !== index) {
        const previous = lyricRows[activeLyricIndex];
        if (previous) { previous.className = 'lyric-row'; previous.removeAttribute('aria-current'); }
        const current = lyricRows[index];
        if (current) { current.className = 'lyric-row is-current'; current.setAttribute('aria-current', 'true'); }
        activeLyricIndex = index; followDirty = true;
      }
      if (!followDirty || !lyricRows.length || lyricPointerDown || Date.now() < manualUntil ||
          !ready || lyricsHidden || practiceScreen.hidden || lyricsPanel.open || !foreground || document.hidden || lyricWindow.clientHeight <= 0) return;
      const height = lyricWindow.clientHeight;
      const inset = height / 2 + 'px';
      if (lyricList.style.paddingBlock !== inset) lyricList.style.paddingBlock = inset;
      const row = lyricRows[index >= 0 ? index : player.getCurrentTime() >= player.getDuration() ? lyricRows.length - 1 : 0];
      const top = Math.max(0, row.offsetTop - Math.max(0, (height - row.offsetHeight) / 2));
      const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      lyricWindow.scrollTo({ top, behavior: reduced ? 'instant' : 'smooth' });
      followDirty = false;
    }

    function refreshLyrics() {
      updateOffsetControls();
      const placeholder = document.getElementById('lyrics-placeholder');
      placeholder.hidden = lyricLines.length > 0 && !lyricsHidden;
      placeholder.textContent = lyricsHidden ? '가사를 숨겼어요.' : lyricsStatus.textContent;
      lyricList.hidden = lyricsHidden || !lyricLines.length;
      let index = -1;
      if (ready && player && lyricLines.length) {
        const position = player.getCurrentTime(), duration = player.getDuration();
        if (Number.isFinite(position) && Number.isFinite(duration) && duration > 0 && position < duration) {
          const lyricTime = position - lyricAdjustment;
          let low = 0, high = lyricLines.length;
          while (low < high) {
            const middle = Math.floor((low + high) / 2);
            if (lyricLines[middle].time <= lyricTime) low = middle + 1;
            else high = middle;
          }
          index = low - 1;
        }
      }
      followLyric(index);
    }

    function updateOffsetControls() {
      const enabled = ready && lyricLines.length > 0;
      lyricsEarlier.disabled = !enabled || lyricAdjustment <= -600;
      lyricsLater.disabled = !enabled || lyricAdjustment >= 600;
      lyricsReset.disabled = !enabled || lyricAdjustment === 0;
      const text = lyricAdjustment === 0 ? '원래 시간' : Math.abs(lyricAdjustment) + (lyricAdjustment < 0 ? '초 일찍' : '초 늦게');
      const output = document.getElementById('lyrics-offset-value');
      if (output.textContent !== text) output.textContent = text;
    }

    function adjustLyrics(value) {
      if (!ready || !lyricLines.length || !Number.isFinite(value)) return;
      lyricAdjustment = Math.max(-600, Math.min(600, Number(value.toFixed(1))));
      lyricsOffset.value = String(lyricAdjustment); refreshLyrics();
    }
    lyricsEarlier.addEventListener('click', () => adjustLyrics(lyricAdjustment - 0.5));
    lyricsLater.addEventListener('click', () => adjustLyrics(lyricAdjustment + 0.5));
    lyricsReset.addEventListener('click', () => adjustLyrics(0));

    lyricsOffset.addEventListener('change', function() {
      if (!ready || !lyricLines.length) return;
      const value = Number(lyricsOffset.value);
      if (!Number.isFinite(value) || Math.abs(value) > 600) {
        lyricsOffset.value = String(lyricAdjustment);
        lyricsStatus.textContent = '시간 조정은 -600초부터 600초까지 입력해 주세요.';
        return;
      }
      lyricAdjustment = value; refreshLyrics();
    });

    </script>
""".trimIndent()
