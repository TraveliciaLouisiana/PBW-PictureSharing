document.addEventListener("DOMContentLoaded", () => {
  const menuTab = document.querySelectorAll("a.menuTab");
  const currPath = window.location.pathname;
  menuTab.forEach((link) => {
    const linkRef = new URL(link.href).pathname;
    if (linkRef === currPath) {
      link.classList.add("active");
    }
  });
  // upload form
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
  // tag picker
  const optionContainer = document.querySelector(".option-container");
  const tagTrigger = document.querySelector(".selectedTag");
  tagTrigger.addEventListener("click", () => {
    optionContainer.classList.add("active");
  });

  // detail popover
  const detailOverlay = document.querySelector(".picture-overlay");
  const detailImg = document.querySelector("#detailImg");
  const detailTitle = document.querySelector("#detailTitle");
  const detailDesc = document.querySelector("#detailDesc");
  const uploader = document.querySelector("#user");
  const backButton = document.querySelector("#backButton");
  const saveButton = document.getElementById("saveButton");
  const saveButtonLabel = saveButton.querySelector("span");
  const collectionPictureInputs = document.querySelectorAll(
    ".collection-picture-id",
  );
  const reportButton = document.querySelector(".report");
  const reportOverlay = document.querySelector(".report-overlay");
  const reportForm = document.getElementById("reportForm");
  const reportPictureId = document.getElementById("reportPictureId");
  const reportDescription = document.getElementById("reportDescription");
  let selectedPictureId = null;

  reportButton.addEventListener("click", (event) => {
    event.stopPropagation();
    reportOverlay.style.display =
      reportOverlay.style.display === "flex" ? "none" : "flex";
  });

  reportForm.querySelectorAll('input[name="category"]').forEach((option) => {
    option.addEventListener("change", () => {
      reportDescription.value = option.dataset.description;
    });
  });

  reportForm.addEventListener("submit", (event) => {
    if (!selectedPictureId) {
      event.preventDefault();
      return;
    }
    reportPictureId.value = selectedPictureId;
    const selectedReason = reportForm.querySelector('input[name="category"]:checked');
    reportDescription.value = selectedReason?.dataset.description ?? "";
  });

  document.querySelectorAll(".explore-photo").forEach((image) => {
    image.addEventListener("click", async () => {
      const id = image.dataset.photoId;
      selectedPictureId = id;
      reportPictureId.value = id;
      reportForm.reset();
      reportDescription.value = "";
      reportOverlay.style.display = "none";
      collectionPictureInputs.forEach((input) => {
        input.value = id;
      });
      saveButtonLabel.textContent = "Save";
      saveButton.classList.remove("is-saved");
      const response = await fetch(`/explore/photo/${id}`);
      if (!response.ok) {
        console.error("gagal mengambil data foto");
        return;
      }
      const photo = await response.json();
      detailImg.src = `/uploads/${photo.url}`;
      detailTitle.textContent = photo.title;
      detailDesc.textContent = photo.description;
      uploader.textContent = photo.pengguna;
      const tagList = document.getElementById("tag");
      tagList.replaceChildren();
      (photo.tags ?? []).forEach((tagName) => {
        const tagChip = document.createElement("span");
        tagChip.className = "tag-chip";
        tagChip.textContent = tagName;
        tagList.append(tagChip);
      });
      try {
        const savedResponse = await fetch(`/api/collections/status/${id}`);
        if (savedResponse.ok) {
          const isSaved = await savedResponse.json();
          saveButtonLabel.textContent = isSaved ? "Saved" : "Save";
          saveButton.classList.toggle("is-saved", isSaved);
        }
      } catch (error) {
        console.error("Gagal memeriksa status simpan foto", error);
      }
      detailOverlay.classList.add("active");
    });
  });
  backButton.addEventListener("click", () => {
    detailOverlay.classList.remove("active");
  });
  // tag filter
  const quickFilter = document.querySelector(".quick-filter");

  quickFilter.addEventListener("click", (event) => {
    const button = event.target.closest("button[data-tag-id]");
    if (!button) return;

    const tagId = button.dataset.tagId;
    const url = new URL(window.location.href);

    if (tagId) {
      url.searchParams.set("tagId", tagId);
    } else {
      url.searchParams.delete("tagId");
    }

    window.location.href = url.toString();
  });

  // description search
  const searchInput = document.getElementById("search");
  searchInput.addEventListener("keydown", (event) => {
    if (event.key !== "Enter") return;

    event.preventDefault();
    const query = searchInput.value.trim();
    const url = new URL(window.location.href);

    if (query) {
      url.searchParams.set("query", query);
    } else {
      url.searchParams.delete("query");
    }

    window.location.href = url.toString();
  });

  // collection selection
  const collectionBtn = document.getElementById("collectionButton");
  const collectionOverlay = document.querySelector(".collection-overlay");
  collectionBtn.addEventListener("click", () => {
    collectionOverlay.style.display = "flex";
  });
  const photoIdToReopen = new URLSearchParams(window.location.search).get(
    "photoId",
  );
  if (photoIdToReopen) {
    const photoToReopen = [...document.querySelectorAll(".explore-photo")].find(
      (image) => image.dataset.photoId === photoIdToReopen,
    );
    photoToReopen?.click();
  }
  // create collections
  const createTrigger = document.querySelector(".createFolder");
  const createCollection = document.querySelector(".createContainer");
  const closeFormCreate = document.getElementById("closeCreate");
  closeFormCreate.addEventListener("click", () => {
    createCollection.style.display = "none";
  });
  createTrigger.addEventListener("click", () => {
    createCollection.style.display = "flex";
  });
});
