const deletePopup = document.getElementById("delete-picture-popup");
const removePopup = document.getElementById("remove-report-popup");

function showPopup(popup, button) {
    popup.querySelector("form").action = button.getAttribute("data-action");
    popup.querySelector(".popup-image").src = button.getAttribute("data-image");
    popup.querySelector(".popup-description").innerText = button.getAttribute("data-description");
    popup.querySelector(".popup-category").innerText = button.getAttribute("data-category");
    popup.querySelector(".popup-reporter").innerText = button.getAttribute("data-reporter");
    popup.style.display = "flex";
}

const deleteButtons = document.getElementsByClassName("delete-picture-button");
for (let i = 0; i < deleteButtons.length; i++) {
    deleteButtons[i].addEventListener("click", function () {
        showPopup(deletePopup, deleteButtons[i]);
    });
}

const removeButtons = document.getElementsByClassName("remove-report-button");
for (let i = 0; i < removeButtons.length; i++) {
    removeButtons[i].addEventListener("click", function () {
        showPopup(removePopup, removeButtons[i]);
    });
}

document.getElementById("cancel-delete-picture").addEventListener("click", function () {
    deletePopup.style.display = "none";
});
document.getElementById("cancel-remove-report").addEventListener("click", function () {
    removePopup.style.display = "none";
});