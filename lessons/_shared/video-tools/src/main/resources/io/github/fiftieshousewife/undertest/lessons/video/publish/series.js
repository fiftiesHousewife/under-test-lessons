// Added to each published deck: links back to the index and on to the next lesson, and, unless muted, the next
// lesson carries on when this one's last slide has been read.
(function () {
  var me = document.currentScript;
  var previous = me.getAttribute('data-previous');
  var next = me.getAttribute('data-next');
  var place = me.getAttribute('data-place');
  if (place) {
    var where = document.createElement('div');
    where.className = 'series-place';
    where.textContent = place;
    document.body.appendChild(where);
    // The intro slide names the lesson's stage of the journey, above its title.
    var title = document.querySelector('.deck-slide h1');
    if (title) {
      var stage = document.createElement('p');
      stage.className = 'stage-kicker';
      stage.textContent = place;
      title.parentNode.insertBefore(stage, title);
    }
  }
  var nav = document.createElement('nav');
  nav.className = 'series-links';
  nav.innerHTML = (previous ? '<a href="' + previous + '.html#1">‹ Previous lesson</a>' : '')
    + '<a href="index.html">All lessons</a>'
    + (next ? '<a href="' + next + '.html#1">Next lesson ›</a>' : '');
  document.body.appendChild(nav);
  if (next) {
    document.addEventListener('deck-voice-finished', function () {
      setTimeout(function () { location.href = next + '.html#1'; }, 1500);
    });
  }
}());
