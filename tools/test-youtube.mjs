import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import test from 'node:test';
import vm from 'node:vm';
import { catalogFragment } from './test-catalog.mjs';

function fragment(name) {
  const file = new URL(
    `../shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/${name}.kt`,
    import.meta.url,
  );
  return existsSync(file) ? readFileSync(file, 'utf8').split('"""')[1] : '';
}
function fixture({
  playable = true,
  samplePreview = true,
  billingBridge = true,
  analyticsBridge = true,
  timeline,
  storage = new Map(),
  storageUnavailable = false,
} = {}) {
  const html = fragment('YouTubeEmbed')
    .replaceAll(
      '__APP_ORIGIN__',
      'https://io.github.andrewdongminyoo.singbridge',
    )
    .replace('__SAMPLE_PREVIEW__', String(samplePreview))
    .replace('__LYRICS__', () => fragment('YouTubeLyrics'))
    .replace('__CATALOG__', () => catalogFragment(timeline));
  const storageCalls = [];
  const elements = new Map();
  function node(tagName = 'div') {
    return {
      tagName: tagName.toUpperCase(),
      attributes: {},
      style: {},
      clientHeight: 200,
      offsetHeight: 80,
      offsetTop: 0,
      scrollTop: 0,
      scrolls: [],
      setAttribute(name, value) {
        this.attributes[name] = value;
      },
      removeAttribute(name) {
        delete this.attributes[name];
      },
      scrollTo(options) {
        this.scrolls.push(options);
        this.scrollTop = options.top;
      },
      scrollIntoView(options) {
        this.scrolledIntoView = options;
      },
      focus() {
        document.activeElement = this;
      },
      value: '',
      _text: '',
      get textContent() {
        return (
          this._text + this.children.map((child) => child.textContent).join('')
        );
      },
      set textContent(value) {
        this._text = value;
        this.children = [];
      },
      open: false,
      showModal() {
        this.open = true;
      },
      close() {
        this.open = false;
      },
      disabled: true,
      hidden: false,
      children: [],
      addEventListener(type, fn) {
        this[type] = fn;
      },
      replaceChildren(...children) {
        this._text = '';
        this.children = children;
      },
      append(...children) {
        for (const child of children) {
          child.offsetTop = this.children.length * 100;
          this.children.push(child);
        }
      },
      set innerHTML(_) {
        throw new Error('Untrusted HTML insertion');
      },
    };
  }
  function element(id) {
    if (!elements.has(id)) elements.set(id, node());
    return elements.get(id);
  }
  const players = [];
  const intervals = [];
  const timeouts = [];
  const document = {
    hidden: false,
    getElementById: element,
    createElement: node,
    addEventListener(type, fn) {
      this[type] = fn;
    },
  };
  const window = {
    // Chain listeners as a browser does.
    addEventListener(type, fn) {
      const previous = this[type];
      this[type] = previous
        ? (event) => {
            previous(event);
            fn(event);
          }
        : fn;
    },
    matchMedia() {
      return { matches: this.reducedMotion || false };
    },
  };
  const lyricAccessChecks = [];
  const billingActions = [];
  const analyticsEvents = [];
  if (billingBridge) {
    window.singBridgeBilling = {
      postMessage(message) {
        const [action, sessionId] = message.split(':');
        if (action === 'refresh') lyricAccessChecks.push(Number(sessionId));
        else billingActions.push([action, Number(sessionId)]);
      },
    };
  }
  if (analyticsBridge) {
    window.singBridgeAnalytics = {
      postMessage(message) {
        analyticsEvents.push(message);
      },
    };
  }
  const requests = [];
  let now = 1700000000000;
  let intersection;
  const context = vm.createContext({
    document,
    window,
    localStorage: Object.fromEntries(
      ['getItem', 'setItem', 'removeItem', 'clear'].map((name) => [
        name,
        (...args) => {
          storageCalls.push([name, ...args]);
          if (storageUnavailable || name !== 'removeItem')
            throw new Error('Storage unavailable or unexpected operation');
          storage.delete(args[0]);
        },
      ]),
    ),
    URL,
    console,
    crypto: globalThis.crypto,
    TextEncoder,
    TextDecoder,
    AbortController,
    DOMException,
    Date: class extends Date {
      static now() {
        return now;
      }
    },
    fetch: async (url, options) => {
      requests.push({ url, options });
      throw new Error('Unexpected network request');
    },
    setInterval: (fn) => intervals.push(fn),
    setTimeout: (fn) => {
      const entry = { fn, cleared: false };
      timeouts.push(entry);
      return entry;
    },
    clearTimeout(entry) {
      if (entry) entry.cleared = true;
    },
    IntersectionObserver: class {
      constructor(fn) {
        intersection = fn;
      }
      observe() {}
    },
    YT: {
      Player: class {
        constructor(id, options) {
          this.options = options;
          this.videoId = options.videoId;
          this.position = 10;
          this.duration = 100;
          this.state = 2;
          this.pauses = 0;
          this.destroyed = false;
          players.push(this);
        }
        setLoop(enabled) {
          this.loop = enabled;
        }
        pauseVideo() {
          this.pauses++;
        }
        playVideo() {
          this.plays = (this.plays || 0) + 1;
        }
        destroy() {
          this.destroyed = true;
        }
        getVideoUrl() {
          return 'https://www.youtube.com/watch?v=' + this.videoId;
        }
        getCurrentTime() {
          return this.position;
        }
        getDuration() {
          return this.duration;
        }
        getPlayerState() {
          return this.state;
        }
        seekTo(value, allowSeekAhead) {
          this.position = value;
          this.seek = [value, allowSeekAhead];
        }
      },
    },
  });
  element('practice-screen').hidden = true;
  element('credits-screen').hidden = true;
  for (const match of html.matchAll(/<script>([\s\S]*?)<\/script>/g))
    vm.runInContext(match[1], context);
  const run = (code) => vm.runInContext(code, context);
  if (!playable) run('catalogSongs.forEach(song => { song.videoId = null; })');
  if (playable && run('typeof catalogSongs') !== 'undefined') {
    run(
      "catalogSongs[0].videoId = 'abcdefghijk'; catalogSongs[1].videoId = 'sampleVideo'",
    );
  }
  return {
    analyticsEvents,
    billingActions,
    context,
    document,
    element,
    intervals,
    lyricAccessChecks,
    players,
    requests,
    run,
    storageCalls,
    timeouts,
    window,
    setLyricAccess(state, sessionId = lyricAccessChecks.at(-1)) {
      return window.singBridgeSetLyricAccess(sessionId, state);
    },
    advance(ms) {
      now += ms;
    },
    visibility(ratio) {
      intersection([{ intersectionRatio: ratio }]);
    },
    tick() {
      intervals.forEach((fn) => fn());
    },
    activeRow() {
      return element('lyrics-timing').children.find(
        (n) => n.attributes['aria-current'] === 'true',
      );
    },
    currentLyric() {
      return (
        element('lyrics-timing').children.find(
          (n) => n.attributes['aria-current'] === 'true',
        )?.textContent || ''
      );
    },
    async open(id = 'sample-original') {
      assert.equal(
        typeof context.openCatalogSong,
        'function',
        'catalog selection must be implemented',
      );
      window.onYouTubeIframeAPIReady();
      const result = context.openCatalogSong(id);
      this.visibility(1);
      return result;
    },
    async ready(id = 'sample-original') {
      const pending = this.open(id);
      players.at(-1)?.options.events.onReady();
      await pending;
    },
  };
}
function deferred() {
  let resolve;
  const promise = new Promise((done) => {
    resolve = done;
  });
  return { promise, resolve };
}
function payload(songId, text = 'fixture line') {
  return {
    songId,
    lines: [
      { time: 2, text },
      { time: 8, text: 'second' },
      { time: 26, text: '' },
    ],
  };
}

