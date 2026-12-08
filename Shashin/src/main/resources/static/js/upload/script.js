const placeholder = document.querySelector(".placeholder");
const previewContainer = document.querySelector(".preview-container");
const mainPreview = document.getElementById("mainPreview");
const inputPicture = document.getElementById("fileUpload");
const deleteButton = document.getElementById("deletePreview");
const containerUpload = document.querySelector(".photo-preview");
let currentImgUrl = null;
let imgWidth = null;
let imgHeight = null;
containerUpload.addEventListener("click", (event) => {
  if (event.target.closest("#deletePreview")) return;
  inputPicture.click();
});
inputPicture.addEventListener("change", (event) => {
  const file = event.target.files[0];
  if (!file) return;
  if (!file.type.startsWith("image/")) {
    window.alert("the file you've uploaded is not an image!");
    inputPicture.value = "";
    return;
  }
  placeholder.style.display = "none";
  previewContainer.style.display = "flex";
  currentImgUrl = URL.createObjectURL(file);
  mainPreview.addEventListener("load", () => {
    imgWidth = mainPreview.naturalWidth;
    imgHeight = mainPreview.naturalHeight;
  });
  mainPreview.src = currentImgUrl;
});
deleteButton.addEventListener("click", () => {
  previewContainer.style.display = "none";
  placeholder.style.display = "flex";
  if (currentImgUrl) {
    URL.revokeObjectURL(currentImgUrl);
    currentImgUrl = null;
  }
  inputPicture.value = "";
  mainPreview.src = "";
});
