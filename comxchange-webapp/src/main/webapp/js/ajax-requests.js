// Add an event listener to the delete buttons,
// to invoke the function making the AJAX call
document.addEventListener("DOMContentLoaded", function() {
    // Select all buttons whose id's start with "deleteButton_"
    const buttons = document.querySelectorAll('button[id^="deleteButton_"]');

    // Cycle over all buttons and add the corresponding event listener
    buttons.forEach(button => {
        const requestId = button.id.split("_")[1];

        //button.addEventListener("click", deleteRequest.bind(button));
        button.onclick=()=>{deleteRequest(requestId)};

    });
});
console.log("Event listener added to deleteButton.")



// Add an event listener to the delivery ack buttons,
// to invoke the function making the AJAX call
document.addEventListener("DOMContentLoaded", function() {
    // Select all buttons whose id's start with "delivery_ack_"
    const buttons = document.querySelectorAll('button[id^="delivery_ack_"]');

// Cycle over all buttons and add the corresponding event listener
    buttons.forEach(button => {
        const status = button.id.split("_")[2];
        const requestId = button.id.split("_")[3];

        //button.addEventListener("click", deleteRequest.bind(button));
        button.onclick=()=>{deliveryAckRequest(requestId, status)};

    });
});
console.log("Event listener added to delivery_ack button")

function deleteRequest(neg_id) {

    // get the value of the neg_id from the form field
    //const neg_id = document.getElementById("request_id").value;
    const user_id = document.getElementById("id_"+neg_id).value;

    console.log("Salary threshold: %d.", neg_id);

    const url = "http://localhost:8080/rest/negotiation/sent/" + user_id + "/" + neg_id;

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
        processDeleteRequest(this);
    };

    // perform the request
    console.log("Performing the HTTP DELETE request.");

    xhr.open("DELETE", url, true);
    xhr.send();

    console.log("HTTP DELETE request sent.");
}

function deliveryAckRequest(neg_id,status) {

    // get the value of the neg_id from the form field
    //const neg_id = document.getElementById("request_id").value;
    console.log("Negotiation id: %d.", neg_id);
    const user_id = document.getElementById("id_"+neg_id).value;



    const url = "http://localhost:8080/rest/negotiation/sent/" + user_id + "/" + neg_id + "/" + status;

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
        processDeliveryAckRequest(this, neg_id, status);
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
function processDeleteRequest(xhr, neg_id) {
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

    const deletedRequest = JSON.parse(xhr.responseText.toString());

    // Remove the row corresponding to the deleted request

    const tableBody = document.querySelector(".row");
    const cards = tableBody.querySelectorAll('.col-md-6'); // Select all the cards
    const buttons = document.querySelectorAll('button[id^="deleteButton_"]');

    // Itera su tutti i bottoni e aggiungi l'event listener
    for (let i = 0; i < cards.length; i++) {
        const card = cards[i];
        //const requestId = parseInt(this.value);
        const requestId = buttons[i].id.split("_")[1];
        let message= true;
        console.log(requestId)
        console.log(Object.keys(deletedRequest)[0])
        if (requestId === Object.keys(deletedRequest)[0]) {
            tableBody.removeChild(card); // Remove the row from the table
            const mex= document.querySelector(".info-mex-container");
            showSuccessMessage("Request successfully deleted", mex);
            message=false;
            break; // Exit the loop once the row is removed
        }
    }

}




/**
* Processes the HTTP response and writes the results back to the HTML page.
*
* @param xhr the XMLHttpRequest object performing the request.
*/
function processDeliveryAckRequest(xhr, neg_id, status) {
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
    const tableBody = document.querySelector(".row");
    const cards = tableBody.querySelectorAll('.card'); // Select all the cards
    //const buttons = document.querySelectorAll('button[id^="delivery_ack_"]');

    for (let i = 0; i < cards.length; i++) {
        const card = cards[i];
        //const requestId = parseInt(this.value);
        const buttons = cards[i].querySelectorAll('button[id^="delivery_ack_"]');
        for (let j = 0; j < buttons.length; j++) {
            const requestId = buttons[j].id.split("_")[3];
            console.log(buttons[j]);
            console.log(requestId);
            console.log(status);
            console.log(Object.keys(updatedRequest)[0]);
            const buttonStatus=buttons[j].id.split("_")[2];
            if ((requestId === Object.keys(updatedRequest)[0])&& (status===buttonStatus)) {
                if (status==="false"){
                    console.log("delivery ack is false");
                    const par=card.parentNode;
                    par.removeChild(card); // Remove the row from the table
                    break; // Exit the loop once the row is removed
                }else {//We only need to update the row, without removing it
                    console.log("delivery ack is true");
                    const td = cards[i].getElementsByClassName("deliveryAck").item(0);
                    td.innerHTML = '';
                    const h3 = document.createElement('h3');
                    h3.textContent = 'YES';
                    td.appendChild(h3);
                }


            }

        }
    }


}