// Each fixture executes the shipped scripts; only the external YouTube player and DOM are substituted.
test('catalog startup removes only obsolete storage keys without reading their contents', async () => {
  const storage = new Map([
    ['singbridge.practice.v1', '{malformed saved practice'],
    ['singbridge.pronunciation-target.v1', 'ko'],
    ['other.setting', 'keep this'],
  ]);
  const f = fixture({ storage });
  await f.ready();
  f.element('lyrics-later').click();
  f.element('find-another-song').click();
  assert.deepEqual(f.storageCalls, [
    ['removeItem', 'singbridge.practice.v1'],
    ['removeItem', 'singbridge.pronunciation-target.v1'],
  ]);
  assert.deepEqual([...storage], [['other.setting', 'keep this']]);
  fixture({ storage });
  assert.deepEqual([...storage], [['other.setting', 'keep this']]);
  assert.deepEqual(f.requests, []);
});

test('catalog playback remains available when the WebView cannot remove old storage', async () => {
  const f = fixture({ storageUnavailable: true });
  assert.equal(f.storageCalls[0]?.[0], 'removeItem');
  await f.ready();
  assert.equal(f.players.length, 1);
});

test('old share messages show the ending notice without opening a video or requesting lyrics', () => {
  const f = fixture();
  f.window.onYouTubeIframeAPIReady();
  const input = f.element('old-share-code');
  const status = f.element('old-share-status');
  const form = f.element('old-share-form');
  assert.equal(
    typeof form.submit,
    'function',
    'the old share form must handle submission',
  );
  for (const message of [
    'singbridge:1:abcdefghijk:42:-1250',
    'singbridge:1:abcdefghijk:42:0\nSingBridge 연습: Example\nhttps://youtu.be/abcdefghijk',
    'singbridge:1:abcdefghijk:42:600000SingBridge 연습: Examplehttps://youtu.be/abcdefghijk',
  ]) {
    input.value = message;
    let prevented = false;
    form.submit({
      preventDefault: () => {
        prevented = true;
      },
    });
    assert.equal(prevented, true);
    assert.match(status.textContent, /공유 기능이 종료됐어요/);
    assert.equal(input.value, '');
  }
  for (const message of [
    'https://youtu.be/abcdefghijk',
    'singbridge:2:abcdefghijk:42:0',
    'singbridge:1:abcdefghijk:42:600001',
    'singbridge:1:abcdefghijk:42:1.2',
    'singbridge:1:abcdefghijk:9007199254740992:1',
  ]) {
    input.value = message;
    form.submit({ preventDefault() {} });
    assert.match(status.textContent, /공유 코드를 읽지 못했어요/);
  }
  assert.equal(f.element('practice-screen').hidden, true);
  assert.deepEqual(f.players, []);
  assert.deepEqual(f.requests, []);
});

test('catalog entry without a video stays unavailable without substituting a video', async () => {
  const f = fixture({ playable: false });
  await f.open();
  assert.equal(f.players.length, 0);
  assert.match(f.element('catalog-status').textContent, /데모 영상.*준비/);
  assert.equal(f.element('practice-screen').hidden, true);
});

test('unknown catalog IDs and unavailable API never create a player', async () => {
  const f = fixture();
  assert.equal(typeof f.context.openCatalogSong, 'function');
  await f.context.openCatalogSong('sample-original');
  assert.equal(f.players.length, 0);
  await f.open('unknown');
  assert.equal(f.players.length, 0);
});

