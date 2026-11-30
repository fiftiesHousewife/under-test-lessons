// Added only to a branded deck, after deck.js (docs/branding-the-decks.md). A company's closing slide plays silent
// unless it has been recorded, and deck.js says the deck's voice has finished only when a clip ends; so when the last
// slide is silent and comes up while the deck is listening, this says so once that slide has had its time, and the
// published series carries on to the next lesson as it does after a voiced last slide.
(function () {
  var SILENT_SLIDE_MS = 2500;
  var slides = document.querySelectorAll('.deck-slide');
  var last = slides[slides.length - 1];
  var listen = document.querySelector('.deck-listen');
  if (!last || !listen || last.querySelector('audio.voice')) { return; }
  function listening() { return listen.getAttribute('aria-pressed') === 'false'; }
  new MutationObserver(function () {
    if (!last.classList.contains('current') || !listening()) { return; }
    setTimeout(function () {
      if (last.classList.contains('current')) { document.dispatchEvent(new CustomEvent('deck-voice-finished')); }
    }, SILENT_SLIDE_MS);
  }).observe(last, { attributes: true, attributeFilter: ['class'] });
}());
