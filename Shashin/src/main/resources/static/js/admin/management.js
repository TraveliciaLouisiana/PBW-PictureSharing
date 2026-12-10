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

const editPopup = document.getElementById("edit-popup");
if (editPopup) {
    const editId = document.getElementById("edit-id");
    const editUsername = document.getElementById("edit-username");
    const editEmail = document.getElementById("edit-email");
    let selectedButton;

    document.querySelectorAll(".edit-button").forEach(button => {
        button.addEventListener("click", () => {
            selectedButton = button;
            editId.value = button.dataset.id;
            editUsername.value = button.dataset.username;
            editEmail.value = button.dataset.email;

            editPopup.style.display = "flex";
            editUsername.focus();
        });
    });

    function closeEditPopup() {
        editPopup.style.display = "none";
        selectedButton.focus();
    }

    document.getElementById("cancel-edit").addEventListener("click", closeEditPopup);

    editPopup.addEventListener("keydown", event => {
        if (event.key === "Escape") closeEditPopup();
    });
}