test('both modes use original timestamps and official controls without autoplay', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  assert.equal(p.options.playerVars.autoplay, 0);
  assert.equal(p.options.playerVars.controls, 1);
  for (const [position, expected] of [
    [1.99, ''],
    [2, '朝の光が窓に届く'],
    [8, '小さな声で歌ってみよう'],
    [26, ''],
    [100, ''],
  ]) {
    p.position = position;
    f.tick();
    assert.equal(f.currentLyric(), expected);
  }
  await f.ready('sample-hangul');
  const row = f.element('lyrics-timing').children[1];
  assert.match(row.textContent, /小さな声で歌ってみよう/);
  assert.match(row.textContent, /치이사나 코에데 우탓테 미요오/);
  row.click({ detail: 0 });
  assert.deepEqual(f.players[1].seek, [8, true]);
  assert.equal(f.players[1].plays, 1);
});

test('protected lyrics wait for active access while the video and credits are available', async () => {
  const f = fixture({ samplePreview: false });
  const loads = [];
  f.context.loadLyrics = async (id) => {
    loads.push(id);
    return payload(id);
  };
  f.run('catalogLyricSource.load = loadLyrics');
  await f.ready();
  assert.deepEqual(loads, []);
  assert.equal(f.players.length, 1);
  assert.equal(
    f.element('song-credits').textContent,
    f.run('catalogSongs[0].credits'),
  );
  await f.setLyricAccess('inactive');
  assert.match(f.element('lyrics-placeholder').textContent, /구독/);
  assert.deepEqual(loads, []);
  await f.setLyricAccess('active');
  assert.deepEqual(loads, ['sample-original']);
  assert.equal(
    f.element('lyrics-timing').children[0].textContent,
    'fixture line',
  );
  assert.equal(f.players.length, 1);
});

test('inactive access offers separate purchase and restore actions for the selected song', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  await f.setLyricAccess('inactive');
  const sessionId = f.lyricAccessChecks[0];
  assert.equal(f.element('subscribe').hidden, false);
  assert.equal(f.element('restore-purchase').hidden, false);
  f.element('subscribe').click();
  f.element('restore-purchase').click();
  assert.deepEqual(f.billingActions, [
    ['purchase', sessionId],
    ['restore', sessionId],
  ]);
  assert.equal(f.element('lyrics-timing').children.length, 0);
});

test('retry and foreground request current access without replacing the video', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  await f.setLyricAccess('unavailable');
  const sessionId = f.lyricAccessChecks[0];
  assert.equal(f.element('retry-subscription').hidden, false);
  f.element('retry-subscription').click();
  f.window.singBridgePause();
  f.window.singBridgeResume();
  f.window.singBridgeResume();
  assert.deepEqual(f.lyricAccessChecks, [
    sessionId,
    sessionId + 1,
    sessionId + 2,
  ]);
  assert.equal(f.players.length, 1);
});

test('missing native billing bridge leaves protected lyrics gated with a retry', async () => {
  const f = fixture({ samplePreview: false, billingBridge: false });
  await f.ready();
  assert.match(
    f.element('lyrics-placeholder').textContent,
    /구독 상태를 확인하지 못했어요/,
  );
  assert.equal(f.element('retry-subscription').hidden, false);
  assert.equal(f.element('subscribe').hidden, true);
  assert.equal(f.element('restore-purchase').hidden, true);
  assert.equal(f.players.length, 1);
});

test('a pending payment keeps lyrics gated and offers a status check', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  const sessionId = f.lyricAccessChecks[0];
  await f.window.singBridgeSetLyricAccess(sessionId, 'inactive', 'pending');
  assert.equal(f.element('subscribe').hidden, true);
  assert.equal(f.element('retry-subscription').hidden, false);
  assert.equal(f.element('lyrics-timing').children.length, 0);
});

test('an open song rechecks access at expiration and drops its buffered lyrics', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  const sessionId = f.lyricAccessChecks[0];
  await f.window.singBridgeSetLyricAccess(
    sessionId,
    'active',
    '',
    1700000001000,
  );
  assert.ok(f.element('lyrics-timing').children.length > 0);
  f.advance(1000);
  f.timeouts.filter((timer) => !timer.cleared).forEach((timer) => timer.fn());
  assert.deepEqual(f.lyricAccessChecks, [sessionId, sessionId + 1]);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(f.players.length, 1);
});

test('an active reply delivered after its expiration cannot start a lyric request', async () => {
  const f = fixture({ samplePreview: false });
  const loads = [];
  f.context.loadLyrics = async (id) => {
    loads.push(id);
    return payload(id);
  };
  f.run('catalogLyricSource.load = loadLyrics');
  await f.ready();
  const sessionId = f.lyricAccessChecks[0];
  f.advance(1000);
  await f.window.singBridgeSetLyricAccess(
    sessionId,
    'active',
    '',
    1700000001000,
  );
  assert.deepEqual(loads, []);
  assert.equal(f.element('subscribe').hidden, false);
  assert.equal(f.players.length, 1);
});

test('foregrounding gates pending lyrics until the new entitlement check resolves', async () => {
  const f = fixture({ samplePreview: false });
  const response = deferred();
  let signal;
  f.context.loadLyrics = (_, requestSignal) => {
    signal = requestSignal;
    return response.promise;
  };
  f.run('catalogLyricSource.load = loadLyrics');
  await f.ready();
  const loaded = f.setLyricAccess('active');
  f.window.singBridgePause();
  f.window.singBridgeResume();
  response.resolve(payload('sample-original'));
  await loaded;
  assert.equal(signal.aborted, true);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(f.players.length, 1);
});

