const deletePopup = document.getElementById("delete-popup");
const deleteButtons = document.querySelectorAll(".delete-button");
const cancelDelete = document.getElementById("cancel-delete");

const deleteName = document.getElementById("delete-name");
const deleteId = document.getElementById("delete-id");

deleteButtons.forEach(button => {

    button.addEventListener("click", () => {

        deleteName.textContent = button.dataset.name;
        deleteId.value = button.dataset.id;

        deletePopup.style.display = "flex";

    });

});

cancelDelete.addEventListener("click", () => {

    deletePopup.style.display = "none";

});

const addPopup = document.getElementById("add-popup");
const addTag = document.getElementById("add-tag");
const cancelAdd = document.getElementById("cancel-add");

if (addTag) {

    addTag.addEventListener("click", () => {

        addPopup.style.display = "flex";

    });

    cancelAdd.addEventListener("click", () => {

        addPopup.style.display = "none";

    });

}

