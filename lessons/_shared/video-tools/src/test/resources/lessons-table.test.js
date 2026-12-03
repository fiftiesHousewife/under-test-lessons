// Runs the lessons table's script on a stand-in page, and prints, after each step, the shown rows' lessons in the
// order they appear. Run with: node lessons-table.test.js <lessons.html> <search.js> <search.json> <synonyms> <load>,
// where load is "loads" or "fails", as when the pages are opened as files.
const fs = require('fs');
const [page, matcher, index, synonyms, load] = process.argv.slice(2);
global.LessonSearch = require(matcher);
const html = fs.readFileSync(page, 'utf8');
const script = html.slice(html.lastIndexOf('<script>') + '<script>'.length, html.lastIndexOf('</script>'));
const rows = [...html.matchAll(/<tr data-id="([^"]+)" data-stage="(\d+)" data-level="(\d+)">(.*?)<\/tr>/g)]
  .map(m => ({ dataset: { id: m[1], stage: m[2], level: m[3] }, textContent: m[4].replace(/<[^>]+>/g, ''),
    hidden: false, children: [] }));
const shown = [...rows];
const elements = {
  rows: { appendChild: r => { shown.splice(shown.indexOf(r), 1); shown.push(r); } },
  stage: { value: '' }, level: { value: '' }, find: { value: '' }, shown: { textContent: '' }
};
global.document = {
  getElementById: id => elements[id],
  querySelectorAll: selector => (selector === '#rows tr' ? rows : [])
};
const answer = file => Promise.resolve({ json: () => JSON.parse(fs.readFileSync(file, 'utf8')),
  text: () => fs.readFileSync(file, 'utf8') });
global.window = { fetch: true };
global.fetch = name => (load === 'loads'
  ? answer(name === 'search.json' ? index : synonyms) : Promise.reject(new Error('not served')));
const report = label => console.log(label + ': ' + shown.filter(r => !r.hidden).map(r => r.dataset.id).join(' ')
  + ' (' + elements.shown.textContent + ')');
const type = (words, label) => { elements.find.value = words; elements.find.oninput(); report(label); };
eval(script);
setTimeout(() => {
  type('card numbers in the logs', 'problem');
  elements.stage.value = '0';
  elements.stage.onchange();
  report('problem in the first stage');
  elements.stage.value = '';
  type('', 'cleared');
  type('mutation', 'word');
}, 0);
