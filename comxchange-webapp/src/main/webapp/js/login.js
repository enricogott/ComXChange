/*
    JQUERY PER LOGIN/SIGNUP POPUP
*/
$(document).ready(function() {
    // Show the popup when the toggle button is clicked
    $('#open-popup').click(function() {
        $('.popup').show("normal"); // Toggles the popup visibility with a fade effect
        $('#overlay').show("fast");
    });

    // Hide the popup when the close button is clicked
    $('#close-popup').click(function() {
        $('.popup').hide("normal"); // Hides the popup with a fade out effect
        $('#overlay').hide("fast");
    });

    $('#login').click(function() {
        $('#login').css({
            "color": "darkorange",
            "font-size": "1.25rem"
        });
        $('#signup').css({
            "color": "gray",
            "font-size": "1rem"
        });

        $('.login-form').slideDown("normal");
        $('.signup-form').slideUp("normal");
        $('.popup').animate({
            height: 370
        }, 300, function() {
            // Animation complete.
        });
    });

    $('#signup').click(function() {
        $('#login').css({
            "color": "gray",
            "font-size": "1rem"
        });
        $('#signup').css({
            "color": "darkorange",
            "font-size": "1.25rem"
        });

        $('.login-form').slideUp("normal");
        $('.signup-form').slideDown("normal");
        $('.popup').animate({
            height: 650
        }, 300, function (){
            // Animation complete.
        });
    });
});