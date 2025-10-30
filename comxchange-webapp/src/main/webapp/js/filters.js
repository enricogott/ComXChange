/** Snippet of code to open dropdown menus with customized approach, used for filters in the search page */
$(document).ready(function () {
    // Custom dropdown behavior
    $('.custom-dropdown .dropdown-toggle').on('click', function (e) {
        e.preventDefault();
        var $menu = $(this).next('.dropdown-menu-filters');
        var $openMenus = $('.custom-dropdown .dropdown-menu-filters.show').not($menu);

        // Slide up any open dropdowns in custom-dropdown
        $openMenus.removeClass('show').slideUp();

        // Toggle the clicked dropdown
        if ($menu.hasClass('show')) {
            $menu.removeClass('show').slideUp();
        } else {
            $menu.addClass('show').slideDown();
        }
    });

    /** Close custom dropdown if clicking outside */
    $(document).on('click', function (e) {
        if (!$(e.target).closest('.custom-dropdown').length) {
            $('.custom-dropdown .dropdown-menu-filters.show').removeClass('show').slideUp();
        }
    });
});

document.addEventListener('DOMContentLoaded', (event) => {
    console.log("checking dom to be loaded");
    const checkButtons = document.querySelectorAll('input[name="wearCheckbox"]');

    checkButtons.forEach((but) => {
        console.log("cycling over options");
        but.addEventListener('change', function() {
            handleCheckChange("data-wear-state"); // Call your function to handle the change
        });
    });
});

document.addEventListener('DOMContentLoaded', (event) => {
    console.log("checking dom to be loaded");
    const checkButtons = document.querySelectorAll('input[name="categoryCheckbox"]');

    checkButtons.forEach((but) => {
        console.log("cycling over options");
        but.addEventListener('change', function() {
            handleCheckChange("data-category"); // Call your function to handle the change
        });
    });
});

function handleCheckChange(attr) {
    console.log("Handling change for checkboxes");
    const searchContainer = document.getElementById("search-container");
    const cards = searchContainer.getElementsByClassName("search-card-container");
    let selectedValues;
    if(attr ==="data-wear-state"){
        selectedValues = Array.from(document.querySelectorAll('input[name="wearCheckbox"]:checked')).map(checkbox => checkbox.value.toLowerCase());
    }
    if(attr ==="data-category"){
        selectedValues = Array.from(document.querySelectorAll('input[name="categoryCheckbox"]:checked')).map(checkbox => checkbox.value.toLowerCase());
    }


    if (selectedValues.length === 0) {
        // if no checkbox is selected, display all results
        for (let i = 0; i < cards.length; i++) {
            cards[i].style.display = "block";
        }
    } else {
        //otherwise filter results
        for (let i = 0; i < cards.length; i++) {
            const card = cards[i];
            const param = card.getAttribute(attr).toLowerCase();
            console.log(selectedValues)
            if (selectedValues.includes(param)) {
                card.style.display = "block";
            } else {
                card.style.display = "none";
            }
        }
    }
}

