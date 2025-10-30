function showSuccessMessage(message,mex) {

    var successDiv = document.createElement('div');
    successDiv.className = 'alert alert-success alert-dismissible fade show';
    successDiv.role = 'alert';

    var strongText = document.createElement('strong');
    strongText.innerText = 'Success! ';
    var messageText = document.createTextNode(message);

    var closeButton = document.createElement('button');
    closeButton.type = 'button';
    closeButton.className = 'btn-close';
    closeButton.setAttribute('data-dismiss', 'alert');
    closeButton.setAttribute('aria-label', 'Close');
    closeButton.id = "succButton1";

    var closeIcon = document.createElement('span');
    closeIcon.setAttribute('aria-hidden', 'true');

    closeButton.appendChild(closeIcon);

    // Assembla il div del messaggio
    successDiv.appendChild(strongText);
    successDiv.appendChild(messageText);
    successDiv.appendChild(closeButton);

    mex.appendChild(successDiv);

    setTimeout(function () {
        console.log("username");
        document.getElementById("succButton1")?.click();
    }, 5000); // Adjust the timeout as needed
}

function showErrorMessage(message, mex) {

    var errorDiv = document.createElement('div');
    errorDiv.className = 'alert alert-danger alert-dismissible fade show';
    errorDiv.role = 'alert';


    var strongText = document.createElement('strong');
    strongText.innerText = 'Error! ';
    var messageText = document.createTextNode(message);

    var closeButton = document.createElement('button');
    closeButton.type = 'button';
    closeButton.className = 'close';
    closeButton.setAttribute('data-dismiss', 'alert');
    closeButton.setAttribute('aria-label', 'Close');
    closeButton.id = 'failButton1';

    var closeIcon = document.createElement('span');
    closeIcon.setAttribute('aria-hidden', 'true');
    closeIcon.innerHTML = '&times;';

    closeButton.appendChild(closeIcon);

    errorDiv.appendChild(strongText);
    errorDiv.appendChild(messageText);
    errorDiv.appendChild(closeButton);

    mex.appendChild(errorDiv);

    setTimeout(function() {console.log("username");
        document.getElementById("failButton1")?.click();
    }, 5000); // Adjust the timeout as needed
}

document.addEventListener('DOMContentLoaded', (event) => {
    console.log('Document fully loaded and parsed');

    // Set a timeout to run after 5 seconds (5000 milliseconds)
    setTimeout(() => {
        console.log("timeout added");
        document.getElementById("succButton")?.click();
    }, 5000); // Adjust the timeout as needed

    // Set a timeout to run after 5 seconds (5000 milliseconds)
    setTimeout(() => {
        console.log("timeout added");
        document.getElementById("failButton")?.click();
    }, 5000); // Adjust the timeout as needed
});