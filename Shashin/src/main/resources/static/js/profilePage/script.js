const myPhotos = document.getElementById("my-photos");
const savedPhotos = document.getElementById("saved-photos");

const myContent = document.getElementById("my-content");
const savedContent = document.getElementById("saved-content");

//detail photo
const detailOverlay = document.querySelector(".picture-overlay");
const detailImg = document.querySelector("#detailImg");
const detailTitle = document.querySelector("#detailTitle");
const detailDesc = document.querySelector("#detailDesc");
const uploader = document.querySelector("#user");
const backButton = document.querySelector("#backButton");
document.querySelectorAll(".myPhoto").forEach((image) => {
  image.addEventListener("click", async () => {
    const idImage = image.dataset.photoId;
    const response = await fetch(`/profile/photo/${idImage}`);
    if (!response.ok) {
      console.error("gagal mengambil data foto pribadi");
      return;
    }
    const photo = await response.json();
    detailImg.src = `/uploads/${photo.url}`;
    detailTitle.textContent = photo.title;
    detailDesc.textContent = photo.description;
    uploader.textContent = photo.pengguna;
    const tagList = document.getElementById("detailTags");
    tagList.replaceChildren();
    (photo.tags ?? []).forEach((tagName) => {
      const tagChip = document.createElement("span");
      tagChip.className = "tag-chip";
      tagChip.textContent = tagName;
      tagList.append(tagChip);
    });
    detailOverlay.classList.add("active");
  });
});
backButton.addEventListener("click", () => {
  detailOverlay.classList.remove("active");
});
// tab logic
myPhotos.addEventListener("click", (event) => {
  event.preventDefault();
  myPhotos.classList.add("active");
  savedPhotos.classList.remove("active");

  myContent.hidden = false;
  savedContent.hidden = true;
});

savedPhotos.addEventListener("click", (event) => {
  event.preventDefault();
  myPhotos.classList.remove("active");
  savedPhotos.classList.add("active");

  myContent.hidden = true;
  savedContent.hidden = false;
});

const popup = document.getElementById("popup");
const editButton = document.getElementById("edit-profile");
const closeButton = document.getElementById("close_button");

editButton.addEventListener("click", (event) => {
  popup.style.display = "flex";
});

closeButton.addEventListener("click", (event) => {
  popup.style.display = "none";
});

const menuButtons = document.querySelectorAll(".menu-button");

menuButtons.forEach((button) => {
  button.addEventListener("click", function () {
    const menu = button.nextElementSibling;

    if (menu.style.display === "block") {
      menu.style.display = "none";
    } else {
      menu.style.display = "block";
    }
  });
});
const accountEditTab = document.getElementById("accountEdit");
const profileEditTab = document.getElementById("profileEdit");
const profileDetail = document.querySelector(".profile_details");
const accountDetail = document.querySelector(".account_details");
accountEditTab.addEventListener("click", () => {
  profileDetail.style.display = "none";
  accountDetail.style.display = "flex";
});
profileEditTab.addEventListener("click", () => {
  profileDetail.style.display = "flex";
  accountDetail.style.display = "none";
});
const closeEditPopUp = document
  .getElementById("closePopup")
  .addEventListener("click", () => {
    popup.style.display = "none";
  });
