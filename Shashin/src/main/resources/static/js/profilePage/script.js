const myPhotos = document.getElementById("my-photos");
const savedPhotos = document.getElementById("saved-photos");

const myContent = document.getElementById("my-content");
const savedContent = document.getElementById("saved-content");


myPhotos.addEventListener("click", (event) =>{
    myPhotos.classList.add("active");
    savedPhotos.classList.remove("active");

    myContent.hidden = false;
    savedContent.hidden = true;
});

savedPhotos.addEventListener("click", (event) =>{
    myPhotos.classList.remove("active");
    savedPhotos.classList.add("active");

    myContent.hidden = true;
    savedContent.hidden = false;
});

const popup = document.getElementById("popup");
const editButton = document.getElementById("edit-profile");
const closeButton = document.getElementById("close_button");

editButton.addEventListener("click", (event) =>{
    popup.style.display = "flex"
});

closeButton.addEventListener("click", (event) =>{
    popup.style.display = "none"
});

const menuButtons = document.querySelectorAll(".menu-button");

menuButtons.forEach(button => {

    button.addEventListener("click", function() {

        const menu = button.nextElementSibling;

        if (menu.style.display === "block") {
            menu.style.display = "none";
        } else {
            menu.style.display = "block";
        }

    });

});