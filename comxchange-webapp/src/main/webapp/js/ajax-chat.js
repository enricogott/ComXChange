document.addEventListener("DOMContentLoaded", function () {
    const button = document.getElementById("submitButton");
    button.onclick = sendMessage;

    setupObserver();
    scrollToBottom();
});

function setupObserver() {
    const chatContainer = document.querySelector('.chat-container');

    if (!chatContainer) {
        console.error("Chat container not found.");
        return;
    }

    const observer = new MutationObserver(() => {
        console.log("Mutation observed, scrolling to bottom.");
        scrollToBottom();
    });

    observer.observe(chatContainer, { childList: true, subtree: true });
    console.log("Observer set up.");
}

function getMessages(negotiation_id, currentUser_id, lender_id, borrower_id, borrower_username) {
    console.log("Current User: %d.", currentUser_id);
    console.log("Negotiation: %d.", negotiation_id);

    const url = "http://localhost:8080/rest/chat/" + negotiation_id;
    console.log("Request URL: %s.", url);

    const xhr = new XMLHttpRequest();
    if (!xhr) {
        console.log("Cannot create an XMLHttpRequest instance.");
        alert("Giving up :( Cannot create an XMLHttpRequest instance");
        return false;
    }

    xhr.onreadystatechange = function () {
        let messages = processGETMessages(this);
        console.log(messages);
        printChat(messages, negotiation_id, currentUser_id, lender_id, borrower_id);
    };

    console.log("Performing the HTTP GET request.");
    xhr.open("GET", url, true);
    xhr.send();
    console.log("HTTP GET request sent.");
}

function sendMessage() {
    const user_id = parseInt(document.getElementById("user_id").value);
    const lender_id = parseInt(document.getElementById("lender_id").value);
    const borrower_id = parseInt(document.getElementById("borrower_id").value);
    let sender = borrower_id;
    let receiver = lender_id;
    if (user_id === lender_id) {
        sender = lender_id;
        receiver = borrower_id;
    }
    console.log("Sender: %d.", sender);
    console.log("Borrower: %d.", borrower_id);
    console.log("Lender: %d.", lender_id);
    console.log("User: %d.", user_id);
    console.log("Text message: " + document.getElementById("textMessage").value);

    const messageData = {
        "message": {
            "sender": sender,
            "receiver": receiver,
            "text": document.getElementById("textMessage").value
        }
    };

    const url = "http://localhost:8080/rest/chat/" + lender_id + "/" + borrower_id;
    console.log("Request URL: %s.", url);

    const xhr = new XMLHttpRequest();
    if (!xhr) {
        console.log("Cannot create an XMLHttpRequest instance.");
        alert("Giving up :( Cannot create an XMLHttpRequest instance");
        return false;
    }

    xhr.onreadystatechange = function () {
        let message = processPOSTMessage(this);
        console.log(message.message);
        printMessage(message);
    };

    console.log("Performing the HTTP POST request.");
    xhr.open("POST", url, true);
    xhr.setRequestHeader("Content-Type", "application/json");
    xhr.send(JSON.stringify(messageData));
    document.getElementById("textMessage").value = ""; // Clear the input after sending
    console.log("HTTP POST request sent.");
}

function processGETMessages(xhr) {
    if (xhr.readyState !== XMLHttpRequest.DONE) {
        console.log("Request state: %d. [0 = UNSENT; 1 = OPENED; 2 = HEADERS_RECEIVED; 3 = LOADING]", xhr.readyState);
        return;
    }

    if (xhr.status !== 200) {
        console.log("Request unsuccessful: HTTP status = %d.", xhr.status);
        console.log(xhr.response);
        return;
    }

    return JSON.parse(xhr.responseText);
}

function processPOSTMessage(xhr) {
    if (xhr.readyState !== XMLHttpRequest.DONE) {
        console.log("Request state: %d. [0 = UNSENT; 1 = OPENED; 2 = HEADERS_RECEIVED; 3 = LOADING]", xhr.readyState);
        return;
    }

    if (xhr.status !== 201) {
        console.log("Request unsuccessful: HTTP status = %d.", xhr.status);
        console.log(xhr.response);
        return;
    }

    return JSON.parse(xhr.responseText);
}

