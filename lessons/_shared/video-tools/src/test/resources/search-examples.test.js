// Runs the home page's search over the published index for each example question, and checks which lesson comes
// first, or that nothing does. Run with: node search-examples.test.js <search.js> <search.json> <synonyms> <examples>.
// Prints an "ok" or "FAIL" line for each question, with what was found.
const fs = require('fs');
const [matcher, index, synonyms, examples] = process.argv.slice(2);
const LessonSearch = require(matcher);
const prepared = LessonSearch.prepare(JSON.parse(fs.readFileSync(index, 'utf8')), fs.readFileSync(synonyms, 'utf8'));
let failures = 0;
fs.readFileSync(examples, 'utf8').split('\n').filter(line => line.trim() && !line.startsWith('#')).forEach(line => {
  const [question, expected] = line.split('|').map(part => part.trim());
  const found = LessonSearch.find(prepared, question, 5);
  const first = found.length ? found[0].id : 'none';
  const ok = first === expected;
  failures += ok ? 0 : 1;
  console.log((ok ? 'ok   ' : 'FAIL ') + question + ' -> ' + (found.map(r => r.id + ' [' + r.marked + ']').join('; ')
    || 'none') + (ok ? '' : ' (expected ' + expected + ')'));
});
process.exitCode = failures ? 1 : 0;
