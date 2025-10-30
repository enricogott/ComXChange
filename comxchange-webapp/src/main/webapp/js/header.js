/**
 * This JavaScript file is used to implement all the functionalities needed for the header. In particular, there is:
* - Activation of tooltips
* - Custom dropdown menu behaviour */

/** Snippet of code necessary to activate Bootstrap's tooltips */
var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
    return new bootstrap.Tooltip(tooltipTriggerEl)
});

/** Snippet of code to go back to the previous page */
$(".hBack").on("click", function(e){
    e.preventDefault();
    window.history.back();
});

/** Snippet of code to go back to the next page visited (if possible)*/
$(".hForward").on("click", function(e){
    e.preventDefault();
    window.history.forward();
});


