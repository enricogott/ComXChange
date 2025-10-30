/*
    JQUERY PER CHAT POPUP
*/
$(document).ready(function() {
    // Show the popup when the toggle button is clicked
    $('.linkChat').click(function() {
        $('.popup').show("normal"); // Toggles the popup visibility with a fade effect
        $('#overlay').show("fast");
    });

    // Hide the popup when the close button is clicked
    $('#close-popup').click(function() {
        $('.popup').hide("normal"); // Hides the popup with a fade out effect
        $('#overlay').hide("fast");
    });
});