test('foreground recheck rejects an earlier entitlement reply for the same song', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  const previous = f.lyricAccessChecks[0];
  f.window.singBridgePause();
  f.window.singBridgeResume();
  await f.setLyricAccess('active', previous);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  await f.setLyricAccess('active');
  assert.ok(f.element('lyrics-timing').children.length > 0);
  assert.equal(f.players.length, 1);
});

test('catalog purchase restore is available when YouTube fails to load', async () => {
  const f = fixture({ samplePreview: false });
  f.window.singBridgeYouTubeApiFailed();
  const restore = f.element('catalog-restore-purchase');
  assert.equal(restore.hidden, false);
  assert.equal(typeof restore.click, 'function');
  restore.click();
  assert.deepEqual(f.billingActions, [['restore', 0]]);
  f.window.singBridgeSetCatalogRestore('active');
  assert.match(f.element('catalog-restore-status').textContent, /복원했어요/);
  assert.equal(f.players.length, 0);
});

test('each protected song requires its own access check and ignores the previous song response', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  const first = f.lyricAccessChecks[0];
  await f.setLyricAccess('active', first);
  await f.ready('sample-hangul');
  assert.equal(f.lyricAccessChecks.length, 2);
  assert.notEqual(f.lyricAccessChecks[1], first);
  await f.setLyricAccess('active', first);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  await f.setLyricAccess('active');
  assert.match(f.element('lyrics-timing').children[0].textContent, /아사노/);
});

test('losing access aborts the pending lyric request even when a later grant starts another', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  const firstResponse = deferred();
  const loads = [];
  f.context.loadLyrics = (id, signal) => {
    loads.push(signal);
    return loads.length === 1
      ? firstResponse.promise
      : Promise.resolve(payload(id, 'new'));
  };
  f.run('catalogLyricSource.load = loadLyrics');
  const abandoned = f.setLyricAccess('active');
  await f.setLyricAccess('inactive');
  assert.equal(loads[0].aborted, true);
  await f.setLyricAccess('active');
  firstResponse.resolve(payload('sample-original', 'obsolete'));
  await abandoned;
  assert.equal(loads.length, 2);
  assert.equal(f.element('lyrics-timing').children[0].textContent, 'new');
});

test('losing access discards rendered and buffered lyrics without replacing the video', async () => {
  const f = fixture({ samplePreview: false });
  await f.ready();
  await f.setLyricAccess('active');
  const player = f.players[0];
  assert.ok(f.element('lyrics-timing').children.length > 0);
  await f.setLyricAccess('inactive');
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(f.run('currentSession.payload'), null);
  assert.equal(f.element('next-phrase').disabled, true);
  assert.deepEqual(f.players, [player]);
  assert.equal(player.destroyed, false);
});

test('late A player errors, readiness, states and timeouts cannot stop B', async () => {
  const f = fixture();
  await f.ready();
  const a = f.players[0];
  const oldTimers = [...f.timeouts];
  await f.ready('sample-hangul');
  const b = f.players[1];
  b.position = 14;
  f.tick();
  const before = {
    pauses: b.pauses,
    status: f.element('status').textContent,
    lyric: f.currentLyric(),
  };
  a.options.events.onError({ data: 100 });
  a.options.events.onAutoplayBlocked();
  a.options.events.onReady();
  a.options.events.onStateChange({ data: 0 });
  oldTimers.forEach((timer) => timer.fn()); // Simulate already-queued callbacks despite cancellation.
  assert.equal(a.destroyed, true);
  assert.equal(b.destroyed, false);
  assert.equal(b.pauses, before.pauses);
  assert.equal(f.element('status').textContent, before.status);
  assert.equal(f.currentLyric(), before.lyric);
  f.element('next-phrase').click();
  assert.deepEqual(b.seek, [20, true]);
});

test('late A lyric response cannot overwrite B', async () => {
  const f = fixture();
  const a = deferred();
  f.context.loadA = () => a.promise;
  f.run(
    "catalogLyricSource.load = (id) => id === 'sample-original' ? loadA() : Promise.resolve({songId:id,lines:[{time:2,text:'B'}]})",
  );
  const first = f.open();
  f.players[0].options.events.onReady();
  await f.ready('sample-hangul');
  a.resolve(payload('sample-original', 'A'));
  await first;
  assert.equal(f.element('lyrics-timing').children[0].textContent, 'B');
});

test('returning to catalog invalidates pending lyrics and every player callback', async () => {
  const f = fixture();
  const request = deferred();
  f.context.delayed = () => request.promise;
  f.run('catalogLyricSource.load = delayed');
  const opening = f.open('sample-hangul');
  const b = f.players[0];
  const pendingTimers = [...f.timeouts];
  f.element('find-another-song').click();
  request.resolve(payload('sample-hangul'));
  await opening;
  b.options.events.onReady();
  b.options.events.onError({ data: 100 });
  pendingTimers.forEach((timer) => timer.fn());
  assert.equal(f.element('practice-screen').hidden, true);
  assert.equal(f.element('discovery-screen').hidden, false);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(b.destroyed, true);
});

test('HTML assembly preserves template markers and replacement tokens in source text', async () => {
  const text =
    '__LYRICS__ __CATALOG__ __APP_ORIGIN__ __LIBRARY__ $& $` </script><!--<script>';
  const f = fixture({ timeline: [{ time: 0, text }] });
  await f.ready();
  assert.equal(f.element('lyrics-timing').children[0].textContent, text);
});

