document.addEventListener("DOMContentLoaded", () => {
  const menuTab = document.querySelectorAll("a.menuTab");
  const currPath = window.location.pathname;
  menuTab.forEach((link) => {
    const linkRef = new URL(link.href).pathname;
    if (linkRef === currPath) {
      link.classList.add("active");
    }
  });
  const uploadOverlay = document.querySelector(".upload-overlay");
  const openUploadForm = document.getElementById("openUpload");
  if (uploadOverlay.dataset.open === "true") {
    uploadOverlay.style.display = "flex";
  }
  openUploadForm.addEventListener("click", () => {
    uploadOverlay.style.display = "flex";
  });
  const buttonClose = document.getElementById("closeForm");
  buttonClose.addEventListener("click", () => {
    uploadOverlay.style.display = "none";
  });
});
