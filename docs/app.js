// ── Tema sistemi (Zümrüt / Gül / Gül Kurusu) ──
var THEME_KEY = "preview_theme";
function applySiteTheme(t) {
  var b = document.body;
  b.classList.toggle("t-gul", t === 1);
  b.classList.toggle("t-gk", t === 2);
  document.querySelectorAll("img[data-gul]").forEach(function (img) {
    if (!img.getAttribute("data-orig")) img.setAttribute("data-orig", img.getAttribute("src"));
    var next = t === 1 ? img.getAttribute("data-gul")
             : t === 2 ? img.getAttribute("data-gk")
             : img.getAttribute("data-orig");
    if (img.getAttribute("src") !== next) img.setAttribute("src", next);
  });
  document.querySelectorAll("[data-theme]").forEach(function (el) {
    var on = +el.getAttribute("data-theme") === t;
    el.classList.toggle("active", on);
    el.classList.toggle("on", on);
  });
  try { localStorage.setItem(THEME_KEY, String(t)); } catch (err) {}
}
document.addEventListener("click", function (e) {
  var btn = e.target.closest("[data-theme]");
  if (btn) applySiteTheme(+btn.getAttribute("data-theme"));
});
try { applySiteTheme(parseInt(localStorage.getItem(THEME_KEY) || "0", 10)); }
catch (err) { applySiteTheme(0); }

// Telefonu tıklayınca büyüt — tek telefonda ekrana odaklan
// ".go-list" öğeleri (eksik zikir kartı) listeyi açar — uygulamadaki gibi
function openPhoneInLightbox(box, card) {
  var phone = card.querySelector(".phone").cloneNode(true);
  box.innerHTML = "";
  box.appendChild(phone);
  box.classList.add("open");
}
document.addEventListener("click", function (e) {
  if (e.target.closest("[data-theme]")) return; // tema seçimi ışık kutusunu açmasın
  var box = document.getElementById("lightbox");
  var goList = e.target.closest(".go-list");
  if (goList && !box.contains(e.target)) {
    var listCard = document.getElementById("list-card");
    if (listCard) { openPhoneInLightbox(box, listCard); return; }
  }
  var goSettings = e.target.closest(".go-settings");
  if (goSettings && !box.contains(e.target)) {
    var settingsCard = document.getElementById("settings-card");
    if (settingsCard) { openPhoneInLightbox(box, settingsCard); return; }
  }
  var card = e.target.closest(".phone-card");
  if (card && !box.contains(e.target)) {
    openPhoneInLightbox(box, card);
  } else if (box.classList.contains("open")) {
    box.classList.remove("open");
    box.innerHTML = "";
  }
});
document.addEventListener("keydown", function (e) {
  if (e.key === "Escape") {
    var box = document.getElementById("lightbox");
    box.classList.remove("open");
    box.innerHTML = "";
  }
});
