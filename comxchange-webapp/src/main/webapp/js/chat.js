/*
    JQUERY PER CHAT POPUP
*/
$(document).ready(function() {
    // Show the popup when the toggle button is clicked -> in requests-received page
    $('.chat-button').click(function() {
        $('.popup-chat').show("normal"); // Toggles the popup visibility with a fade effect
        const div = $('<div ></div>', {id : "overlay"});
        $(".popup-chat").before(div);
        $('#overlay').show("fast");
    });

    // Hide the popup when the close button is clicked
    $('#close-popup').click(function() {
        $('.popup-chat').hide("normal"); // Hides the popup with a fade out effect
        $('#overlay').hide("fast");
        $("#overlay").remove();
    });
    //for button in in-progress page
    $('.linkChat').click(function() {
        $('.popup-chat').show("normal"); // Toggles the popup visibility with a fade effect
        const div = $('<div ></div>', {id : "overlay"});
        $(".popup-chat").before(div);
        $('#overlay').show("fast");
    });

});