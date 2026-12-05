/* ছোট ছোট সুবিধা: পাসওয়ার্ড দেখা, পাসওয়ার্ডের জোর, ছবির প্রিভিউ, কমিশন হিসাব */
document.addEventListener('DOMContentLoaded', function () {
  // পাসওয়ার্ড দেখান/লুকান
  document.querySelectorAll('.pw button').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var input = btn.parentElement.querySelector('input');
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.textContent = show ? btn.dataset.hide : btn.dataset.show;
    });
  });

  // পাসওয়ার্ডের জোর
  var pw = document.getElementById('password');
  var bar = document.querySelector('.strength i');
  if (pw && bar && pw.autocomplete === 'new-password') {
    pw.addEventListener('input', function () {
      var v = pw.value, score = 0;
      if (v.length >= 6) score++;
      if (v.length >= 10) score++;
      if (/[A-Za-z]/.test(v) && /\d/.test(v)) score++;
      if (/[^A-Za-z0-9]/.test(v)) score++;
      bar.style.width = (score * 25) + '%';
      bar.style.background = score <= 1 ? '#c2412d' : score === 2 ? '#e0a100' : '#2f8a52';
    });
  }

  // ছবি বাছলে প্রিভিউ (৫ MB-র বেশি হলে আগেই জানিয়ে দেয়)
  var file = document.getElementById('image');
  var prev = document.getElementById('imgPreview');
  if (file && prev) {
    file.addEventListener('change', function () {
      var f = file.files[0];
      if (!f) { prev.hidden = true; return; }
      if (f.size > 5 * 1024 * 1024) {
        alert(file.dataset.toobig);
        file.value = '';
        prev.hidden = true;
        return;
      }
      prev.src = URL.createObjectURL(f);
      prev.hidden = false;
    });
  }

  // বিজ্ঞাপন ফর্মে "আপনি কত পাবেন" হিসাব
  var calc = document.getElementById('calc');
  var q = document.getElementById('quantity');
  var p = document.getElementById('price');
  if (calc && q && p) {
    var rate = parseFloat(calc.dataset.rate) || 0;
    var update = function () {
      var total = (parseFloat(q.value) || 0) * (parseFloat(p.value) || 0);
      var fee = total * rate / 100;
      calc.textContent = calc.dataset.label + ' ৳' + Math.round(total - fee) +
        '  (' + calc.dataset.total + ' ৳' + Math.round(total) + ', ' + calc.dataset.fee + ' ৳' + Math.round(fee) + ')';
    };
    q.addEventListener('input', update);
    p.addEventListener('input', update);
    update();
  }
});