function printMessage(message){
    const boxMessages = document.querySelector('.chat-container');

    if (boxMessages) {
        let mexDiv = document.createElement('div');
        let interMexDiv = document.createElement('div');

        mexDiv.classList.add('user-message');
        interMexDiv.classList.add('message')
        boxMessages.appendChild(mexDiv);
        mexDiv.appendChild(interMexDiv);

        const mexContent = document.createElement('p');
        mexContent.classList.add('mex-text');
        mexContent.textContent = message.message.text;
        console.log(mexContent);
        interMexDiv.appendChild(mexContent);

        scrollToBottom();
    } else {
        console.log("Message container not found.");
    }
}

function printChat(messages, negotiation_id, currentUser_id, lender_id, borrower_id){
    // Obtaining values needed to setup the chat form
    let lender_username = document.getElementById("lender_username").value;
    let borrower_username = document.getElementById("borrower_username").value;

    // Setting the parameters in the form "input messages"
    // needed for the POST http request to the database
    let n = document.getElementById("negotiation_id").value = negotiation_id;
    let c = document.getElementById("user_id").value = currentUser_id;
    let b = document.getElementById("borrower_id").value = borrower_id;
    let l = document.getElementById("lender_id").value = lender_id;

    // Setting up the chat form
    let receiver_name = document.querySelector('.user-name');
    const boxMessages = document.querySelector('.chat-container');
    boxMessages.innerHTML="";
    if(currentUser_id === lender_id){
        receiver_name.innerHTML = borrower_username;
        document.getElementById("username").value = borrower_username;
        console.log("borrower: " + borrower_username);
    }else{
        receiver_name.innerHTML = lender_username;
        document.getElementById("username").value = lender_username;
        console.log("lender: " +  lender_username);
    }

    messages["resource-list"].forEach(function (message){
        let mexDiv = document.createElement('div');
        let interMexDiv = document.createElement('div');

        /**
         * Check if the currentUser it's the lender or borrower
         */
        if(currentUser_id === borrower_id){
            /**
             * Check if the borrower it's the sender or receiver
             * In TRUE case, assign class to the div container of the text
             * to print the box message to the RIGHT of the screen
             * In FALSE case, add the class to print the text to the LEFT of the screen
             */
            if(currentUser_id === message.message.sender){
                mexDiv.classList.add('user-message');
                interMexDiv.classList.add('message')
                boxMessages.appendChild(mexDiv);
                mexDiv.appendChild(interMexDiv);
            }else{
                mexDiv.classList.add('other-message');
                interMexDiv.classList.add('message')
                boxMessages.appendChild(mexDiv);
                mexDiv.appendChild(interMexDiv);
            }
        }else{
            if(currentUser_id === message.message.receiver){
                mexDiv.classList.add('other-message');
                interMexDiv.classList.add('message')
                boxMessages.appendChild(mexDiv);
                mexDiv.appendChild(interMexDiv);
            }else{
                mexDiv.classList.add('user-message');
                interMexDiv.classList.add('message')
                boxMessages.appendChild(mexDiv);
                mexDiv.appendChild(interMexDiv);
            }
        }
        const mexContent = document.createElement('p');
        mexContent.classList.add('mex-text');
        mexContent.textContent = message.message.text;
        console.log(mexContent);
        interMexDiv.appendChild(mexContent);
    });
}

function scrollToBottom() {
    const chatContainer = document.querySelector('.chat-container');
    if (chatContainer) {
        chatContainer.scrollTop = chatContainer.scrollHeight;
        if (chatContainer.lastChild) {
            chatContainer.lastChild.scrollIntoView({ behavior: "smooth" });
        }
    } else {
        console.log("Chat container not found.");
    }
}

function resetFunction() {
    let mx = document.getElementById("textMessage");
    if (mx) {
        mx.value = "";
    } else {
        console.log("Text input not found.");
    }
}





