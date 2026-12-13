const carousel = document.querySelector(".carousel-container");
const carouselItems = [...carousel.querySelectorAll(".carousel-item")];
let currentIdx = 0;
function carouselAnimate() {
  carouselItems.forEach((card, index) => {
    card.classList.remove("active", "prev", "next");
    const position =
      (index - currentIdx + carouselItems.length) % carouselItems.length;
    if (position === 0) card.classList.add("active");
    else if (position === 1) card.classList.add("next");
    else if (position === carouselItems.length - 1) card.classList.add("prev");
  });
}
carouselAnimate();
setInterval(() => {
  currentIdx = (currentIdx + 1) % carouselItems.length;
  carouselAnimate();
}, 3000);
