// Telefonu tıklayınca büyüt — tek telefonda ekrana odaklan
// ".go-list" öğeleri (eksik zikir kartı) listeyi açar — uygulamadaki gibi
function openPhoneInLightbox(box, card) {
  var phone = card.querySelector(".phone").cloneNode(true);
  box.innerHTML = "";
  box.appendChild(phone);
  box.classList.add("open");
}
document.addEventListener("click", function (e) {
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
