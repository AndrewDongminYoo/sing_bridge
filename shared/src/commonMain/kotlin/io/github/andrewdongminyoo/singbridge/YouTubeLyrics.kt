package io.github.andrewdongminyoo.singbridge

internal fun youtubeLyricsHtml(): String = """
    <section id="lyric-workspace" aria-label="가사 연습">
    <section id="song-info" class="song-info" aria-label="곡 정보 · 저작권">
    <p id="song-credits" class="caption"></p>
    </section>
    <div id="lyric-window" tabindex="0" aria-label="가사">
    <p id="lyrics-placeholder">가사를 불러오고 있어요…</p>
    <div id="subscription-actions" hidden>
    <button id="subscribe" type="button" hidden>월간 구독</button>
    <button id="restore-purchase" type="button" hidden>구매 복원</button>
    <button id="retry-subscription" type="button" hidden>다시 확인</button>
    <p id="subscription-notice" role="status" class="caption"></p>
    </div>
    <div id="lyrics-timing" role="group" aria-label="시간에 맞춘 가사" hidden></div>
    <p id="lyrics-plain" class="lyric-plain"></p>
    <button id="practice-credits" class="text-action" type="button">
    <span class="catalog-icon icon-info" aria-hidden="true"></span>곡 정보와 크레딧 보기
    </button>
    <p class="caption lyric-hint">가사를 누르면 그 구절부터 재생돼요.</p>
    <details id="lyrics-sync">
    <summary class="practice-action">
    <span class="catalog-icon icon-tune" aria-hidden="true"></span>가사 타이밍 조정
    </summary>
    <div class="sync-panel">
    <p id="lyrics-offset-value" role="status" aria-live="polite" aria-label="가사 시간 조정">원래 시간</p>
    <p>노래 위치는 그대로 두고 가사 표시 시점만 바꿔요.</p>
    <div class="sync-controls" role="group" aria-label="가사 표시 시점 조절">
    <button id="lyrics-earlier" class="practice-action" type="button" disabled>
    <span class="catalog-icon icon-rewind" aria-hidden="true"></span><span>0.5초 빠르게</span>
    </button>
    <button id="lyrics-later" class="practice-action" type="button" disabled>
    <span class="catalog-icon icon-forward" aria-hidden="true"></span><span>0.5초 늦게</span>
    </button>
    <button id="lyrics-reset" class="practice-action" type="button" disabled>
    <span class="catalog-icon icon-reset" aria-hidden="true"></span>초기화
    </button>
    </div>
    <button id="lyrics-panel-open" class="practice-action" type="button">시간 직접 입력 열기</button>
    <p id="sync-status" role="status" aria-live="polite"></p>
    </div>
    </details>
    <p class="caption lyric-hint">싱크 조정은 이번 연습에만 적용돼요.</p>
    </div>
    <footer class="practice-controls" aria-label="연습 조작">
    <button id="previous-phrase" class="practice-action" type="button" disabled>
    <span class="catalog-icon icon-skip-previous" aria-hidden="true"></span>이전 구절
    </button>
    <button id="next-phrase" class="practice-action" type="button" disabled>
    <span class="catalog-icon icon-skip-next" aria-hidden="true"></span>다음 구절
    </button>
    <button id="toggle-lyrics" class="practice-action" type="button">가사 숨기기</button>
    <button id="repeat-song" class="practice-action" type="button">
    <span class="catalog-icon icon-repeat" aria-hidden="true"></span><span id="repeat-label">곡 반복 끄기</span>
    </button>
    </footer>
    <dialog id="lyrics-panel" aria-labelledby="lyrics-panel-heading">
    <div class="panel-toolbar">
    <h2 id="lyrics-panel-heading">가사·설정</h2>
    <button id="lyrics-panel-close" type="button">닫기</button>
    </div>
    <p id="lyrics-status" role="status" aria-live="polite"></p>
    <details><summary>시간 직접 입력</summary>
    <label for="lyrics-offset">가사 시간 조정 (초)</label>
    <input id="lyrics-offset" type="number" min="-600" max="600" step="0.1" value="0" disabled>
    <p>양수는 가사를 늦게, 음수는 일찍 보여 줍니다. ±600초까지 조정할 수 있어요.</p>
    </details>
    </dialog>
    </section>
    <script>
    const lyricsPanel = document.getElementById('lyrics-panel');
    const lyricsSync = document.getElementById('lyrics-sync');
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
    const previousPhrase = document.getElementById('previous-phrase');
    const nextPhrase = document.getElementById('next-phrase');
    previousPhrase.addEventListener('click', () => movePhrase(-1));
    nextPhrase.addEventListener('click', () => movePhrase(1));
    const lyricWindow = document.getElementById('lyric-window');
    const lyricList = document.getElementById('lyrics-timing');
    let lyricRows = [], phraseIndices = [], activeLyricIndex = -1, selectedLyricIndex = -1, followDirty = true;
    let lyricPresentation = [];
    let manualUntil = 0, lyricPointerDown = false;
    let lyricGesture = null;
    lyricsSync.addEventListener('toggle', () => {
      followDirty = true;
      if (lyricsSync.open) lyricWindow.scrollTo({ top: lyricWindow.scrollTop, behavior: 'instant' });
      else { manualUntil = 0; refreshLyrics(); }
    });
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
    function resetLyrics(message = '가사를 불러오고 있어요…') {
      lyricsSync.open = false;
      if (lyricsPanel.open) lyricsPanel.close();
      lyricWindow.scrollTop = 0;
      lyricLines = []; lyricAdjustment = 0; lyricsHidden = false;
      lyricsOffset.value = '0'; lyricsOffset.disabled = true;
      updateLyricsToggle();
      setLyricStatus(message);
      renderTimedLyrics(); refreshLyrics();
    }
    function applyCatalogLyrics(song, payload) {
      const valid = validateCatalogLyrics(song, payload);
      lyricLines = groupCatalogLyrics(valid?.lines || []);
      lyricsOffset.disabled = !lyricLines.length;
      setLyricStatus(lyricLines.length ? '' : '이 곡의 가사가 아직 없어요. 영상은 재생할 수 있어요.');
      renderTimedLyrics(); refreshLyrics();
    }
    const lyricsToggle = document.getElementById('toggle-lyrics');
    function updateLyricsToggle() {
      lyricsToggle.textContent = lyricsHidden ? '가사 보기' : '가사 숨기기';
      lyricsToggle.className = lyricsHidden ? 'practice-action lyrics-hidden' : 'practice-action';
    }
    lyricsToggle.addEventListener('click', function() {
      lyricsHidden = !lyricsHidden;
      updateLyricsToggle();
      refreshLyrics();
      maybeReportLyricDisplay(currentSession);
    });
    function renderTimedLyrics() {
      lyricRows = []; activeLyricIndex = -1; followDirty = true;
      selectedLyricIndex = -1; lyricPresentation = []; phraseIndices = [];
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
          phraseIndices.push(i);
          row.type = 'button'; row.title = '이 구절부터 재생';
          updateLyricCard(row, i, '');
          row.addEventListener('click', function(event) {
            if (event.detail > 0 && lyricGesture?.cancelled) return;
            if (lyricsHidden || lyricRows[i] !== row) return;
            seekToPhrase(i);
          });
        } else row.setAttribute('aria-hidden', 'true');
        lyricRows.push(row); lyricList.append(row);
      }
    }

    function lyricIndexAt(position, offset = 0) {
      let low = 0, high = lyricLines.length;
      while (low < high) {
        const middle = Math.floor((low + high) / 2);
        if (lyricLines[middle].time + offset <= position) low = middle + 1;
        else high = middle;
      }
      return low - 1;
    }

    function phraseTarget(index) {
      return Math.max(0, lyricLines[index].time + lyricAdjustment);
    }

    function reachablePhrases(duration) {
      if (!Number.isFinite(duration) || duration <= 0) return [];
      return phraseIndices.filter(index => phraseTarget(index) < duration);
    }

    function movePhrase(direction) {
      if (!ready || !player) return;
      const position = player.getCurrentTime(), duration = player.getDuration();
      const candidates = reachablePhrases(duration);
      if (!Number.isFinite(position) || !candidates.length) return;
      let reference;
      if (candidates.includes(selectedLyricIndex) && Math.abs(position - phraseTarget(selectedLyricIndex)) <= 0.001) {
        reference = selectedLyricIndex;
      } else if (position === 0 && phraseTarget(candidates[0]) === 0) {
        reference = candidates[0];
      } else {
        reference = lyricIndexAt(position, lyricAdjustment);
      }
      const active = position < duration ? candidates.indexOf(reference) : -1;
      let destination;
      if (active >= 0) {
        destination = candidates[Math.max(0, Math.min(candidates.length - 1, active + direction))];
      } else if (direction < 0) {
        destination = candidates.findLast(i => phraseTarget(i) < position) ?? candidates[0];
      } else {
        destination = candidates.find(i => phraseTarget(i) > position) ?? candidates[candidates.length - 1];
      }
      seekToPhrase(destination);
    }

    function seekToPhrase(index) {
      if (!ready || !canPlay() || !player || !currentSession || !matchesSessionVideo(currentSession)) return;
      const duration = player.getDuration(), target = phraseTarget(index);
      if (!Number.isFinite(duration) || duration <= 0 || !Number.isFinite(target) || target >= duration) return;
      selectedLyricIndex = index;
      player.seekTo(target, true); player.playVideo();
      manualUntil = 0; lyricPointerDown = false; followDirty = true;
      refreshLyrics();
    }

    function updateLyricCard(row, index, status) {
      const meta = (index + 1) + '번 구절 · ' + time(lyricLines[index].time) + (status ? ' · ' + status : '');
      row.setAttribute('data-meta', meta);
      const text = lyricLines[index].parts.map(part => [part.text, part.hangul].filter(Boolean).join(' ')).join(' ');
      row.setAttribute('aria-label', meta + ' · ' + text);
    }

    function showLyricStates(index) {
      const playing = ready && player?.getPlayerState() === 1;
      const playingIndex = playing && lyricLines[index]?.text ? index : -1;
      const selected = selectedLyricIndex >= 0 ? selectedLyricIndex : index;
      const next = playingIndex >= 0 ? lyricLines.findIndex((line, i) => i > playingIndex && line.text) : -1;
      const repeating = playingIndex >= 0 && repeatEnabled;
      const presentation = [playingIndex, selected, next, repeating];
      if (presentation.every((value, i) => value === lyricPresentation[i])) return;
      const affected = new Set([...lyricPresentation.slice(0, 3), ...presentation.slice(0, 3)]);
      lyricPresentation = presentation;
      for (const i of affected) {
        if (!lyricLines[i]?.text) continue;
        const row = lyricRows[i];
        if (i === playingIndex) {
          row.className = repeating ? 'lyric-row is-playing is-repeating' : 'lyric-row is-playing';
          updateLyricCard(row, i, repeating ? '재생 중 · 반복' : '재생 중');
        } else if (i === selected) {
          row.className = 'lyric-row is-selected';
          updateLyricCard(row, i, '선택됨');
        } else {
          row.className = 'lyric-row';
          updateLyricCard(row, i, i === next ? '다음 구절' : '');
        }
      }
    }

    function followLyric(index) {
      if (activeLyricIndex !== index) {
        const previous = lyricRows[activeLyricIndex];
        if (previous) previous.removeAttribute('aria-current');
        const current = lyricRows[index];
        if (current) current.setAttribute('aria-current', 'true');
        activeLyricIndex = index; followDirty = true;
      }
      if (!followDirty || !lyricRows.length || lyricPointerDown || Date.now() < manualUntil ||
          !ready || lyricsHidden || practiceScreen.hidden || lyricsPanel.open || lyricsSync.open ||
          !foreground || document.hidden || lyricWindow.clientHeight <= 0) return;
      const height = lyricWindow.clientHeight;
      const inset = height / 2 + 'px';
      if (lyricWindow.style.paddingBlockEnd !== inset) lyricWindow.style.paddingBlockEnd = inset;
      const row = lyricRows[index >= 0 ? index : player.getCurrentTime() >= player.getDuration() ? lyricRows.length - 1 : 0];
      const top = Math.max(0, row.offsetTop - Math.max(0, (height - row.offsetHeight) / 2));
      const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      lyricWindow.scrollTo({ top, behavior: reduced ? 'instant' : 'smooth' });
      followDirty = false;
    }

    function refreshLyrics() {
      updateOffsetControls();
      const duration = ready && player ? player.getDuration() : NaN;
      previousPhrase.disabled = nextPhrase.disabled = !reachablePhrases(duration).length;
      const placeholder = document.getElementById('lyrics-placeholder');
      placeholder.hidden = lyricLines.length > 0 && !lyricsHidden;
      placeholder.textContent = lyricsHidden ? '가사를 숨겼어요.' : lyricsStatus.textContent;
      placeholder.className = lyricsHidden ? 'is-hidden-message' : '';
      lyricList.hidden = lyricsHidden || !lyricLines.length;
      let index = -1;
      if (ready && player && lyricLines.length) {
        const position = player.getCurrentTime();
        if (Number.isFinite(position) && Number.isFinite(duration) && duration > 0 && position < duration) {
          index = lyricIndexAt(position - lyricAdjustment);
        }
      }
      showLyricStates(index);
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