test('selected player failure stops practice and late lyrics cannot restore it', async () => {
  const f = fixture();
  const request = deferred();
  f.context.delayed = () => request.promise;
  f.run('catalogLyricSource.load = delayed');
  const opening = f.open();
  const p = f.players[0];
  p.options.events.onReady();
  p.options.events.onError({ data: 153 });
  request.resolve(payload('sample-original'));
  await opening;
  p.options.events.onReady();
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(f.element('next-phrase').disabled, true);
  assert.match(f.element('status').textContent, /153/);
  assert.equal(
    f.element('lyrics-placeholder').textContent,
    '영상 재생이 중단되어 가사 연습을 종료했어요.',
  );
  assert.equal(f.players.length, 1);
  assert.equal(p.destroyed, true);
});

test('empty or failed lyric source keeps the video usable and exposes no stale text', async () => {
  for (const source of [
    'async () => null',
    "async () => { throw new Error('private lyric text'); }",
  ]) {
    const f = fixture();
    f.run(`catalogLyricSource.load = ${source}`);
    await f.ready();
    assert.equal(f.element('lyrics-timing').children.length, 0);
    assert.equal(f.element('next-phrase').disabled, true);
    assert.equal(f.element('previous-phrase').disabled, true);
    assert.doesNotMatch(
      f.element('lyrics-placeholder').textContent,
      /private lyric text/,
    );
    f.element('next-phrase').click();
    assert.equal(f.players[0].seek, undefined);
    f.players[0].options.events.onStateChange({ data: 1 });
    assert.equal(f.players[0].destroyed, false);
    assert.equal(f.players[0].pauses, 0);
  }
});

test('lyric timeout aborts the request and ignores a source that resolves after cancellation', async () => {
  const f = fixture();
  const request = deferred();
  let signal;
  f.context.delayed = (_id, value) => {
    signal = value;
    return request.promise;
  };
  f.run('catalogLyricSource.load = delayed');
  const opening = f.open();
  f.players[0].options.events.onReady();
  f.timeouts.filter((timer) => !timer.cleared).forEach((timer) => timer.fn());
  assert.equal(signal.aborted, true);
  request.resolve(payload('sample-original'));
  await opening;
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(f.element('next-phrase').disabled, true);
});

test('player readiness timeout is terminal and cannot be undone by late ready', async () => {
  const f = fixture();
  await f.open();
  const p = f.players[0];
  f.timeouts.filter((timer) => !timer.cleared).forEach((timer) => timer.fn());
  p.options.events.onReady();
  assert.equal(f.element('next-phrase').disabled, true);
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.equal(p.destroyed, true);
});

test('a queued readiness timeout cannot stop the same player after readiness', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  f.timeouts.forEach((timer) => timer.fn());
  assert.equal(p.destroyed, false);
  assert.equal(f.element('next-phrase').disabled, false);
});

test('hidden lyrics and out-of-range positions cannot seek or highlight stale lines', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  f.element('toggle-lyrics').click();
  assert.equal(f.element('lyrics-timing').hidden, true);
  assert.equal(f.element('toggle-lyrics').textContent, '가사 보기');
  assert.equal(
    f.element('toggle-lyrics').attributes['aria-pressed'],
    undefined,
  );
  f.element('lyrics-timing').children[0].click({ detail: 0 });
  assert.equal(p.seek, undefined);
  f.element('toggle-lyrics').click();
  p.duration = NaN;
  f.element('next-phrase').click();
  assert.equal(p.seek, undefined);
  p.duration = 1;
  f.element('lyrics-timing').children[0].click({ detail: 0 });
  assert.equal(p.seek, undefined);
  p.duration = 100;
  p.position = 99;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [20, true]);
  p.position = 100;
  f.tick();
  assert.equal(f.currentLyric(), '');
  assert.equal(f.activeRow(), undefined);
});

test('signed session offset controls seek and highlighting but resets on song change', async () => {
  const f = fixture();
  await f.ready();
  f.element('lyrics-offset').value = '-1';
  f.element('lyrics-offset').change();
  f.element('lyrics-timing').children[1].click({ detail: 0 });
  assert.deepEqual(f.players[0].seek, [7, true]);
  f.players[0].position = 7;
  f.tick();
  assert.equal(f.currentLyric(), '小さな声で歌ってみよう');
  f.element('lyrics-offset').value = '601';
  f.element('lyrics-offset').change();
  assert.equal(f.element('lyrics-offset').value, '-1');
  await f.ready('sample-hangul');
  assert.equal(f.element('lyrics-offset').value, '0');
});

test('obsolete rows, blank markers and dragged lyrics cannot seek', async () => {
  const f = fixture();
  await f.ready();
  const oldRow = f.element('lyrics-timing').children[0];
  const blank = f.element('lyrics-timing').children.at(-1);
  assert.equal(blank.click, undefined);
  f.element('lyric-window').pointerdown({
    pointerId: 1,
    clientX: 0,
    clientY: 0,
  });
  f.window.pointermove({ pointerId: 1, clientX: 20, clientY: 20 });
  f.window.pointerup();
  oldRow.click({ detail: 1 });
  assert.equal(f.players[0].seek, undefined);
  await f.ready('sample-hangul');
  oldRow.click({ detail: 0 });
  assert.equal(f.players[1].seek, undefined);
});

test('background, hidden document, hidden player and credits pause playback', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  let before = p.pauses;
  f.window.singBridgePause();
  assert.ok(p.pauses > before);
  before = p.pauses;
  f.element('next-phrase').click();
  assert.equal(p.seek, undefined);
  f.window.singBridgeResume();
  f.document.hidden = true;
  f.document.visibilitychange();
  assert.ok(p.pauses > before);
  before = p.pauses;
  f.document.hidden = false;
  f.visibility(0);
  assert.ok(p.pauses > before);
  f.visibility(1);
  before = p.pauses;
  f.element('practice-credits').click();
  assert.ok(p.pauses > before);
  assert.equal(f.element('credits-screen').hidden, false);
  f.element('credits-back').click();
  assert.equal(f.element('practice-screen').hidden, false);
  assert.equal(p.plays, undefined);
});

