document.addEventListener("DOMContentLoaded", function() {
    const send_buttons = document.querySelectorAll('button[id^="send_"]');

    // Cycle over all buttons and add the corresponding event listener
    // when you want to send a request, a modal is opened
    send_buttons.forEach(button => {
        console.log(button);
        const comicId = button.id.split(("_"))[1];
        console.log(comicId)
        button.setAttribute("data-bs-toggle", "modal");
        button.setAttribute("data-bs-target", `#modal_${comicId}`);
        console.log("set attribute for the modal");
    });
});