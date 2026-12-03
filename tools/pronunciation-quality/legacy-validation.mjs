// Validate archived pronunciation captures without the retired generation server.
const languages = ['ja', 'ko', 'en', 'es', 'und'];
function object(value, keys) {
  if (
    !value ||
    typeof value !== 'object' ||
    Array.isArray(value) ||
    Object.keys(value).sort().join() !== [...keys].sort().join()
  )
    throw new Error('Invalid fields');
}
function string(value, max) {
  if (typeof value !== 'string' || !value.length || value.length > max)
    throw new Error('Invalid text');
}
export function validateRequest(value) {
  // context holds up to two read-only neighbor lines per side; it has no IDs, so it can never be returned.
  const hasContext =
    value && typeof value === 'object' && Object.hasOwn(value, 'context');
  object(
    value,
    hasContext ? ['target', 'lines', 'context'] : ['target', 'lines'],
  );
  if (hasContext) {
    object(value.context, ['before', 'after']);
    for (const side of [value.context.before, value.context.after]) {
      if (!Array.isArray(side) || side.length > 2)
        throw new Error('Invalid context');
      for (const text of side) string(text, 500);
    }
  }
  if (
    !['ko', 'en'].includes(value.target) ||
    !Array.isArray(value.lines) ||
    !value.lines.length ||
    value.lines.length > 12
  )
    throw new Error('Invalid request');
  const ids = new Set();
  let length = 0;
  for (const line of value.lines) {
    object(line, ['id', 'text']);
    string(line.id, 40);
    string(line.text, 500);
    if (!/^line-\d+$/.test(line.id) || ids.has(line.id))
      throw new Error('Invalid ID');
    ids.add(line.id);
    length += line.text.length;
  }
  if (length > 3000) throw new Error('Request too large');
  return value;
}
export function validateResult(request, value) {
  object(value, ['target', 'lines']);
  if (
    value.target !== request.target ||
    !Array.isArray(value.lines) ||
    value.lines.length !== request.lines.length
  )
    throw new Error('Invalid result');
  value.lines.forEach((line, index) => {
    object(line, ['id', 'segments']);
    if (
      line.id !== request.lines[index].id ||
      !Array.isArray(line.segments) ||
      !line.segments.length ||
      line.segments.length > 40
    )
      throw new Error('Invalid line');
    for (const segment of line.segments) {
      object(segment, [
        'source',
        'language',
        'reading',
        'pronunciation',
        'needsReview',
      ]);
      string(segment.source, 500);
      if (
        !languages.includes(segment.language) ||
        typeof segment.needsReview !== 'boolean'
      )
        throw new Error('Invalid phrase');
      for (const key of ['reading', 'pronunciation'])
        if (segment[key] !== null) string(segment[key], 1000);
      // An archived review flag can coexist with a generated pronunciation.
      const retainsSource =
        segment.language === request.target || segment.language === 'und';
      if (retainsSource && segment.pronunciation !== null)
        throw new Error('Unknown or same-language phrase must retain source');
      if (segment.language === 'und' && !segment.needsReview)
        throw new Error('Unknown language requires review');
      if (segment.pronunciation !== null && !segment.pronunciation.trim())
        throw new Error('Pronunciation must not be blank');
      if (
        !retainsSource &&
        !segment.needsReview &&
        segment.pronunciation === null
      )
        throw new Error('Foreign phrase requires pronunciation');
    }
    if (
      line.segments.map((s) => s.source).join('') !== request.lines[index].text
    )
      throw new Error('Source changed');
  });
  return value;
}
