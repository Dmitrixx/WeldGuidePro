const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const html = fs.readFileSync(path.join(root, 'index.html'), 'utf8');
const js = fs.readFileSync(path.join(root, 'app.js'), 'utf8');
const css = fs.readFileSync(path.join(root, 'style.css'), 'utf8');
const expected = [
  'orientation', 'mode', 'drives', 'position', 'program', 'run',
  'diagnostics', 'welding', 'route', 'recovery', 'input-wait'
];

const ids = [...html.matchAll(/\bid="([^"]+)"/g)].map(match => match[1]);
assert.equal(new Set(ids).size, ids.length, 'HTML IDs must be unique');

const cards = [...html.matchAll(/<article class="lesson-card">([\s\S]*?)<\/article>/g)]
  .map(match => match[1]);
assert.equal(cards.length, expected.length, 'Every lesson must have one card');

const cardIds = cards.map(card => {
  const match = card.match(/data-guided-lesson="([^"]+)"/);
  assert.ok(match, 'Every lesson card must link to a guided lesson');
  assert.match(card, /class="lesson-visual"/, 'Every lesson needs an illustration');
  assert.match(card, /class="lesson-theory"/, 'Every lesson needs a theory panel');
  assert.match(card, /class="lesson-outcomes"/, 'Every lesson needs learning outcomes');
  assert.match(card, /class="lesson-start"/, 'Every lesson needs a start button');
  return match[1];
});
assert.deepEqual([...cardIds].sort(), [...expected].sort(), 'Lesson cards must match the official lesson list');

const catalogStart = js.indexOf('const GUIDED_LESSONS={');
const catalogEnd = js.indexOf('function persistGuidedLesson()', catalogStart);
assert.ok(catalogStart >= 0 && catalogEnd > catalogStart, 'Guided lesson catalog must exist');
const catalog = js.slice(catalogStart, catalogEnd);
const definitions = [...catalog.matchAll(/^\s*"?([\w-]+)"?:\{title:/gm)].map(match => match[1]);
assert.deepEqual([...definitions].sort(), [...expected].sort(), 'Every card must have a guided lesson definition');

const imageNames = [...html.matchAll(/src="assets\/lessons\/([^"]+\.svg)"/g)].map(match => match[1]);
assert.equal(imageNames.length, expected.length, 'Every lesson card must reference one offline SVG');
for (const name of imageNames) {
  const svgPath = path.join(root, 'assets', 'lessons', name);
  assert.ok(fs.existsSync(svgPath), 'Missing lesson image: ' + name);
  const svg = fs.readFileSync(svgPath, 'utf8');
  assert.match(svg, /<svg\b/, name + ' must be SVG');
  assert.match(svg, /<title\b/, name + ' needs an accessible title');
  assert.match(svg, /<desc\b/, name + ' needs an accessible description');
  assert.match(svg, /viewBox=/, name + ' needs a responsive viewBox');
  assert.doesNotMatch(svg, /\b(?:href|src)\s*=\s*["'](?:https?:)?\/\//i, name + ' must not use external resources');
}

assert.match(html, /id="lessonSearch"/, 'Lesson search field is missing');
assert.match(html, /id="lessonSearchClear"/, 'Search reset button is missing');
assert.match(js, /function filterLessonLibrary\(\)/, 'Lesson search handler is missing');
assert.match(js, /lessonGuideArt/, 'Guided steps must show the lesson diagram');
assert.match(js, /lessonGuideProgress/, 'Guided steps must expose step progress');
assert.match(css, /\.lesson-visual/, 'Lesson illustration styles are missing');
assert.match(css, /\.lesson-theory/, 'Lesson theory styles are missing');
assert.match(css, /\.lesson-card\[hidden\]/, 'Search filtering styles are missing');

console.log('Lesson library checks passed: ' + cards.length + ' cards, ' + imageNames.length + ' offline SVGs, ' + definitions.length + ' guided lessons.');
