/* Toggle between showing and hiding the dropdown content */
function userToggleDropdown() {
    var dropdown = document.getElementById("user-myDropdown");
    dropdown.classList.toggle("user-show");
}

/* Close the dropdown menu if the user clicks outside of it */
window.onclick = function(event) {
    if (!event.target.matches('.user-dropbtn')) {
        var dropdowns = document.getElementsByClassName("user-dropdown-content");
        for (var i = 0; i < dropdowns.length; i++) {
            var openDropdown = dropdowns[i];
            if (openDropdown.classList.contains('user-show')) {
                openDropdown.classList.remove('user-show');
            }
        }
    }
}