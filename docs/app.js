// Telefonu tıklayınca büyüt — tek telefonda ekrana odaklan
document.addEventListener("click", function (e) {
  var card = e.target.closest(".phone-card");
  var box = document.getElementById("lightbox");
  if (card && !box.contains(e.target)) {
    var phone = card.querySelector(".phone").cloneNode(true);
    box.innerHTML = "";
    box.appendChild(phone);
    box.classList.add("open");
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
