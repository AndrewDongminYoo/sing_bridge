package io.github.andrewdongminyoo.singbridge

internal fun youtubeCatalogHtml(timelineJson: String = sampleTimelineJson): String = """
    <script>
    // One original spoken demonstration, shared by both display modes.
    const sampleVideoId = 'hfqzfWWCTTQ';
    const sampleTimeline = __SAMPLE_TIMELINE__;
    function catalogText(value) { return typeof value === 'string' && value.length > 0 && value.length <= 2000; }
    function validateCatalog(songs) {
      if (!Array.isArray(songs)) throw new Error('Invalid catalog');
      const ids = new Set();
      return songs.map(song => {
        if (!song || !catalogText(song.id) || !/^[a-z0-9-]+$/.test(song.id) || ids.has(song.id) ||
            !catalogText(song.title) || !catalogText(song.artist) || !catalogText(song.credits) ||
            (song.videoId !== null && (typeof song.videoId !== 'string' || !/^[A-Za-z0-9_-]{11}$/.test(song.videoId))) ||
            !['original-only', 'original-with-hangul'].includes(song.displayMode)) throw new Error('Invalid catalog');
        ids.add(song.id);
        return { id: song.id, title: song.title, artist: song.artist, videoId: song.videoId,
          displayMode: song.displayMode, credits: song.credits };
      });
    }
    const catalogSongs = validateCatalog([
      { id: 'sample-original', title: '작은 한 걸음 · 원문', artist: 'SingBridge 예문 데모', videoId: sampleVideoId,
        displayMode: 'original-only', credits: 'SingBridge 자체 제작 예문 · 상업 곡의 가사가 아닙니다. 음성 합성으로 읽은 연습용 데모입니다.' },
      { id: 'sample-hangul', title: '작은 한 걸음 · 한글 병기', artist: 'SingBridge 예문 데모', videoId: sampleVideoId,
        displayMode: 'original-with-hangul', credits: 'SingBridge 자체 제작 예문 · 상업 곡의 가사가 아닙니다. 음성 합성으로 읽은 연습용 데모입니다.' }
    ]);
    function validateCatalogLyrics(song, payload) {
      if (payload === null) return null;
      if (!payload || payload.songId !== song.id || !Array.isArray(payload.lines) || payload.lines.length > 1000 ||
          new TextEncoder().encode(JSON.stringify(payload)).length > 2097152) throw new Error('Invalid catalog lyrics');
      let previous = -1;
      const lines = [];
      for (const line of payload.lines) {
        if (!line || !Number.isFinite(line.time) || line.time < 0 || line.time < previous ||
            typeof line.text !== 'string' || line.text.length > 2000 ||
            (line.hangul !== undefined && (typeof line.hangul !== 'string' || line.hangul.length > 2000))) {
          throw new Error('Invalid catalog lyrics');
        }
        previous = line.time;
        lines.push({ time: line.time, text: line.text,
          ...(song.displayMode === 'original-with-hangul' && line.text && line.hangul ? { hangul: line.hangul } : {}) });
      }
      return { songId: song.id, lines };
    }
    function groupCatalogLyrics(lines) {
      const groups = [];
      for (const line of lines) {
        const group = groups[groups.length - 1];
        if (!group || group.time !== line.time) groups.push({ time: line.time, text: line.text, parts: [{ ...line }] });
        else if (line.text) {
          if (!group.text) group.parts = [];
          group.parts.push({ ...line });
          group.text = group.text ? group.text + '\n' + line.text : line.text;
        }
      }
      return groups;
    }
    const catalogLyricSource = {
      async load(songId, signal) {
        if (signal.aborted) throw new DOMException('The request was aborted', 'AbortError');
        const song = catalogSongs.find(item => item.id === songId);
        if (!song) return null;
        return validateCatalogLyrics(song, { songId, lines: sampleTimeline });
      }
    };
    </script>
""".trimIndent().replace(
    "__SAMPLE_TIMELINE__",
    timelineJson.replace("<", "\\u003c").replace("\u2028", "\\u2028").replace("\u2029", "\\u2029"),
)

private val sampleTimelineJson = """
    [
      {"time":2,"text":"朝の光が窓に届く","hangul":"아사노 히카리가 마도니 토도쿠"},
      {"time":8,"text":"小さな声で歌ってみよう","hangul":"치이사나 코에데 우탓테 미요오"},
      {"time":14,"text":"同じ言葉をもう一度","hangul":"오나지 코토바오 모오 이치도"},
      {"time":20,"text":"今日の一歩を覚えている","hangul":"쿄오노 잇포오 오보에테 이루"},
      {"time":26,"text":""}
    ]
""".trimIndent()
