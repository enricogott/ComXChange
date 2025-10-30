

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

document.addEventListener("DOMContentLoaded", ()=>{console.log("adding event listener")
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

