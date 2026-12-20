(function () {
  "use strict";
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };

  /* ─────────── Tema ─────────── */
  function applySiteTheme(t) {
    if (t === 1) t = 0; // Gül teması kaldırıldı
    document.body.classList.toggle("t-gk", t === 2);
    $$("img[data-gk]").forEach(function (img) {
      var orig = img.getAttribute("data-orig") || img.getAttribute("src");
      img.setAttribute("data-orig", orig);
      var next = t === 2 ? img.getAttribute("data-gk") : orig;
      if (img.getAttribute("src") !== next) img.setAttribute("src", next);
    });
    $$("[data-theme]").forEach(function (el) {
      var on = +el.getAttribute("data-theme") === t;
      el.classList.toggle("active", on);
      el.classList.toggle("on", on);
    });
    try { localStorage.setItem("preview_theme", t); } catch (e) {}
    window.__theme = t;
  }
  var theme = 0;
  try { theme = +(localStorage.getItem("preview_theme") || 0); } catch (e) {}
  applySiteTheme(theme);

  /* ─────────── Navigasyon ─────────── */
  function show(id) {
    if (id !== "sc-count") document.body.classList.remove("focus-on");
    $$("#app > .screen").forEach(function (s) { s.classList.toggle("active", s.id === id); });
    var sc = document.getElementById(id);
    if (sc) {
      var c = sc.querySelector(".content");
      if (c) c.scrollTop = 0;
    }
  }
  function go() {
    var done = false;
    try { done = localStorage.getItem("welcome_done") === "1"; } catch (e) {}
    show(done ? "sc-home" : "sc-welcome");
  }

  /* ─────────── Gün modeli (uygulamadaki gibi) ─────────── */
  var NAMES = [
    "YA RAHMAN", "YA RAHİM", "YA SELAM", "YA MÜMİN", "YA CEBBAR", "YA MÜTEKEBBİR",
    "YA BARİ", "YA KAHHAR", "YA FETTAH", "YA KABID", "YA HAFID", "YA BASİR",
    "YA GAFUR", "YA ALİYY", "YA CELİL", "YA BAİS", "YA HAKK", "YA METİN",
    "YA HAMİD", "YA ZAHİR", "YA BERR", "YA RAUF", "YA MALİKÜL MÜLK", "YA MUKSİT",
    "YA GANİYY", "YA MUĞNİ", "YA NAFİ", "YA HADİ", "YA BEDİ", "YA VARİS"
  ];
  var TARGET = 1000, MONTH = 30;
  var TODAY = 5;              // "5 Recep" — bugünün program günü
  var selected = TODAY;       // açılan/çalışılan gün (uygulamadaki selectedDay)
  var days = {};              // gün -> sayı
  var undo = [];
  var bulkSnap = null;

  try {
    var raw = localStorage.getItem("demo_days");
    if (raw) days = JSON.parse(raw) || {};
    else {
      var legacy = +(localStorage.getItem("demo_count") || 0);
      if (legacy > 0) days = { 1: Math.min(TARGET, legacy) };
    }
  } catch (e) {}

  function dayCount(d) { return Math.min(TARGET, +(days[d] || 0)); }
  function save() { try { localStorage.setItem("demo_days", JSON.stringify(days)); } catch (e) {} }
  var LOW_TR = { "İ": "i", "I": "ı", "Ğ": "ğ", "Ğ": "ğ", "Ü": "ü", "Ş": "ş", "Ö": "ö", "Ç": "ç" };
  function titleCase(s) {
    var low = "";
    for (var i = 0; i < s.length; i++) {
      var ch = s.charAt(i);
      low += (ch in LOW_TR) ? LOW_TR[ch] : ch.toLowerCase();
    }
    return low.split(" ").map(function (w) { return w ? w.charAt(0).toUpperCase() + w.slice(1) : w; }).join(" ");
  }

  // Verilen günden SONRA, gerçek bugün (dahil) kadar olan ilk eksik gün — zincir kuralı
  function nextAfter(d) {
    var end = Math.min(MONTH, TODAY);
    for (var x = d + 1; x <= end; x++) if (dayCount(x) < TARGET) return x;
    return null;
  }
  // Seçili günden önceki eksik gün sayısı (ana sayfa eksik kartı)
  function missedPrev() {
    var n = 0;
    for (var x = 1; x < selected; x++) if (dayCount(x) < TARGET) n++;
    return n;
  }
  function completedDays() {
    var n = 0;
    for (var x = 1; x <= MONTH; x++) if (dayCount(x) >= TARGET) n++;
    return n;
  }
  function totalZikir() {
    var s = 0;
    for (var k in days) s += dayCount(+k);
    return s;
  }
  function isFinished() { return dayCount(29) >= TARGET && dayCount(30) >= TARGET; }

  function render() {
    var c = dayCount(selected);
    var name = titleCase(NAMES[selected - 1] || NAMES[0]);

    // Sayaç ekranı
    $("#ct-num").textContent = c;
    $("#ct-kalan").textContent = "KALAN " + (TARGET - c);
    $("#ct-ring").style.setProperty("--p", (c / TARGET) * 100);
    $("#ct-day").textContent = selected + ". GÜN";
    $("#ct-name").textContent = name;
    var fsN = $("#fs-num"); if (fsN) fsN.textContent = c;
    var fsK = $("#fs-kalan"); if (fsK) fsK.textContent = "KALAN " + (TARGET - c);
    var fsR = $("#fs-ring"); if (fsR) fsR.style.setProperty("--p", (c / TARGET) * 100);
    var fsNm = $("#fs-name"); if (fsNm) fsNm.textContent = name;

    // SONRAKİ ZİKİR: sayac1000 ve ileride eksik varsa (bugünü aşmaz)
    var nb = $("#ct-next");
    if (nb) nb.hidden = !(c >= TARGET && nextAfter(selected) != null);

    // Ana sayfa
    $("#home-ring").textContent = c + " / " + TARGET;
    $("#home-name").textContent = name;
    $("#home-day").textContent = "Gün " + selected + " / " + MONTH;
    $("#home-stat-total").textContent = totalZikir();
    $("#home-stat-days").textContent = completedDays() + " / " + MONTH;
    var miss = missedPrev();
    $("#home-miss").textContent = miss + " zikir kaydı tamamlanmayı bekliyor";
    var pill = $("#bulk-pill");
    if (pill) pill.hidden = miss <= 0;

    buildList();
  }

  function bump(n) {
    var c = dayCount(selected);
    if (c >= TARGET) return;
    undo.push(c);
    days[selected] = Math.min(TARGET, c + n);
    save(); render();
  }

  /* ─────────── Liste (30 gün, gerçek program) ─────────── */
  function buildList() {
    var wrap = $("#list-rows");
    if (!wrap) return;
    var html = "";
    for (var i = 0; i < MONTH; i++) {
      var day = i + 1, nm = NAMES[i], cnt = dayCount(day);
      var cls, num, prog, chip;
      if (cnt >= TARGET) {
        cls = "done"; num = "&#10003;"; prog = "";
        chip = '<span class="chip done">&#10003; Tamamlandı</span>';
      } else if (day === selected) {
        cls = "today"; num = day;
        prog = cnt > 0
          ? '<i class="prog">Çekilen ' + cnt + " • Kalan " + (TARGET - cnt) + "</i>"
          : '<i class="prog muted">Başlanmadı</i>';
        chip = '<span class="chip today">&#9654; Bugün</span>';
      } else {
        cls = ""; num = day;
        prog = cnt > 0
          ? '<i class="prog">Çekilen ' + cnt + " • Kalan " + (TARGET - cnt) + "</i>"
          : '<i class="prog muted">Başlanmadı</i>';
        chip = '<span class="chip pending">Bekliyor</span>';
      }
      html += '<div class="row ' + cls + '" data-day="' + day + '">' +
        '<span class="num">' + num + '</span>' +
        '<span class="txt"><small>1000 Defa</small><b>' + nm + "</b>" + prog + "</span>" +
        '<span class="rowend">' + chip + "</span></div>";
    }
    wrap.innerHTML = html;
    $("#ls-days").textContent = completedDays() + " / " + MONTH;
    $("#ls-total").textContent = totalZikir();
    $("#ls-miss").textContent = missedPrev();
  }

  /* ─────────── Onay kutusu ─────────── */
  var askCb = null;
  function ask(title, msg, cb, yesLabel, noLabel) {
    $("#ask-title").textContent = title;
    $("#ask-msg").textContent = msg;
    $("#ask .yes").textContent = yesLabel || "Tamam";
    $("#ask .no").textContent = noLabel || "Vazgeç";
    $("#ask").classList.add("on");
    askCb = cb;
  }
  function askHide() { $("#ask").classList.remove("on"); askCb = null; }

  /* ─────────── Olaylar (delege) ─────────── */
  document.addEventListener("click", function (e) {
    var el;

    // Tema seçimi (karşılama satırları + ayar çipleri)
    el = e.target.closest("[data-theme]");
    if (el) { applySiteTheme(+el.getAttribute("data-theme")); return; }

    // Liste satırı → o günü seç, ana sayfaya dön (uygulamadaki onSelect)
    el = e.target.closest("[data-day]");
    if (el) {
      selected = Math.max(1, Math.min(MONTH, +el.getAttribute("data-day")));
      undo = [];
      render();
      show("sc-home");
      return;
    }

    el = e.target.closest("[data-act]");
    if (el) {
      var act = el.getAttribute("data-act");

      if (act === "start") { show("sc-confirm"); }
      else if (act === "focus-on") {
        document.body.classList.add("focus-on");
        var ae0 = document.activeElement;
        if (ae0 && ae0 !== document.body && ae0.closest && ae0.closest(".c-body")) ae0.blur();
      }
      else if (act === "focus-off") {
        document.body.classList.remove("focus-on");
        var tt0 = $("#ct-tap"); if (tt0) tt0.focus();
      }
      else if (act === "c-ok") { undo = []; show("sc-count"); render(); }
      else if (act === "undo") {
        if (undo.length) { days[selected] = undo.pop(); save(); render(); }
      }
      else if (act === "reset") {
        ask("Sıfırlansın mı?", "Bu zikrin ilerlemesi sıfırlanacak.", function () {
          undo.push(dayCount(selected));
          days[selected] = 0; save(); render();
        });
      }
      else if (act === "finish-ask") {
        // v1.0.9 zinciri: tamamla → bitiş yoksa sonraki eksik zikre geç
        ask("Zikir tamamlandı mı?", "İlerleme1000 olarak işaretlenecek.", function () {
          undo.push(dayCount(selected));
          days[selected] = TARGET; save();
          if (isFinished()) { render(); show("sc-finish"); }
          else {
            var n = nextAfter(selected);
            if (n != null) { selected = n; undo = []; render(); }  // zincir devam
            else { render(); show("sc-home"); }
          }
        });
      }
      else if (act === "next") {
        var n2 = nextAfter(selected);
        if (n2 != null) { selected = n2; undo = []; render(); }
      }
      else if (act === "bulk-ask") {
        var targets = [];
        for (var x = 1; x < selected; x++) if (dayCount(x) < TARGET) targets.push(x);
        if (!targets.length) return;
        ask("Önceki günler tamamlansın mı?",
          "Eksik " + targets.length + " kayıt (gününüzden önceki günler)1000 olarak tamamlanacak. İstediğinizde geri alabilirsiniz.",
          function () {
            bulkSnap = {};
            targets.forEach(function (d) { bulkSnap[d] = dayCount(d); days[d] = TARGET; });
            save(); render();
            ask("Tamamlandı ✓", targets.length + " eksik kayıt1000 olarak işaretlendi.", function () {
              if (bulkSnap) for (var d in bulkSnap) days[d] = bulkSnap[d];
              bulkSnap = null; save(); render();
            }, "GERİ AL", "KAPAT");
          }, "TAMAMLA", "VAZGEÇ");
      }
      else if (act === "ask-no") { askHide(); }
      else if (act === "ask-yes") { var cb = askCb; askHide(); if (cb) cb(); }
      else return;
      return;
    }

    // Sayaç butonları (data-act olmayanlar)
    el = e.target.closest("[data-n]");
    if (el) { bump(+el.getAttribute("data-n")); return; }
    el = e.target.closest("#ct-tap");
    if (el) { bump(1); return; }

    // Ekran gezinmesi
    el = e.target.closest("[data-nav]");
    if (el) { show(el.getAttribute("data-nav")); return; }

    // Karşılama: ay uzunluğu + hatırlatma anahtarı
    el = e.target.closest(".wt-pill");
    if (el) { $$(".wt-pill").forEach(function (p) { p.classList.remove("on"); }); el.classList.add("on"); return; }
    el = e.target.closest(".wt-sw");
    if (el) { el.classList.toggle("on"); return; }
    el = e.target.closest("#w-go");
    if (el) { try { localStorage.setItem("welcome_done", "1"); } catch (err) {} show("sc-home"); return; }

    // Ayarlar anahtarları
    el = e.target.closest("[data-toggle]");
    if (el) { el.classList.toggle("on"); return; }


  });

  /* ─────────── Açılış akışı (uygulamadaki gibi) ─────────── */
  show("sc-splash");
  setTimeout(go, 1400);

  render();
})();
