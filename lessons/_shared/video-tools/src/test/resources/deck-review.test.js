// Drives lessons/_shared/slides/deck.js in review mode, with a stand-in page and a stand-in voice review answering at
// localhost: the Problem key pauses the deck and keeps a note with the slide and the sentence being said, and Check
// fixes plays a fixed problem's slide to accept it.
// Run with: node deck-review.test.js <path to deck.js>. Prints "ok" lines and exits 1 on the first failure.
const fs = require('fs');
const script = fs.readFileSync(process.argv[2], 'utf8');
let failures = 0;
function check(what, ok) { console.log((ok ? 'ok   ' : 'FAIL ') + what); if (!ok) { failures++; } }

let clickInProgress = false;
class FakeAudio {
  constructor(src) { this.src = src || ''; this.unlocked = false; this.paused = true; this.currentTime = 0; this.duration = 0; }
  play() {
    if (!clickInProgress && !this.unlocked) { return Promise.reject(new Error('NotAllowedError')); }
    this.unlocked = true; this.paused = false; return Promise.resolve();
  }
  pause() { this.paused = true; }
  getAttribute(name) { return name === 'src' ? this.src : null; }
}
const players = [];
global.Audio = function () { const player = new FakeAudio(); players.push(player); return player; };
const onPage = [];
function element(tag) {
  return { tagName: tag.toUpperCase(), className: '', textContent: '', value: '', hidden: false, attributes: {}, listeners: {},
    children: [], classList: { toggle() {}, add() {}, remove() {} },
    setAttribute(k, v) { this.attributes[k] = v; }, getAttribute(k) { return this.attributes[k]; },
    addEventListener(n, fn) { (this.listeners[n] = this.listeners[n] || []).push(fn); },
    fire(n, event) { (this.listeners[n] || []).forEach(fn => fn(Object.assign({ target: this, preventDefault() {} }, event))); },
    click() { clickInProgress = true; this.fire('click', {}); clickInProgress = false; },
    appendChild(child) { this.children.push(child); }, remove() { onPage.splice(onPage.indexOf(this), 1); },
    focus() { this.focused = true; }, querySelector() { return null; }, closest() { return this; }, blur() {} };
}
const shown = [['Intro', 'First sentence here. Second one now. Third.'], ['Middle', 'Hello.'], ['Third slide', 'Bye.']];
const slides = shown.map(([title, notes], i) => Object.assign(element('section'), {
  querySelector: s => ({ 'audio.voice': new FakeAudio('clip' + i + '.m4a'), h1: { textContent: title },
    '.notes': { textContent: notes } })[s] || null }));
const documentListeners = {};
const posted = [];
const fixedOne = { lesson: 'demo', slide: 3, title: 'Third slide', said: 'Bye.', note: 'Too quiet.', fix: 'Louder.' };
const answers = { '/problems': { open: [], toCheck: [fixedOne] }, '/problem': { open: [{}], toCheck: [fixedOne] },
  '/problem/accept': { open: [], toCheck: [] } };
global.fetch = (url, options) => {
  const path = url.replace('http://localhost:8765', '');
  if (path === '/ping') { return Promise.resolve({ ok: true }); }
  if (options && options.method === 'POST') {
    posted.push({ path: path, body: JSON.parse(options.body) });
    return Promise.resolve({ ok: true, json: () => Promise.resolve(answers[path]) });
  }
  return Promise.reject(new Error('offline'));
};
global.window = { innerWidth: 1920, innerHeight: 1080, addEventListener() {}, fetch: global.fetch,
  AbortController: AbortController, open() {} };
global.location = { hash: '', search: '', pathname: '/decks/demo.deck.html' };
let address = '';
global.history = { replaceState(state, title, url) { address = url; } };
global.CustomEvent = function (type) { this.type = type; };
const timers = [];
global.setTimeout = (fn) => { timers.push(fn); return timers.length; };
global.clearTimeout = id => { if (id) { timers[id - 1] = null; } };
async function settle() { for (let k = 0; k < 6; k++) { await new Promise(resolve => setImmediate(resolve)); } }
global.document = {
  documentElement: { style: { setProperty() {} } },
  body: Object.assign(element('body'), { appendChild(el) { onPage.push(el); } }),
  createElement: tag => element(tag),
  querySelectorAll: s => (s === '.deck-slide' ? slides : []),
  querySelector: s => (s === 'audio.voice' ? slides[0].querySelector(s) : null),
  addEventListener(n, fn) { (documentListeners[n] = documentListeners[n] || []).push(fn); },
  dispatchEvent(e) { (documentListeners[e.type] || []).forEach(fn => fn(e)); }
};
const byClass = name => onPage.find(el => el.className === name);
const press = key => (documentListeners.keydown || []).forEach(fn => fn({ key: key, target: document.body, preventDefault() {} }));

(async () => {
eval(script);
await settle();
check('review mode adds Edit voice and Problem', Boolean(byClass('deck-edit')) && Boolean(byClass('deck-problem')));
check('a fixed problem offers Check fixes', byClass('deck-check') && byClass('deck-check').textContent === 'Check fixes (1)');
byClass('deck-listen').click();
const player = players[0];
player.duration = 10;
player.currentTime = 6;
press('x');
const box = byClass('deck-review-box');
check('X opens the box to type a note', Boolean(box));
check('the box pauses the deck', byClass('deck-pause').textContent === 'Play' && player.paused);
press('ArrowRight');
check('the deck\'s keys wait while the box is open', address === '#1');
const note = box.children.find(part => part.tagName === 'TEXTAREA');
note.value = 'Too fast';
note.fire('keydown', { key: 'Enter', shiftKey: false });
await settle();
const saved = posted.find(post => post.path === '/problem');
check('Enter keeps the problem with its slide, title and note', saved && saved.body.slide === 1
  && saved.body.title === 'Intro' && saved.body.note === 'Too fast' && saved.body.lesson === 'demo');
check('and the sentence the voice was saying', saved && saved.body.said === 'Second one now.');
check('the box closes and the deck plays on', !byClass('deck-review-box') && byClass('deck-pause').textContent === 'Pause');
byClass('deck-check').click();
const checking = byClass('deck-review-box');
check('Check fixes shows the fixed problem\'s slide, found by its title', address === '#3');
check('and says what was wrong and what changed', checking && checking.children[0].textContent === 'Slide 3: Too quiet. Fixed: Louder.');
checking.children.find(part => part.textContent === 'Accept').click();
await settle();
const accepted = posted.find(post => post.path === '/problem/accept');
check('Accept sends the fixed problem back', accepted && accepted.body.title === 'Third slide' && accepted.body.fix === 'Louder.');
check('with none left to check, the box closes and Check fixes goes', !byClass('deck-review-box') && byClass('deck-check').hidden);
if (failures) { process.exit(1); }
})();
