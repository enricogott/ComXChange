// Add an event listener to the reject and accept button
document.addEventListener("DOMContentLoaded", function() {
    const reply_buttons = document.querySelectorAll('button[id^="reply_"]');
    const comic_delivery_buttons = document.querySelectorAll('button[id^="comicDelivery_"]');
    const exchange_completed_buttons = document.querySelectorAll('button[id^="exchangeCompleted_"]');

    // Cycle over all buttons and add the corresponding event listener
    reply_buttons.forEach(button => {
        console.log(button);
        const requestId = button.id.split("_")[1];
        button.setAttribute("data-bs-toggle", "modal");
        button.setAttribute("data-bs-target", `#modal_${requestId}`);
        console.log("set attribute for the modal");
    });

    // Cycle over all comic delivery buttons and add the corresponding event listener
    comic_delivery_buttons.forEach(button => {
        console.log(button);
        const status = button.id.split("_")[1];
        const requestId = button.id.split("_")[2];
        //Add an event listener to the comicDelivery button
        button.addEventListener('click', function() {
            comicDeliveryRequest(requestId, status);
        });
        console.log("Event listener added to comicDelivery button");
    });

    // Add an event listener to all exchangeCompleted buttons
    exchange_completed_buttons.forEach(button => {
        console.log(button);
        const status = button.id.split("_")[1];
        const requestId = button.id.split("_")[2];
        //Add an event listener to the exchangeCompleted button

        button.addEventListener('click', function() {
            exchangeCompletedRequest(requestId, status);
        });
        console.log("Event listener added to exchangeCompleted button");
    });



    function comicDeliveryRequest(neg_id,status) {
        // get the value of the neg_id from the form field
        console.log("id_"+neg_id)
        const user_id = document.getElementById("user_delivery_"+neg_id).value;
        console.log("id_"+user_id)

        const url = "http://localhost:8080/rest/negotiation/received/" + user_id + "/" + neg_id + "/setDelivery/" + status;

        console.log("Request URL: %s.", url)

        // the XMLHttpRequest object
        const xhr = new XMLHttpRequest();

        if (!xhr) {
            console.log("Cannot create an XMLHttpRequest instance.")

            alert("Giving up :( Cannot create an XMLHttpRequest instance");
            return false;
        }

        // set up the call back for handling the request
        xhr.onreadystatechange = function () {
            processComicDeliveryRequest(this, neg_id, status);
        };

        // perform the request
        console.log("Performing the HTTP PUT request.");

        xhr.open("PUT", url, true);
        xhr.setRequestHeader("Content-Type", "application/json"); // Set content type to JSON

        xhr.send();

        console.log("HTTP PUT request sent.");
    }

    function exchangeCompletedRequest(neg_id,status) {
        // get the value of the neg_id from the form field
        console.log("Negotiation id: %d.", neg_id);
        const user_id = document.getElementById("user_completed_"+neg_id).value;
        const url = "http://localhost:8080/rest/negotiation/received/" + user_id + "/" + neg_id + "/finalStatus/" + status;

        console.log("Request URL: %s.", url)

        // the XMLHttpRequest object
        const xhr = new XMLHttpRequest();

        if (!xhr) {
            console.log("Cannot create an XMLHttpRequest instance.")

            alert("Giving up :( Cannot create an XMLHttpRequest instance");
            return false;
        }

        // set up the call back for handling the request
        xhr.onreadystatechange = function () {
            processExchangeCompletedRequest(this, neg_id, status);
        };

        // perform the request
        console.log("Performing the HTTP PUT request.");

        xhr.open("PUT", url, true);
        xhr.setRequestHeader("Content-Type", "application/json"); // Set content type to JSON

        xhr.send();

        console.log("HTTP PUT request sent.");
    }


    /**
     * Processes the HTTP response and writes the results back to the HTML page.
     *
     * @param xhr the XMLHttpRequest object performing the request.
     */
    function processComicDeliveryRequest(xhr, neg_id, status) {
        if (xhr.readyState !== XMLHttpRequest.DONE) {
            console.log("Request state: %d. [0 = UNSENT; 1 = OPENED; 2 = HEADERS_RECEIVED; 3 = LOADING]",
                xhr.readyState);
            return;
        }

        if (xhr.status !== 200) {
            console.log("Request unsuccessful: HTTP status = %d.", xhr.status);
            console.log(xhr.response);
            return;
        }

        const updatedRequest = JSON.parse(xhr.responseText.toString());
        const card = document.getElementById("card_"+neg_id);// Select the card
        const buttons = document.querySelectorAll('button[id^="comicDelivery_"]');
        const paragraph = document.getElementById("mex_"+neg_id);
        for (let i = 0; i < buttons.length; i++) {
            const requestId = buttons[i].id.split("_")[2];
            if (requestId === Object.keys(updatedRequest)[0]) {
                if (status==="false"){
                    card.remove(); // Remove the row from the table
                    break; // Exit the loop once the row is removed
                }else{//We only need to show a paragraph
                    //we want to remove the button already pressed
                    paragraph.textContent = 'Waiting for confirmation of comic\'s delivery...';
                    buttons[i].remove();
                }

            }
        }
    }


    /**
     * Processes the HTTP response and writes the results back to the HTML page.
     *
     * @param xhr the XMLHttpRequest object performing the request.
     */
    function processExchangeCompletedRequest(xhr, neg_id, status) {
        if (xhr.readyState !== XMLHttpRequest.DONE) {
            console.log("Request state: %d. [0 = UNSENT; 1 = OPENED; 2 = HEADERS_RECEIVED; 3 = LOADING]",
                xhr.readyState);
            return;
        }

        if (xhr.status !== 200) {
            console.log("Request unsuccessful: HTTP status = %d.", xhr.status);
            console.log(xhr.response);
            return;
        }

        const updatedRequest = JSON.parse(xhr.responseText.toString());
        const card = document.getElementById("card_"+neg_id);// Select the card
        const buttons = document.querySelectorAll('button[id^="exchangeCompleted_"]');
        const paragraph = document.getElementById("mex_"+neg_id);
        for (let i = 0; i < buttons.length; i++) {
            const requestId = buttons[i].id.split("_")[2];
            if (requestId === Object.keys(updatedRequest)[0]) {
                card.remove(); // Remove the row from the table

            }
        }
    }
});


