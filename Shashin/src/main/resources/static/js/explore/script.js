document.addEventListener("DOMContentLoaded", () => {
  const menuTab = document.querySelectorAll(".menuTab");
  const currPath = window.location.pathname;
  menuTab.forEach((link) => {
    const linkRef = new URL(link.href).pathname;
    if (linkRef === currPath) {
      link.classList.add("active");
    }
  });
});
