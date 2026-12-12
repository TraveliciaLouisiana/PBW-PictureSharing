document.querySelectorAll(".photo-option .menu-button").forEach((button) => {
  button.addEventListener("click", (event) => {
    event.stopPropagation();
    const menu = button.nextElementSibling;
    const shouldOpen = menu.style.display !== "block";

    document.querySelectorAll(".photo-option .dropdown-menu").forEach((item) => {
      item.style.display = "none";
    });

    menu.style.display = shouldOpen ? "block" : "none";
  });
});

document.addEventListener("click", (event) => {
  if (!event.target.closest(".photo-option")) {
    document.querySelectorAll(".photo-option .dropdown-menu").forEach((menu) => {
      menu.style.display = "none";
    });
  }
});
