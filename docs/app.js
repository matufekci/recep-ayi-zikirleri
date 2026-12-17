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
      // Klavye kullanımı: yeni ekranın birincil öğesine odaklan
      var f = id === "sc-count" ? document.getElementById("ct-tap") : focusList(sc)[0];
      if (f && f.focus) { try { f.focus({ preventScroll: true }); } catch (err) { f.focus(); } }
    }
  }
  function go() {
    var done = false;
    try { done = localStorage.getItem("welcome_done") === "1"; } catch (e) {}
    show(done ? "sc-home" : "sc-welcome");
  }

  /* ─────────── Sayaç durumu ─────────── */
  var NAMES = [
    "YA RAHMAN", "YA RAHİM", "YA SELAM", "YA MÜMİN", "YA CEBBAR", "YA MÜTEKEBBİR",
    "YA BARİ", "YA KAHHAR", "YA FETTAH", "YA KABID", "YA HAFID", "YA BASİR",
    "YA GAFUR", "YA ALİYY", "YA CELİL", "YA BAİS", "YA HAKK", "YA METİN",
    "YA HAMİD", "YA ZAHİR", "YA BERR", "YA RAUF", "YA MALİKÜL MÜLK", "YA MUKSİT",
    "YA GANİYY", "YA MUĞNİ", "YA NAFİ", "YA HADİ", "YA BEDİ", "YA VARİS"
  ];
  var TARGET = 1000;
  var count = 0, undo = [];
  try { count = Math.min(TARGET, +(localStorage.getItem("demo_count") || 0)); } catch (e) {}

  function save() { try { localStorage.setItem("demo_count", count); } catch (e) {} }

  function render() {
    $("#ct-num").textContent = count;
    $("#ct-kalan").textContent = "KALAN " + (TARGET - count);
    $("#ct-ring").style.setProperty("--p", (count / TARGET) * 100);
    $("#home-ring").textContent = count + " / " + TARGET;
    var fsN = $("#fs-num"); if (fsN) fsN.textContent = count;
    var fsK = $("#fs-kalan"); if (fsK) fsK.textContent = "KALAN " + (TARGET - count);
    var fsR = $("#fs-ring"); if (fsR) fsR.style.setProperty("--p", (count / TARGET) * 100);
    $("#home-stat-total").textContent = count;
    var done = count >= TARGET ? 1 : 0;
    $("#home-stat-days").textContent = done + " / 30";
    buildList();
  }

  function bump(n) {
    if (count >= TARGET) return;
    undo.push(count);
    count = Math.min(TARGET, count + n);
    save(); render();
    if (count >= TARGET) setTimeout(function () { show("sc-finish"); }, 450);
  }

  /* ─────────── Liste (30 gün, gerçek program) ─────────── */
  function buildList() {
    var wrap = $("#list-rows");
    if (!wrap) return;
    var done = count >= TARGET;
    var html = "";
    NAMES.forEach(function (nm, i) {
      var day = i + 1;
      var cls, num, prog = "", chip;
      if (day === 1) {
        if (done) { cls = "done"; num = "&#10003;"; chip = '<span class="chip done">&#10003; Tamamlandı</span>'; }
        else {
          cls = "today"; num = "1";
          prog = count > 0
            ? '<i class="prog">Çekilen ' + count + " • Kalan " + (TARGET - count) + "</i>"
            : '<i class="prog muted">Başlanmadı</i>';
          chip = '<span class="chip today">&#9654; Bugün</span>';
        }
      } else {
        cls = ""; num = day;
        prog = '<i class="prog muted">Başlanmadı</i>';
        chip = '<span class="chip pending">Bekliyor</span>';
      }
      html += '<div class="row ' + cls + '" data-nav="sc-home">' +
        '<span class="num">' + num + '</span>' +
        '<span class="txt"><small>1000 Defa</small><b>' + nm + "</b>" + prog + "</span>" +
        '<span class="rowend">' + chip + "</span></div>";
    });
    wrap.innerHTML = html;
    $("#ls-days").textContent = (done ? 1 : 0) + " / 30";
    $("#ls-total").textContent = count;
    $("#ls-miss").textContent = "0";
    focusify();
  }

  /* Klavye odağı için: elemanların odaklanabilir olmasını sağla */
  function focusify() {
    $$('[data-nav],[data-act],[data-n],[data-theme],[data-toggle],.wt-pill,.wt-sw,#w-go,#ct-tap').forEach(function (el) {
      if (el.tagName !== "BUTTON" && el.tagName !== "A") {
        el.tabIndex = 0;
        if (!el.hasAttribute("role")) el.setAttribute("role", "button");
      }
    });
  }

  /* ─────────── Onay kutusu ─────────── */
  var askCb = null;
  function ask(title, msg, cb) {
    $("#ask-title").textContent = title;
    $("#ask-msg").textContent = msg;
    $("#ask").classList.add("on");
    askCb = cb;
    var noBtn = $("#ask .no"); if (noBtn) noBtn.focus();
  }
  function askHide() {
    $("#ask").classList.remove("on"); askCb = null;
    var t = $("#ct-tap"); if (t && $("#sc-count").classList.contains("active")) t.focus();
  }

  /* ─────────── Olaylar (delege) ─────────── */
  document.addEventListener("click", function (e) {
    var el;

    // Tema seçimi (karşılama satırları + ayar çipleri)
    el = e.target.closest("[data-theme]");
    if (el) { applySiteTheme(+el.getAttribute("data-theme")); return; }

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
    else if (act === "undo") { if (undo.length) { count = undo.pop(); save(); render(); } }
    else if (act === "reset") {
      ask("Sıfırlansın mı?", "Bu zikrin ilerlemesi sıfırlanacak.", function () {
        undo.push(count); count = 0; save(); render();
      });
    }
    else if (act === "finish-ask") {
      ask("Zikir tamamlandı mı?", "İlerleme1000 olarak işaretlenecek.", function () {
        undo.push(count); count = TARGET; save(); render(); show("sc-finish");
      });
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
  });

  /* ─────────── Klavye kontrolü ─────────── */
  function focusList(root) {
    if (!root) return [];
    return $$("button, [tabindex=\"0\"]", root).filter(function (el) {
      return el.offsetWidth > 0 || el.offsetHeight > 0;
    });
  }

  document.addEventListener("keydown", function (e) {
    if (e.ctrlKey || e.altKey || e.metaKey) return;
    var askOpen = $("#ask").classList.contains("on");
    var scr = $("#app > .screen.active");
    var scrId = scr ? scr.id : "";
    var onCount = scrId === "sc-count";
    var focusOn = onCount && document.body.classList.contains("focus-on");
    var ae = document.activeElement;

    // ESC: diyalog → odak modu → ekrandan çıkış
    if (e.key === "Escape") {
      e.preventDefault();
      if (askOpen) { askHide(); return; }
      if (focusOn) { document.body.classList.remove("focus-on"); return; }
      if (onCount || scrId === "sc-list" || scrId === "sc-settings" || scrId === "sc-confirm") { show("sc-home"); return; }
      return;
    }

    if (askOpen) {
      if (e.key === " " || e.code === "Space") { e.preventDefault(); return; }
      if (e.key === "Enter") {
        e.preventDefault();
        (ae && ae.closest && ae.closest("#ask") ? ae : $("#ask .no")).click();
        return;
      }
      if (e.key.indexOf("Arrow") === 0) {
        e.preventDefault();
        var alist = focusList($("#ask"));
        if (!alist.length) return;
        var ai = alist.indexOf(ae);
        var ad = (e.key === "ArrowDown" || e.key === "ArrowRight") ? 1 : -1;
        var an = ai === -1 ? (ad === 1 ? 0 : alist.length - 1)
                           : (ai + ad + alist.length) % alist.length;
        alist[an].focus();
      }
      return;
    }

    // Sayaç ekranı kısayolları (normal + odak modu)
    if (onCount) {
      if (e.key === " " || e.code === "Space") { e.preventDefault(); bump(1); return; }
      if (e.key === "1") { bump(33); return; }
      if (e.key === "2") { bump(100); return; }
      if (e.key === "3") { bump(500); return; }
      if (e.key === "z" || e.key === "Z") { if (undo.length) { count = undo.pop(); save(); render(); } return; }
      if (e.key === "o" || e.key === "O") {
        if (focusOn) { document.body.classList.remove("focus-on"); }
        else {
          document.body.classList.add("focus-on");
          if (ae && ae !== document.body && ae.closest && ae.closest(".c-body")) ae.blur();
        }
        return;
      }
      if (e.key === "Enter" && ae && ae !== document.body && ae.hasAttribute && ae.hasAttribute("tabindex")) {
        ae.click(); e.preventDefault(); return;
      }
      // Enter + native BUTTON → tarayıcıya doğal tıklama
      if (e.key.indexOf("Arrow") === 0) { /* aşağıdaki ortak bloğa düşer */ }
      else return;
    }

    // Odaklanmış olmayan div'ler: Enter/Boşluk çalıştır (sayma dışı ekranlar)
    if ((e.key === "Enter" || e.key === " " || e.code === "Space") && !onCount &&
        ae && ae !== document.body && ae.hasAttribute && ae.hasAttribute("tabindex")) {
      ae.click(); e.preventDefault(); return;
    }

    // Ok tuşları ile gezinme
    if (e.key.indexOf("Arrow") === 0) {
      var list = focusList(scr);
      if (!list.length) return;
      e.preventDefault();
      var i = list.indexOf(ae);
      var dir = (e.key === "ArrowDown" || e.key === "ArrowRight") ? 1 : -1;
      var next = i === -1 ? (dir === 1 ? 0 : list.length - 1)
                          : (i + dir + list.length) % list.length;
      list[next].focus();
    }
  });

  /* ─────────── Açılış akışı (uygulamadaki gibi) ─────────── */
  show("sc-splash");
  setTimeout(go, 1400);

  render();
  focusify();
})();
