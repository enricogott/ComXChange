
/** Snippet of code necessary to activate Bootstrap's tooltips */
var tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]')
var tooltipList = [...tooltipTriggerList].map(tooltipTriggerEl => new bootstrap.Tooltip(tooltipTriggerEl))

document.addEventListener("DOMContentLoaded", function () {
    const modifyButton = document.getElementById("modifyButton");
    const removeButton = document.getElementById("removeButton");

    modifyButton.onclick = enableEdit;
    removeButton.onclick = rmvImage;

    setupObserver();
    scrollToBottom();
});

function rmvImage(){
    document.getElementById("rmv_id").value = "1";
    document.getElementById("removeButton").style.display = "none";
    document.getElementById("img-profile").style.filter = "brightness(30%)";
}

function enableEdit() {
    var inputs = document.querySelectorAll('.editable');
    inputs.forEach(function(input) {
        input.removeAttribute('disabled');
        if(input.type!=="file"){
            input.style.display='block';
        }
    });
    document.getElementById('applyButton').style.display = 'inline';
    document.getElementById('removeButton').style.display = 'inline';
    document.getElementById('modifyButton').style.display = 'none';
    document.getElementById('password').value = '';
    document.getElementById('img-profile').classList.add("dark-hover");
}

function disableEdit() {
    var inputs = document.querySelectorAll('.editable');
    inputs.forEach(function(input) {
        input.setAttribute('disabled', 'true');
    });
    document.getElementById('applyButton').style.display = 'none';
    document.getElementById('modifyButton').style.display = 'inline';
}

function setRating(containerId, value) {
    if (value < 0 || value > 5) {
        console.log("setRating invalid value containerId=" + containerId + " value=" + value);
        return;
    }
    let theContainer = document.getElementById(containerId);
    theContainer.innerHTML = "";

    for (let i = 0; i < 5; i++) {
        // https://stackoverflow.com/a/53974062
        let theSVG = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        theSVG.setAttribute("width", "100");
        theSVG.setAttribute("viewBox", "0 0 576 512");

        let thePath = document.createElementNS("http://www.w3.org/2000/svg", "path");
        thePath.setAttribute("d", "M259.3 17.8L194 150.2 47.9 171.5c-26.2 3.8-36.7 36.1-17.7 54.6l105.7 103-25 145.5c-4.5 26.3 23.2 46 46.4 33.7L288 439.6l130.7 68.7c23.2 12.2 50.9-7.4 46.4-33.7l-25-145.5 105.7-103c19-18.5 8.5-50.8-17.7-54.6L382 150.2 316.7 17.8c-11.7-23.6-45.6-23.9-57.4 0z");
        theSVG.appendChild(thePath);
        theContainer.appendChild(theSVG);

    }

    let theCover = document.createElement("div");
    theCover.classList.add("star-cover");

    let percent = 100 - Math.floor(value / 5 * 100)
    theCover.style.width = percent + "%"
    theContainer.appendChild(theCover);

}

document.addEventListener("DOMContentLoaded", ()=>{
    if(document.getElementById("borrower_reputation_input")){
        if(parseFloat(document.getElementById("borrower_reputation_input").value) >= 0){
            setRating("borrower_reputation_container", parseFloat(document.getElementById("borrower_reputation_input").value));
        }else{
            setRating("borrower_reputation_container", 0);
        }
    }
    if(document.getElementById("lender_reputation_input")){
        if(parseFloat(document.getElementById("lender_reputation_input").value) >= 0){
            setRating("lender_reputation_container", parseFloat(document.getElementById("lender_reputation_input").value));
        }else{
            setRating("lender_reputation_container", 0);
        }
    }
});

function update_image(){
    let f = document.getElementById("photo").files;
    if(f.length > 0){
        let reader = new FileReader();
        reader.readAsDataURL(f[0]);
        reader.onloadend = function () {
            document.getElementById("img-profile").src=reader.result;
        };
    }
}

document.getElementById("photo").addEventListener("change", update_image);
document.getElementById("photo").addEventListener("change", update_image);

