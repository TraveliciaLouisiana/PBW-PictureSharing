// carousel container
const carousel = document.querySelector(".carousel-container");
// carousel items
const carouselItems = [...carousel.querySelectorAll(".carousel-item")];
// idx untuk posisi pergantian
let currentIdx = 0;
// fungsi animasi carouse;
function carouselAnimate() {
  carouselItems.forEach((card, index) => {
    // setiap carousel items remove class active, prev ataupun next
    card.classList.remove("active", "prev", "next");
    // posisi gambar sekarang berdasarkan index loop % banyak gambar
    const position =
      (index - currentIdx + carouselItems.length) % carouselItems.length;
    // jika posisi 0 maka card active (tengah)
    if (position === 0) card.classList.add("active");
    // jika posisi 1 maka card selanjutnya (kanan)
    else if (position === 1) card.classList.add("next");
    // jika posisi = panjang carousel maka card selanjutnya (kiri)
    else if (position === carouselItems.length - 1) card.classList.add("prev");
  });
}
// animasi awal
carouselAnimate();
// interval animasi 3 detik
setInterval(() => {
  currentIdx = (currentIdx + 1) % carouselItems.length;
  carouselAnimate();
}, 3000);