test('credits contain each song and restore invoking focus with the session offset', async () => {
  const f = fixture();
  await f.ready();
  const credits = f.run('catalogSongs[0].credits');
  assert.equal(f.element('song-credits').textContent, credits);
  f.element('lyrics-later').click();
  f.element('practice-credits').click();
  assert.equal(f.element('credits-list').children.length, 2);
  f.element('credits-back').click();
  assert.equal(f.document.activeElement, f.element('practice-credits'));
  assert.equal(f.element('lyrics-offset').value, '0.5');
  f.element('find-another-song').click();
  f.element('catalog-credits').click();
  f.element('credits-back').click();
  assert.equal(f.element('discovery-screen').hidden, false);
  assert.equal(f.document.activeElement, f.element('catalog-credits'));
});

test('provider markup and credit text remain literal and original-only strips Hangul', async () => {
  const f = fixture();
  f.context.hostile = '<img src=x onerror=alert(1)> </script> \" \u2028';
  f.run(
    "catalogSongs[0].credits = hostile; catalogLyricSource.load = async id => ({songId:id,lines:[{time:2,text:hostile,hangul:'hidden'}]})",
  );
  await f.ready();
  assert.equal(f.element('song-credits').textContent, f.context.hostile);
  assert.equal(
    f.element('lyrics-timing').children[0].textContent,
    f.context.hostile,
  );
  assert.equal(f.element('lyrics-timing').children[0].children.length, 0);
});

test('repeat preference changed while loading is applied when the player becomes ready', async () => {
  const f = fixture();
  const pending = f.open();
  f.element('repeat-song').click();
  assert.equal(f.element('repeat-song').attributes['aria-pressed'], undefined);
  assert.equal(f.element('repeat-label').textContent, '곡 반복 켜기');
  f.players[0].options.events.onReady();
  await pending;
  assert.equal(f.players[0].loop, false);
});

test('phrase buttons seek to the previous and next lyric from the active middle line', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  p.position = 10;
  f.element('previous-phrase').click();
  assert.deepEqual(p.seek, [2, true]);
  p.position = 10;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [14, true]);
  assert.equal(p.plays, 2);
});

test('phrase buttons skip blank markers in the requested direction', async () => {
  const f = fixture({
    timeline: [
      { time: 2, text: 'first' },
      { time: 5, text: '' },
      { time: 8, text: 'next' },
    ],
  });
  await f.ready();
  const p = f.players[0];
  p.position = 6;
  f.element('previous-phrase').click();
  assert.deepEqual(p.seek, [2, true]);
  p.position = 6;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [8, true]);
});

test('phrase buttons clamp to the first and last visible lyrics', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  p.position = 0;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [2, true]);
  p.position = 2;
  f.element('previous-phrase').click();
  assert.deepEqual(p.seek, [2, true]);
  p.position = 20;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [20, true]);
  p.position = 27;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [20, true]);
});

test('phrase buttons apply the timing offset to the reference line and destination', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  f.element('lyrics-offset').value = '2';
  f.element('lyrics-offset').change();
  p.position = 9;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [10, true]);
  p.position = 10;
  f.element('previous-phrase').click();
  assert.deepEqual(p.seek, [4, true]);
});

for (const [offset, start, previous, next] of [
  ['0.2', 8.2, 5.2, 14.2],
  ['-0.3', 7.7, 4.7, 13.7],
]) {
  for (const [action, destination] of [
    ['previous-phrase', previous],
    ['next-phrase', next],
  ]) {
    test(`${action} uses the phrase just sought with offset ${offset}`, async () => {
      const f = fixture({
        timeline: [2, 5, 8, 14].map((time) => ({ time, text: String(time) })),
      });
      await f.ready();
      const p = f.players[0];
      f.element('lyrics-offset').value = offset;
      f.element('lyrics-offset').change();
      f.element('lyrics-timing').children[2].click({ detail: 0 });
      assert.equal(p.position, start);
      f.element(action).click();
      assert.deepEqual(p.seek, [destination, true]);
    });
  }
}

test('previous phrase stays at the first lyric clamped to zero by a negative offset', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  f.element('lyrics-offset').value = '-3';
  f.element('lyrics-offset').change();
  p.position = 0;
  f.element('previous-phrase').click();
  assert.deepEqual(p.seek, [0, true]);
  assert.match(
    f.element('lyrics-timing').children[0].attributes['data-meta'],
    /선택됨/,
  );
});

test('next phrase goes from the first clamped lyric to the second lyric', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  f.element('lyrics-offset').value = '-3';
  f.element('lyrics-offset').change();
  f.element('lyrics-timing').children[0].click({ detail: 0 });
  assert.equal(p.position, 0);
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [5, true]);
});

test('zero uses the first lyric when several phrase targets clamp there', async () => {
  const f = fixture({
    timeline: [1, 2, 8].map((time) => ({ time, text: String(time) })),
  });
  await f.ready();
  f.element('lyrics-offset').value = '-3';
  f.element('lyrics-offset').change();
  f.players[0].position = 0;
  f.element('next-phrase').click();
  assert.deepEqual(f.players[0].seek, [0, true]);
  assert.match(
    f.element('lyrics-timing').children[1].attributes['data-meta'],
    /선택됨/,
  );
  f.element('next-phrase').click();
  assert.deepEqual(f.players[0].seek, [5, true]);
  assert.match(
    f.element('lyrics-timing').children[2].attributes['data-meta'],
    /선택됨/,
  );
});

