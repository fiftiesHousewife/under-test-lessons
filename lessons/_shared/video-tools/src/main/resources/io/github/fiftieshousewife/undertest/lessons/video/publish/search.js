// The home page's search (docs/decisions/0045): matches a reader's problem, in their own words, to the lessons that
// help. It splits the question into words, drops the commonest, adds each word's synonyms (search-synonyms.txt), and
// scores each lesson in search.json: a word in one of its problem sentences counts most, then its title and question,
// then its tools, toolkit techniques and stage; a word few lessons share counts more than one most of them share.
// Each result carries the sentence or field that matched best, its matched words marked. No libraries: it runs in the
// browser, and in Node for the build's example questions.
var LessonSearch = (function () {
  'use strict';

  const COMMON = new Set(('a an the and or but of to in on at for with by from as into than then so if is are was were '
    + 'be been being am it its this that these those there here i im ive me my we our us you your they them their '
    + 'he she his her what which who how why when where do does did doing done can cant could would should will wont '
    + 'may might must not no dont doesnt didnt isnt arent wasnt has have had having get gets got just very too also '
    + 'any some all each every one about up out over own same such more most way want need help please make makes '
    + 'made thing things really still yet even lot lots keep keeps use uses used using').split(' '));
  const WEIGHTS = { problem: 3, title: 2, question: 2, about: 1.5, tools: 1.5, techniques: 1.5, stage: 1 };
  const SYNONYM = 0.75;
  const START_OF_A_WORD = 0.6;
  const SHORTEST_START = 4;
  const CLOSE_TO_BEST = 0.4;

  // A word's plain form, so "fails", "failed" and "failing" match "fail".
  function stem(word) {
    let plain = word;
    if (plain.length > 5 && plain.endsWith('ies')) {
      plain = plain.slice(0, -3) + 'y';
    } else if (/(ss|x|ch|sh)es$/.test(plain)) {
      plain = plain.slice(0, -2);
    } else if (plain.length > 5 && plain.endsWith('ing')) {
      plain = plain.slice(0, -3);
    } else if (plain.length > 4 && plain.endsWith('ed')) {
      plain = plain.slice(0, -2);
    } else if (plain.length > 3 && plain.endsWith('s') && !plain.endsWith('ss')) {
      plain = plain.slice(0, -1);
    }
    if (/([b-df-hj-km-np-rtv-z])\1$/.test(plain) && !/(ll|ss)$/.test(plain)) {
      plain = plain.slice(0, -1);
    }
    return plain.length > 3 && plain.endsWith('e') ? plain.slice(0, -1) : plain;
  }

  function words(text) {
    return (text || '').toLowerCase().replace(/['’]/g, '').match(/[a-z0-9]+/g) || [];
  }

  // A field to match: the text shown, and its words; a title also matches the words of its lesson's id.
  function field(kind, text, alsoMatching) {
    const all = words(text).concat(words(alsoMatching));
    return { kind: kind, text: text || '', weight: WEIGHTS[kind], stems: new Set(all.map(stem)) };
  }

  // The index and the synonym groups, ready to search.
  function prepare(index, synonyms) {
    const groups = new Map();
    synonyms.split('\n').map(line => line.trim()).filter(line => line && !line.startsWith('#')).forEach(line => {
      const group = line.split(/\s+/).map(stem);
      group.forEach(word => groups.set(word, (groups.get(word) || []).concat(group)));
    });
    const lessons = index.lessons.map(lesson => ({
      lesson: lesson,
      fields: (lesson.problems || []).map(sentence => field('problem', sentence)).concat([field('title', lesson.title, lesson.id.replace(/-/g, ' ')),
        field('question', lesson.question), field('about', lesson.about), field('tools', lesson.tools),
        field('techniques', lesson.techniques), field('stage', lesson.stage)])
    }));
    return { lessons: lessons, groups: groups };
  }

  // The question's words worth matching, each with its synonyms and how rare it is among the lessons.
  function terms(prepared, question) {
    const stems = [...new Set(words(question).filter(word => word.length > 1 && !COMMON.has(word)).map(stem))];
    return stems.map(word => {
      const term = { word: word, others: (prepared.groups.get(word) || []).filter(other => other !== word) };
      const sharing = prepared.lessons.filter(entry => entry.fields.some(f => hit(f, term) > 0)).length;
      term.rarity = Math.log(1 + prepared.lessons.length / Math.max(1, sharing));
      return term;
    });
  }

  // How well a field holds the word: itself, a synonym, or a longer word it starts ("postgres" in "postgresql").
  function hit(f, term) {
    if (f.stems.has(term.word)) {
      return 1;
    }
    if (term.others.some(other => f.stems.has(other))) {
      return SYNONYM;
    }
    return startsAWord(f, term.word) ? START_OF_A_WORD : 0;
  }

  function startsAWord(f, word) {
    return word.length >= SHORTEST_START && [...f.stems].some(stem => stem.length > word.length && stem.startsWith(word));
  }

  // A lesson's score: each word at its best field, plus the one field that matched most of the question.
  function score(entry, asked) {
    const fieldScore = f => f.weight * asked.reduce((sum, term) => sum + hit(f, term) * term.rarity, 0);
    const best = entry.fields.reduce((a, b) => (fieldScore(b) > fieldScore(a) ? b : a));
    const each = asked.reduce((sum, term) => sum + term.rarity
      * Math.max(...entry.fields.map(f => f.weight * hit(f, term))), 0);
    return { entry: entry, score: each + fieldScore(best), best: best };
  }

  function escape(text) {
    return String(text).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  }

  // The text, escaped, with each word that matched the question in <mark>.
  function mark(text, f, asked) {
    const matched = new Set();
    asked.forEach(term => [term.word].concat(term.others).filter(word => f.stems.has(word)).forEach(word => {
      matched.add(word);
    }));
    asked.filter(term => term.word.length >= SHORTEST_START).forEach(term => f.stems.forEach(stem => {
      if (stem.startsWith(term.word)) {
        matched.add(stem);
      }
    }));
    return text.split(/([A-Za-z0-9'’]+)/).map((part, i) => {
      const word = stem(part.toLowerCase().replace(/['’]/g, ''));
      return i % 2 === 1 && matched.has(word) ? '<mark>' + escape(part) + '</mark>' : escape(part);
    }).join('');
  }

  // The lessons that best fit the question, best first, at most limit of them; none when no word matched.
  function find(prepared, question, limit) {
    const asked = terms(prepared, question);
    const scored = prepared.lessons.map(entry => score(entry, asked)).filter(found => found.score > 0)
      .sort((a, b) => b.score - a.score);
    const top = scored.length ? scored[0].score : 0;
    return scored.filter(found => found.score >= top * CLOSE_TO_BEST).slice(0, limit || 5).map(found => ({
      id: found.entry.lesson.id, title: found.entry.lesson.title, deck: found.entry.lesson.deck,
      stage: found.entry.lesson.stage, stageNumber: found.entry.lesson.stageNumber, level: found.entry.lesson.level,
      field: found.best.kind, text: found.best.text, marked: mark(found.best.text, found.best, asked)
    }));
  }

  return { prepare: prepare, find: find, escape: escape, stem: stem };
}());

if (typeof module !== 'undefined') {
  module.exports = LessonSearch;
}
