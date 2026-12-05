// Slide deck controls: the Back and Next buttons, arrow keys, space or a click (on the left third of a slide to go
// back) move between slides; N shows the speaker notes; the address remembers the slide (#3), so a link can point at
// one. A deck with its voice (buildLessonDeckVoice) plays itself when it opens: each slide's narration, then the next
// slide when it ends. The Mute button, or V, stops the voice, and the deck then moves only when you move it; Unmute
// carries on from the slide you are on. While muted, moving by hand stays silent too. Muting is remembered, so the
// next deck opens muted too. Pause (or P) holds the voice and the slide; Play carries on. Where the voice review runs
// on this machine, the deck is in review mode, with its own buttons (below).
(function () {
  var slides = Array.prototype.slice.call(document.querySelectorAll('.deck-slide'));
  var counter = document.createElement('div');
  counter.className = 'deck-counter';
  document.body.appendChild(counter);
  var current = Math.max(0, Math.min(slides.length - 1, (parseInt(location.hash.slice(1), 10) || 1) - 1));
  function fit() {
    var scale = Math.min(window.innerWidth / 1920, window.innerHeight / 1080);
    document.documentElement.style.setProperty('--scale', String(scale));
  }
  // One player for every slide: browsers that guard autoplay (Safari, and others) let an audio element play without a
  // click only once a click has started that same element, so a player per slide would fall silent after the first.
  // While listening, the silence between one slide's narration and the next is GAP_MS + LEAD_MS: the next slide comes
  // up GAP_MS after the narration ends, and its narration starts LEAD_MS after the slide appears, so its heading can be
  // read first. A slide with no narration stays SILENT_SLIDE_MS.
  var LEAD_MS = 800;
  var GAP_MS = 3200;
  var SILENT_SLIDE_MS = 2500;
  var listening = false;
  var listen = null;
  var nextTimer = null;
  var player = null;
  var unlocked = false;
  var turn = 0;
  var paused = false;
  var pauseButton = null;
  var readSlide = -1;
  var muted = false;
  function clipSource(index) {
    var clip = slides[index] && slides[index].querySelector('audio.voice');
    return clip ? clip.getAttribute('src') : null;
  }
  // Each clip is downloaded whole before its slide comes up (the next slide's while this one plays), so a slow
  // network can't stretch the pause: the player is given the downloaded copy, which starts at once. Where the
  // download fails, as for a deck opened from a file, the player is given the clip's own address.
  var loads = {};
  function load(source) {
    if (!loads[source]) {
      loads[source] = (typeof fetch === 'function' ? fetch(source) : Promise.reject(new Error('no fetch')))
        .then(function (response) {
          if (!response.ok) { throw new Error(String(response.status)); }
          return response.blob();
        })
        .then(function (blob) { return URL.createObjectURL(blob); })
        .catch(function () { return source; });
    }
    return loads[source];
  }
  function stopVoice() {
    clearTimeout(nextTimer);
    turn++;
    if (player) { player.pause(); }
  }
  function slideRead() {
    if (!listening) { return; }
    if (current === slides.length - 1) { document.dispatchEvent(new CustomEvent('deck-voice-finished')); }
    nextTimer = setTimeout(function () { advance(); }, GAP_MS);
  }
  function start(source, refused) {
    if (!player) { player = new Audio(); player.onended = slideRead; }
    player.src = source;
    readSlide = current;
    player.play().then(function () { unlocked = true; }).catch(refused);
  }
  function playVoice() {
    var source = clipSource(current);
    if (!source) { nextTimer = setTimeout(function () { advance(); }, SILENT_SLIDE_MS); return; }
    var next = clipSource(current + 1);
    if (next) { load(next); }
    // Until the browser has let the player play once, it plays at once, inside the click that started listening.
    if (!unlocked) { start(source, waitForClick); return; }
    var mine = turn;
    var shown = Date.now();
    load(source).then(function (copy) {
      if (mine !== turn || !listening) { return; }
      nextTimer = setTimeout(function () { start(copy, waitForClick); }, Math.max(0, LEAD_MS - (Date.now() - shown)));
    });
  }
  // Moving to a slide by hand, when the deck has stopped by itself (its end), reads that slide's narration once, at
  // once, without moving on when it ends. Once muted, it reads nothing.
  function readThisSlide() {
    stopVoice();
    var source = clipSource(current);
    if (!source) { return; }
    start(source, function () { /* the browser refused: the slide stays, silent, until the next move */ });
  }
  function advance() {
    if (current < slides.length - 1) { show(current + 1); } else { setListening(false); }
  }
  // A browser may refuse sound until there has been a click on the page, as on a first visit, so the deck then asks
  // for one rather than falling silent: any click starts the voice.
  var waiting = false;
  function waitForClick() {
    setListening(false);
    waiting = true;
    if (listen) { listen.textContent = 'Click for sound'; listen.classList.add('waiting'); }
  }
  // Pause holds the slide and stops the voice mid-sentence; Play carries on from the same word. Paused in the silence
  // between slides, Play moves on; paused after a move by hand, Play reads the slide now showing.
  function togglePause() {
    if (!listening) { return; }
    paused = !paused;
    if (paused) {
      clearTimeout(nextTimer);
      turn++;
      if (player) { player.pause(); }
    } else if (player && readSlide === current && !player.ended) {
      player.play().catch(waitForClick);
    } else if (player && readSlide === current) {
      nextTimer = setTimeout(function () { advance(); }, LEAD_MS);
    } else {
      playVoice();
    }
    showPause();
  }
  function showPause() {
    if (!pauseButton) { return; }
    pauseButton.textContent = paused ? 'Play' : 'Pause';
    pauseButton.setAttribute('aria-pressed', String(paused));
    pauseButton.hidden = !listening;
  }
  function setListening(on) {
    waiting = false;
    paused = false;
    if (listen) { listen.classList.remove('waiting'); }
    listening = on;
    stopVoice();
    if (listen) { listen.textContent = on ? 'Mute' : 'Unmute'; listen.setAttribute('aria-pressed', String(!on)); }
    showPause();
    if (on) { playVoice(); }
  }
  // Muting by hand is remembered for the next deck; a browser without storage simply starts each deck with sound.
  var MUTED = 'deck-voice-muted';
  function remembered() {
    try { return window.localStorage.getItem(MUTED) === '1'; } catch (e) { return false; }
  }
  function toggleSound() {
    var muting = listening;
    muted = muting;
    try { window.localStorage.setItem(MUTED, muting ? '1' : '0'); } catch (e) { /* not remembered, nothing more */ }
    setListening(!muting);
  }
  // A live run's clip plays from its start, muted, whenever its slide comes up, and stops when the slide goes.
  // A live run kept as a cast plays in the asciinema player: from its start whenever its slide comes up, with long
  // waits shortened (the run's own pauses, such as Gradle starting, kept to a second), and paused when the slide goes.
  function playCast(slide, here) {
    var box = slide.querySelector('.live-run.cast');
    if (!box || !window.AsciinemaPlayer) { return; }
    if (!here) { if (box.player) { box.player.pause(); } return; }
    if (box.player) { box.player.dispose(); }
    var cast = box.querySelector('script').textContent;
    box.player = window.AsciinemaPlayer.create({ data: cast }, box, {
      autoPlay: true, idleTimeLimit: 1, fit: 'width', controls: false, theme: 'monokai', terminalFontSize: '15px'
    });
  }
  function playRuns() {
    slides.forEach(function (slide, i) {
      playCast(slide, i === current);
    });
  }
  function show(index, byHand) {
    current = Math.max(0, Math.min(slides.length - 1, index));
    playRuns();
    slides.forEach(function (slide, i) { slide.classList.toggle('current', i === current); });
    counter.textContent = (current + 1) + ' / ' + slides.length;
    history.replaceState(null, '', '#' + (current + 1));
    if (listening) {
      stopVoice();
      if (!paused) { playVoice(); }
    } else if (byHand && listen && !muted) {
      readThisSlide();
    }
  }
  function move(step) { show(current + step, true); }
  function control(className, text, onClick) {
    var button = document.createElement('button');
    button.className = className;
    button.type = 'button';
    button.textContent = text;
    // Each button gives up the focus once clicked, so a later space bar moves the slide on rather than pressing the
    // button again.
    button.addEventListener('click', function (event) { onClick(event); button.blur(); });
    document.body.appendChild(button);
    return button;
  }
  control('deck-move deck-back', '\u2039 Back', function () { move(-1); });
  control('deck-move deck-next', 'Next \u203a', function () { move(1); });
  if (document.querySelector('audio.voice')) {
    listen = control('deck-listen', 'Unmute', toggleSound);
    listen.setAttribute('aria-pressed', 'true');
    pauseButton = control('deck-pause', 'Pause', togglePause);
    showPause();
  }
  var review = false;
  document.addEventListener('keydown', function (event) {
    if (box) { return; }
    if ((event.key === 'x' || event.key === 'X') && review) { problem(); }
    if (['ArrowRight', 'ArrowDown', 'PageDown', ' '].indexOf(event.key) >= 0) { move(1); event.preventDefault(); }
    if (['ArrowLeft', 'ArrowUp', 'PageUp', 'Backspace'].indexOf(event.key) >= 0) { move(-1); event.preventDefault(); }
    if (event.key === 'Home') { show(0, true); }
    if (event.key === 'End') { show(slides.length - 1, true); }
    if (event.key === 'n' || event.key === 'N') { document.body.classList.toggle('show-notes'); }
    if ((event.key === 'v' || event.key === 'V') && listen) { toggleSound(); }
    if (event.key === 'p' || event.key === 'P') { togglePause(); }
  });
  document.addEventListener('click', function (event) {
    if (waiting) { setListening(true); return; }
    if (event.target.closest('a, .notes, button, .deck-review-box')) { return; }
    move(event.clientX < window.innerWidth / 3 ? -1 : 1);
  });
  // Review mode, only where the voice review runs on this machine (production/voice-review), which answers at
  // localhost; anywhere else none of its buttons appear. Edit voice opens the review of this lesson's voice. Problem
  // (or X) pauses the deck and asks what is wrong; the note is kept with the slide and the sentence the voice was
  // saying, in the review's list of problems (review/problems.md), and the deck plays on. Where problems on this lesson
  // have been fixed, Check fixes plays each one's slide again, to accept the fix or say it is still wrong.
  var REVIEW = 'http://localhost:8765';
  var lesson = ((location.pathname || '').split('/').pop() || '').replace(/\.deck\.html$|\.html$/, '');
  var box = null;
  var boxHeld = false;
  var checking = [];
  var checkButton = null;
  function post(path, body) {
    return fetch(REVIEW + path, {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
    }).then(function (answer) { return answer.json(); }).then(function (json) {
      if (json.error) { throw new Error(json.error); }
      return json;
    });
  }
  function titleOf(index) {
    var heading = slides[index].querySelector('h1');
    return heading ? heading.textContent.trim() : '';
  }
  // The sentence the voice is saying, found from how far through the slide's clip it is, since the slide's notes
  // hold the words the clip reads. Empty where the voice isn't reading this slide.
  function saying() {
    var notes = slides[current].querySelector('.notes');
    var text = notes ? notes.textContent.trim() : '';
    if (!text || !player || readSlide !== current || !player.duration) { return ''; }
    var sentences = text.match(/[^.!?]+[.!?]+\S*\s*|[^.!?]+$/g) || [text];
    var reached = text.length * player.currentTime / player.duration;
    var seen = 0;
    for (var i = 0; i < sentences.length; i++) {
      seen += sentences[i].length;
      if (seen >= reached) { return sentences[i].trim(); }
    }
    return sentences[sentences.length - 1].trim();
  }
  function closeBox() {
    if (box) { box.remove(); }
    box = null;
    if (boxHeld && listening && paused) { togglePause(); }
    boxHeld = false;
  }
  // A box with a heading, a note to type and its choices; the first choice is Enter, the last Escape. A choice that
  // fails, such as a save the review refused, leaves the box open with the note still in it. Holding pauses the deck
  // while the box is open.
  function openBox(heading, choices, hold) {
    closeBox();
    boxHeld = hold && listening && !paused;
    if (boxHeld) { togglePause(); }
    box = document.createElement('form');
    box.className = 'deck-review-box';
    var title = document.createElement('p');
    title.textContent = heading;
    var note = document.createElement('textarea');
    note.placeholder = 'What is wrong? (or leave it empty)';
    var message = document.createElement('p');
    message.className = 'deck-review-message';
    [title, note, message].forEach(function (part) { box.appendChild(part); });
    var buttons = choices.map(function (choice) {
      var button = document.createElement('button');
      button.type = 'button';
      button.textContent = choice.text;
      button.addEventListener('click', function () {
        Promise.resolve(choice.act(note.value)).then(function () { if (!choice.stays) { closeBox(); } })
          .catch(function (error) { message.textContent = 'Not saved: ' + error.message; });
      });
      box.appendChild(button);
      return button;
    });
    note.addEventListener('keydown', function (event) {
      if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); buttons[0].click(); }
      if (event.key === 'Escape') { buttons[buttons.length - 1].click(); }
    });
    document.body.appendChild(box);
    if (hold) { note.focus(); }
  }
  function counted(answer) {
    checking = answer.toCheck.slice();
    if (!checkButton && checking.length) { checkButton = control('deck-check', '', checkNext); }
    if (checkButton) {
      checkButton.textContent = 'Check fixes (' + checking.length + ')';
      checkButton.hidden = !checking.length;
    }
  }
  function problem() {
    if (box) { return; }
    var found = { lesson: lesson, slide: current + 1, title: titleOf(current), said: saying() };
    openBox('Problem on slide ' + found.slide + (found.said ? ', at "' + found.said + '"' : ''), [
      { text: 'Save', act: function (note) { found.note = note; return post('/problem', found).then(counted); } },
      { text: 'Cancel', act: function () { /* nothing kept */ } }
    ], true);
  }
  // The slide a fixed problem is on: the one with its title, as slides may have moved since, or else its number.
  function slideOf(fixed) {
    for (var i = 0; i < slides.length; i++) { if (titleOf(i) === fixed.title) { return i; } }
    return Math.min(slides.length, fixed.slide) - 1;
  }
  function checkNext() {
    if (!checking.length) { closeBox(); return; }
    var fixed = checking[0];
    show(slideOf(fixed), true);
    var answered = function (answer) { counted(answer); checkNext(); };
    openBox('Slide ' + fixed.slide + ': ' + (fixed.note || 'no note') + ' Fixed: ' + fixed.fix, [
      { text: 'Accept', stays: true, act: function () { return post('/problem/accept', fixed).then(answered); } },
      { text: 'Still wrong', stays: true, act: function (note) {
        return post('/problem/again', Object.assign({ again: note }, fixed)).then(answered);
      } },
      { text: 'Later', act: function () { /* checked another time */ } }
    ], false);
  }
  if (lesson && window.fetch && window.AbortController) {
    var asking = new AbortController();
    setTimeout(function () { asking.abort(); }, 1000);
    fetch(REVIEW + '/ping', { signal: asking.signal }).then(function (answer) {
      if (!answer.ok) { return; }
      review = true;
      control('deck-edit', 'Edit voice', function () {
        window.open(REVIEW + '/lesson/' + encodeURIComponent(lesson), 'voice-review');
      });
      control('deck-problem', 'Problem', problem);
      post('/problems', { lesson: lesson }).then(counted).catch(function () { /* no list: nothing to check */ });
    }).catch(function () { /* not running here: no buttons */ });
  }
  window.addEventListener('resize', fit);
  fit();
  show(current);
  muted = Boolean(listen) && remembered();
  if (listen && !muted) { setListening(true); }
}());
