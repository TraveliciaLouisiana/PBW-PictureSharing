document.addEventListener("DOMContentLoaded", () => {
  // menu tab
  const menuTab = document.querySelectorAll("a.menuTab");
  // ambil pathname window sekarang
  const currPath = window.location.pathname;
  // ubah style menu tab sekarang berdasarkan pathname yang aktif
  menuTab.forEach((link) => {
    const linkRef = new URL(link.href).pathname;
    if (linkRef === currPath) {
      link.classList.add("active");
    }
  });
  // upload form
  const uploadOverlay = document.querySelector(".upload-overlay");
  // tombol upload
  const openUploadForm = document.getElementById("openUpload");
  // jika tombol upload ditekan maka ubah upload overlay jadi flex
  openUploadForm.addEventListener("click", () => {
    uploadOverlay.style.display = "flex";
  });
  // jika atribut dataset upload form true maka upload form flex
  if (uploadOverlay.dataset.open === "true") {
    uploadOverlay.style.display = "flex";
  }
  //  jika close button form upload ditekan maka display none
  const buttonClose = document.getElementById("closeForm");
  buttonClose.addEventListener("click", () => {
    uploadOverlay.style.display = "none";
  });
  // tag picker
  // option container
  const optionContainer = document.querySelector(".option-container");
  // tag option trigger
  const tagTrigger = document.querySelector(".selectedTag");
  // jika tag trigger ditekan maka tampilkan option tag container
  tagTrigger.addEventListener("click", () => {
    optionContainer.classList.add("active");
  });
  // detail popover
  const detailOverlay = document.querySelector(".picture-overlay");
  //  detail img tag
  const detailImg = document.querySelector("#detailImg");
  //  detail img title
  const detailTitle = document.querySelector("#detailTitle");
  //  detail img desc
  const detailDesc = document.querySelector("#detailDesc");
  //  detail img user
  const uploader = document.querySelector("#user");
  //  back button detail popover
  const backButton = document.querySelector("#backButton");
  //  save indicator
  const saveButton = document.getElementById("saveButton");
  // label save indicator
  const saveButtonLabel = saveButton.querySelector("span");
  // input picture id untuk save ke collection
  const collectionPictureInputs = document.querySelectorAll(
    ".collection-picture-id",
  );
  // report button
  const reportButton = document.querySelector(".report");
  // report overlay
  const reportOverlay = document.querySelector(".report-overlay");
  // report form option
  const reportForm = document.getElementById("reportForm");
  // input picture id untuk report
  const reportPictureId = document.getElementById("reportPictureId");
  // input description report
  const reportDescription = document.getElementById("reportDescription");
  let selectedPictureId = null;
  // jika report button ditekan buka overlay option
  reportButton.addEventListener("click", (event) => {
    event.stopPropagation();
    reportOverlay.style.display =
      reportOverlay.style.display === "flex" ? "none" : "flex";
  });

  // untuk tiap input category input yang terpilih simpan nilai descriptionnya
  reportForm.querySelectorAll('input[name="category"]').forEach((option) => {
    option.addEventListener("change", () => {
      reportDescription.value = option.dataset.description;
    });
  });
  // simpan report berupa picture id, dan description report
  reportForm.addEventListener("submit", (event) => {
    if (!selectedPictureId) {
      event.preventDefault();
      return;
    }
    reportPictureId.value = selectedPictureId;
    const selectedReason = reportForm.querySelector(
      'input[name="category"]:checked',
    );
    reportDescription.value = selectedReason?.dataset.description ?? "";
  });
  //
  document.querySelectorAll(".explore-photo").forEach((image) => {
    image.addEventListener("click", async () => {
      const id = image.dataset.photoId;
      selectedPictureId = id;
      // tambahkan value id picture ke report input
      reportPictureId.value = id;
      reportForm.reset();
      reportDescription.value = "";
      reportOverlay.style.display = "none";
      // tambahkan value id picture ke collection input
      collectionPictureInputs.forEach((input) => {
        input.value = id;
      });
      // ubah save button
      saveButtonLabel.textContent = "Save";
      saveButton.classList.remove("is-saved");
      // fetch detail gambar
      const response = await fetch(`/explore/photo/${id}`);
      if (!response.ok) {
        console.error("gagal mengambil data foto");
        return;
      }
      // ambil img url dari service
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
        // fetch status save collection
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
