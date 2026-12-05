/* চ্যাট: নতুন বার্তা প্রতি ৪ সেকেন্ডে আনে; পাঠানোর সময় পেজ রিলোড হয় না */
(function () {
  var box = document.getElementById('msgs');
  var form = document.getElementById('chatForm');
  if (!box || !form) return;
  var ta = form.querySelector('textarea');

  function render(list) {
    var nearBottom = box.scrollHeight - box.scrollTop - box.clientHeight < 90;
    box.replaceChildren();
    list.forEach(function (m) {
      var d = document.createElement('div');
      d.className = 'bubble ' + (m.mine ? 'mine' : 'theirs');
      var p = document.createElement('p');
      p.textContent = m.body;           // textContent: বার্তায় HTML থাকলেও চলবে না
      var t = document.createElement('small');
      t.textContent = m.time;
      d.appendChild(p);
      d.appendChild(t);
      box.appendChild(d);
    });
    if (nearBottom) box.scrollTop = box.scrollHeight;
  }

  function load() {
    return fetch(box.dataset.url, { headers: { 'Accept': 'application/json' } })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (list) { if (list) render(list); })
      .catch(function () { });
  }

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    if (!ta.value.trim()) return;
    var body = new URLSearchParams(new FormData(form));   // _csrf টোকেনসহ
    ta.value = '';
    fetch(form.action, { method: 'POST', body: body })
      .then(function () { return load(); })
      .then(function () { box.scrollTop = box.scrollHeight; });
  });

  ta.addEventListener('keydown', function (e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      form.requestSubmit();
    }
  });

  box.scrollTop = box.scrollHeight;
  setInterval(load, 4000);
})();
