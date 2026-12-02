import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import test from 'node:test';
import vm from 'node:vm';

export function catalogFragment(timeline) {
  const file = new URL(
    '../shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeCatalog.kt',
    import.meta.url,
  );
  if (!existsSync(file)) return '';
  const [, html, , source] = readFileSync(file, 'utf8').split('"""');
  const json = JSON.stringify(timeline ?? JSON.parse(source))
    .replaceAll('<', '\\u003c')
    .replaceAll('\u2028', '\\u2028')
    .replaceAll('\u2029', '\\u2029');
  return html.replace('__SAMPLE_TIMELINE__', () => json);
}

function catalog() {
  const html = catalogFragment();
  const context = vm.createContext({
    AbortController,
    DOMException,
    TextEncoder,
  });
  for (const match of html.matchAll(/<script>([\s\S]*?)<\/script>/g))
    vm.runInContext(match[1], context);
  return (code) => vm.runInContext(code, context);
}

test('serialized sample text cannot terminate the catalog script', () => {
  const text = '</script><script>throw 1</script><!--<script>"\\\u2028\u2029';
  const html = catalogFragment([{ time: 0, text }]);
  const scripts = [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)];
  assert.equal(scripts.length, 1);
  const context = vm.createContext({
    AbortController,
    DOMException,
    TextEncoder,
  });
  vm.runInContext(scripts[0][1], context);
  assert.equal(vm.runInContext('sampleTimeline[0].text', context), text);
});

test('catalog source returns isolated original-only and Hangul payloads without lyric metadata', async () => {
  const run = catalog();
  assert.equal(run('typeof catalogLyricSource'), 'object');
  const songs = run('catalogSongs');
  assert.equal(songs.length, 2);
  for (const song of songs) {
    assert.equal('lines' in song, false);
    assert.equal(song.videoId, 'hfqzfWWCTTQ');
  }
  const original = await run(
    "catalogLyricSource.load('sample-original', new AbortController().signal)",
  );
  assert.equal(original.lines[0].time, 2);
  assert.equal(original.lines[0].text, '朝の光が窓に届く');
  assert.equal(
    original.lines.some((line) => 'hangul' in line),
    false,
  );
  original.lines[0].text = 'edited';
  const repeat = await run(
    "catalogLyricSource.load('sample-original', new AbortController().signal)",
  );
  assert.equal(repeat.lines[0].text, '朝の光が窓に届く');
  const hangul = await run(
    "catalogLyricSource.load('sample-hangul', new AbortController().signal)",
  );
  assert.equal(hangul.lines[0].hangul, '아사노 히카리가 마도니 토도쿠');
  assert.equal(
    await run(
      "catalogLyricSource.load('unknown', new AbortController().signal)",
    ),
    null,
  );
  await assert.rejects(
    run(
      "catalogLyricSource.load('sample-original', (() => { const c = new AbortController(); c.abort(); return c.signal; })())",
    ),
    /aborted/,
  );
});

test('catalog rejects malformed metadata and ambiguous song identities', () => {
  const run = catalog();
  assert.equal(run('typeof validateCatalog'), 'function');
  for (const change of [
    "id: ''",
    "videoId: 'invalid!' ",
    "displayMode: 'generated'",
    "credits: ''",
    "title: 'x'.repeat(2001)",
  ]) {
    assert.throws(
      () => run(`validateCatalog([{...catalogSongs[0], ${change}}])`),
      /catalog/i,
    );
  }
  assert.throws(
    () => run('validateCatalog([catalogSongs[0], catalogSongs[0]])'),
    /catalog/i,
  );
});

test('lyric validation rejects wrong songs and bounded malformed timelines without partial data', () => {
  const run = catalog();
  assert.equal(run('typeof validateCatalogLyrics'), 'function');
  const check = (payload) =>
    run(`validateCatalogLyrics(catalogSongs[0], ${payload})`);
  assert.throws(() => check("{songId:'other',lines:[]}"), /lyrics/i);
  for (const lines of [
    '[{time:2,text:"a"}, , {time:8,text:"b"}]',
    '[{time:NaN,text:"a"}]',
    '[{time:-1,text:"a"}]',
    '[{time:2,text:"a"},{time:1,text:"b"}]',
    '[{time:1,text:"x".repeat(2001)}]',
    'Array.from({length:1001},(_,i)=>({time:i,text:"a"}))',
    'Array.from({length:1000},(_,i)=>({time:i,text:"あ".repeat(1000)}))',
  ])
    assert.throws(
      () => check(`{songId:'sample-original',lines:${lines}}`),
      /lyrics/i,
    );
  const result = check(
    '{songId:"sample-original",lines:[{time:0,text:"<script>literal</script>",hangul:"must disappear"}]}',
  );
  assert.equal(result.lines[0].text, '<script>literal</script>');
  assert.equal('hangul' in result.lines[0], false);
  assert.equal(check('{songId:"sample-original",lines:[]}').lines.length, 0);
});

test('equal timestamps retain nonempty original and Hangul lines and standalone blanks', () => {
  const run = catalog();
  const result =
    run(`groupCatalogLyrics(validateCatalogLyrics(catalogSongs[1], {songId:'sample-hangul', lines:[
    {time:2,text:'A',hangul:'a'}, {time:2,text:''}, {time:2,text:'B',hangul:'b'},
    {time:8,text:''}, {time:8,text:'C',hangul:'c'}, {time:26,text:''}
  ]}).lines)`);
  assert.deepEqual(JSON.parse(JSON.stringify(result)), [
    {
      time: 2,
      text: 'A\nB',
      parts: [
        { time: 2, text: 'A', hangul: 'a' },
        { time: 2, text: 'B', hangul: 'b' },
      ],
    },
    { time: 8, text: 'C', parts: [{ time: 8, text: 'C', hangul: 'c' }] },
    { time: 26, text: '', parts: [{ time: 26, text: '' }] },
  ]);
});