test('previous uses the selected lyric when two phrases seek to zero', async () => {
  const f = fixture({
    timeline: [1, 2, 8].map((time) => ({ time, text: String(time) })),
  });
  await f.ready();
  f.element('lyrics-offset').value = '-3';
  f.element('lyrics-offset').change();
  f.element('lyrics-timing').children[1].click({ detail: 0 });
  assert.equal(f.players[0].position, 0);
  f.element('previous-phrase').click();
  assert.deepEqual(f.players[0].seek, [0, true]);
  assert.match(
    f.element('lyrics-timing').children[0].attributes['data-meta'],
    /선택됨/,
  );
});

test('next phrase clamps before the video end after a positive offset', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  p.duration = 24;
  f.element('lyrics-offset').value = '4';
  f.element('lyrics-offset').change();
  p.position = 19;
  f.element('next-phrase').click();
  assert.deepEqual(p.seek, [18, true]);

  f.element('lyrics-offset').value = '30';
  f.element('lyrics-offset').change();
  assert.equal(f.element('previous-phrase').disabled, true);
  assert.equal(f.element('next-phrase').disabled, true);
});

test('phrase buttons wait for a known video duration', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  for (const duration of [NaN, 0]) {
    p.duration = duration;
    f.tick();
    assert.equal(f.element('previous-phrase').disabled, true);
    assert.equal(f.element('next-phrase').disabled, true);
    f.element('next-phrase').click();
    assert.equal(p.seek, undefined);
  }
  p.duration = 100;
  f.tick();
  assert.equal(f.element('previous-phrase').disabled, false);
  assert.equal(f.element('next-phrase').disabled, false);
});

test('auto-follow pauses while the inline timing panel is open and resumes on close', async () => {
  const f = fixture();
  await f.ready();
  const panel = f.element('lyrics-sync');
  const list = f.element('lyric-window');
  panel.open = true;
  panel.toggle();
  const before = list.scrolls.length;
  f.players[0].position = 14;
  f.tick();
  assert.equal(list.scrolls.length, before);
  assert.equal(f.activeRow()?.id, 'lyric-line-2');
  panel.open = false;
  panel.toggle();
  assert.equal(list.scrolls.length, before + 1);
});

test('blocked scripted playback exposes the official play action without discarding lyrics', async () => {
  const f = fixture();
  await f.ready();
  const p = f.players[0];
  const before = f.element('lyrics-timing').children.length;
  p.options.events.onAutoplayBlocked();
  assert.match(f.element('status').textContent, /영상 안의 재생 버튼/);
  assert.equal(f.element('status').className, 'player-alert');
  assert.equal(p.destroyed, false);
  assert.equal(f.element('lyrics-timing').children.length, before);
  p.options.events.onStateChange({ data: 1 });
  assert.equal(f.element('status').className, 'visually-hidden');
});

test('sparse lyric payloads fail before rendering any row', async () => {
  const f = fixture();
  f.run(
    "catalogLyricSource.load = async id => ({songId:id,lines:[{time:2,text:'A'}, , {time:8,text:'B'}]})",
  );
  await f.ready();
  assert.equal(f.element('lyrics-timing').children.length, 0);
  assert.doesNotThrow(() => f.tick());
});

test('a blank marker cannot hide lyrics at the same timestamp', async () => {
  const f = fixture({
    timeline: [
      { time: 8, text: 'B' },
      { time: 8, text: '' },
      { time: 26, text: '' },
    ],
  });
  await f.ready();
  f.players[0].position = 8;
  f.tick();
  assert.equal(f.currentLyric(), 'B');
  f.players[0].position = 26;
  f.tick();
  assert.equal(f.activeRow()?.id, 'lyric-line-1');
  f.players[0].position = f.players[0].duration;
  f.tick();
  assert.equal(f.activeRow(), undefined);
});

test('player failure clears the stopped clock', async () => {
  const f = fixture();
  await f.ready();
  f.tick();
  assert.equal(f.element('position').textContent, '0:10 / 1:40');
  f.players[0].options.events.onError({ data: 100 });
  assert.equal(f.element('position').textContent, '0:00 / 0:00');
});

test('API startup failure and timeout explain how to recover', async () => {
  for (const timeout of [false, true]) {
    const f = fixture();
    await f.context.openCatalogSong('sample-original');
    assert.match(f.element('catalog-status').textContent, /연결하고/);
    if (timeout) f.timeouts.filter((t) => !t.cleared).forEach((t) => t.fn());
    else f.window.singBridgeYouTubeApiFailed();
    await f.context.openCatalogSong('sample-original');
    assert.match(
      f.element('catalog-status').textContent,
      /앱을 완전히 종료한 뒤 다시 실행/,
    );
    await f.ready();
    assert.equal(f.players.length, 1);
  }
});

test('official player stays inline and limits related videos', async () => {
  const f = fixture();
  await f.ready();
  assert.equal(f.players[0].options.playerVars.fs, 0);
  assert.equal(f.players[0].options.playerVars.rel, 0);
  assert.equal(f.players[0].options.playerVars.controls, 1);
});

test('switching to another video stops practice and clears song credits', async () => {
  for (const event of [true, false]) {
    const f = fixture();
    await f.ready();
    const p = f.players[0];
    p.videoId = 'otherVideo1';
    if (event) p.options.events.onStateChange({ data: 1 });
    else f.tick();
    assert.equal(p.destroyed, true);
    assert.equal(f.element('lyrics-timing').children.length, 0);
    assert.equal(f.element('song-credits').textContent, '');
    assert.equal(f.element('song-result').textContent, '');
  }
});

