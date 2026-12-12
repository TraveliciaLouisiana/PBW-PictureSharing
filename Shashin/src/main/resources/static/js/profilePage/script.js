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

const openCreateCollection = document.getElementById("openCreateCollection");
const profileCreateContainer = document.getElementById(
  "profileCreateContainer",
);
const closeProfileCreate = document.getElementById("closeProfileCreate");

openCreateCollection.addEventListener("click", () => {
  profileCreateContainer.style.display = "flex";
});

closeProfileCreate.addEventListener("click", () => {
  profileCreateContainer.style.display = "none";
});

const popup = document.getElementById("popup");
const editButton = document.getElementById("edit-profile");
const closeButton = document.getElementById("close_button");

editButton.addEventListener("click", () => {
  popup.style.display = "flex";
});

closeButton.addEventListener("click", () => {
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
const closeEditPopUp = document.getElementById("closePopup");
closeEditPopUp.addEventListener("click", () => {
  popup.style.display = "none";
});