test('grouping preserves valid long rows and missing Hangul positions after validation', async () => {
  const f = fixture({
    timeline: [
      { time: 2, text: 'A'.repeat(1000) },
      { time: 2, text: 'B'.repeat(1000), hangul: 'b' },
      { time: 2, text: 'C' },
      { time: 8, text: '', hangul: 'ignore' },
      { time: 8, text: 'D', hangul: 'd' },
    ],
  });
  await f.ready('sample-hangul');
  const rows = f.element('lyrics-timing').children;
  assert.equal(rows.length, 2);
  assert.equal(rows[0].children[0].textContent, 'A'.repeat(1000));
  assert.equal(rows[0].children[1].textContent, 'B'.repeat(1000) + 'b');
  assert.equal(rows[0].children[1].children[0].textContent, 'b');
  assert.equal(rows[0].children[2].textContent, 'C');
  assert.equal(rows[1].textContent, 'Dd');
});

test('catalog display count emits once per playing session with visible lyrics and starts fresh on reopen', async () => {
  const f = fixture({ samplePreview: false });
  const pending = f.ready('sample-hangul');
  await f.setLyricAccess('active');
  await pending;
  const p = f.players[0];

  // Reading lyrics before playback starts counts zero.
  assert.equal(f.analyticsEvents.length, 0);

  // Playback starts with visible lyrics -> counted once.
  p.state = 1;
  p.options.events.onStateChange({ data: 1 });
  assert.equal(f.analyticsEvents.length, 1);
  const firstParts = f.analyticsEvents[0].split('|');
  assert.equal(firstParts.length, 4);
  assert.equal(firstParts[0], 'catalog_lyric_displayed');
  assert.match(
    firstParts[1],
    /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/,
  );
  assert.equal(firstParts[2], 'sample-hangul');
  assert.equal(firstParts[3], 'original-with-hangul');
  assert.doesNotMatch(f.analyticsEvents[0], /朝の光|아사노/);

  // Pause/resume, phrase tap, timing adjustment, repeat toggle, and credits do not add another count.
  p.state = 2;
  p.options.events.onStateChange({ data: 2 });
  p.state = 1;
  p.options.events.onStateChange({ data: 1 });
  f.element('next-phrase').click();
  f.element('lyrics-later').click();
  f.element('repeat-song').click();
  f.element('practice-credits').click();
  f.element('credits-back').click();
  p.options.events.onStateChange({ data: 1 });
  assert.equal(f.analyticsEvents.length, 1);

  // Returning to 노래 찾기 and reopening the same song starts a new session with a distinct display_id.
  f.element('find-another-song').click();
  const reopen = f.open('sample-hangul');
  f.players[1].options.events.onReady();
  await f.setLyricAccess('active');
  await reopen;
  f.players[1].state = 1;
  f.players[1].options.events.onStateChange({ data: 1 });
  assert.equal(f.analyticsEvents.length, 2);
  const secondParts = f.analyticsEvents[1].split('|');
  assert.equal(secondParts[2], 'sample-hangul');
  assert.notEqual(secondParts[1], firstParts[1]);
});

test('hidden lyrics count zero until revealed during playback', async () => {
  const f = fixture({ samplePreview: false });
  const pending = f.ready('sample-original');
  await f.setLyricAccess('active');
  await pending;
  const p = f.players[0];

  // Hide lyrics before playback starts.
  f.element('toggle-lyrics').click();
  p.state = 1;
  p.options.events.onStateChange({ data: 1 });
  assert.equal(f.analyticsEvents.length, 0);

  // Revealing lyrics while playing counts once.
  f.element('toggle-lyrics').click();
  assert.equal(f.analyticsEvents.length, 1);
  assert.match(
    f.analyticsEvents[0],
    /^catalog_lyric_displayed\|[0-9a-f-]+\|sample-original\|original-only$/,
  );

  // Hiding and revealing again in the same session does not recount.
  f.element('toggle-lyrics').click();
  f.element('toggle-lyrics').click();
  assert.equal(f.analyticsEvents.length, 1);
});

test('sample preview, unsubscribed, empty lyric, and failed sessions emit zero display counts', async () => {
  // Sample preview never emits analytics.
  const preview = fixture({ samplePreview: true });
  await preview.ready('sample-hangul');
  preview.players[0].state = 1;
  preview.players[0].options.events.onStateChange({ data: 1 });
  assert.equal(preview.analyticsEvents.length, 0);

  // Unsubscribed session emits zero.
  const gated = fixture({ samplePreview: false });
  const gatedReady = gated.ready('sample-hangul');
  await gated.setLyricAccess('inactive');
  await gatedReady;
  gated.players[0].state = 1;
  gated.players[0].options.events.onStateChange({ data: 1 });
  assert.equal(gated.analyticsEvents.length, 0);

  // Empty lyric payload emits zero.
  const empty = fixture({
    samplePreview: false,
    timeline: [{ time: 26, text: '' }],
  });
  const emptyReady = empty.ready('sample-original');
  await empty.setLyricAccess('active');
  await emptyReady;
  empty.players[0].state = 1;
  empty.players[0].options.events.onStateChange({ data: 1 });
  assert.equal(empty.analyticsEvents.length, 0);

  // Analytics bridge failure never disrupts playback.
  const broken = fixture({ samplePreview: false });
  broken.window.singBridgeAnalytics = {
    postMessage() {
      throw new Error('Bridge offline');
    },
  };
  const brokenReady = broken.ready('sample-original');
  await broken.setLyricAccess('active');
  await brokenReady;
  broken.players[0].state = 1;
  assert.doesNotThrow(() =>
    broken.players[0].options.events.onStateChange({ data: 1 }),
  );
  assert.equal(broken.element('lyrics-timing').hidden, false);
});
