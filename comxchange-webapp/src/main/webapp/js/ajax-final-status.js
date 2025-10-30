document.addEventListener("DOMContentLoaded", prepareContent)
function prepareContent() {

    const lender_buttons = document.querySelectorAll('button[id^="reviewLender_btn_"]');
    const comic_buttons = document.querySelectorAll('button[id^="reviewComic_btn_"]');

    lender_buttons.forEach(button => {
        const requestId = button.id.split("_")[2];
        const userId = button.id.split("_")[3];
        console.log("user id in prepare content = " + userId);

        // Create  elements that must be shown in the data-content of the popover

        //FOR THE LENDER'S REVIEW
        const div = document.createElement("div");
        const popoverContent = document.createElement("div");
        //put the empty stars that must be shown to set the score of the lender
        let st_arr = [];
        const divStars = document.createElement("div");
        ["1", "2", "3", "4", "5"].forEach(value => {
            const star = document.createElement("i");
            star.className = "fa-regular fa-star";
            st_arr.push(star);
            console.log(st_arr)
        });
        //fill the stars based on the selected score
        for(let i = 0; i < st_arr.length; i++){
            st_arr[i].onclick=() => {
                console.log("i" + i)
                for(let j = 0; j <= i; j++) {
                    if(i === 0 && st_arr[i].className === "fa-solid fa-star" && st_arr[1].className !== "fa-solid fa-star") {
                        st_arr[j].className = "fa-regular fa-star";
                    } else {
                        st_arr[j].className = "fa-solid fa-star";
                    }
                }
                for(let j = i+1; j < st_arr.length; j++){
                    st_arr[j].className = "fa-regular fa-star";
                }
            }
            divStars.appendChild(st_arr[i]);
        }

        //add the button to send the review-score
        const lender_savebtn = document.createElement("button");
        lender_savebtn.setAttribute("class", "save-button");
        lender_savebtn.setAttribute("type", "submit");
        const id_save_lender = ("save_lender_" + requestId + "_" + userId)
        console.log("id save btn" + id_save_lender);
        lender_savebtn.setAttribute("id", id_save_lender);
        lender_savebtn.setAttribute("name", "final_status");
        lender_savebtn.setAttribute("value", "score_lender");
        lender_savebtn.textContent = "Send";
        lender_savebtn.addEventListener('click', function () {
            //when the user sends the review, the popover and the button reply are removed
            //they're replaced with the stars filled according to the score (+ a label). By now, any click on the star
            //doesn't produce any effect
            let w = 0;
            for(; w < 5 && st_arr[w].className !== "fa-regular fa-star"; w++){}
            $(popoverContent.parentElement.parentElement).hide();
            const label = document.createElement("label");
            label.textContent = "Lender's score: ";
            const lender_input = document.createElement("input");
            lender_input.id = "lender_score_" + requestId;
            lender_input.hidden = true;
            lender_input.value = w.toString();
            button.parentElement.appendChild(label);
            button.parentElement.appendChild(lender_input);
            for(let i = 0; i < 5; i++){
                st_arr[i].onclick=() => {console.log("should do nothing")}
                button.parentElement.appendChild(st_arr[i]);
            }
            //check if the comic has been already reviewed
            let input_comic = document.getElementById("comic_score_" + requestId);
            if(input_comic !== null) {
                console.log("lender-score --> " + input_comic.value);
                console.log("comic already reviewed")
                reviewLenderRequest(requestId, userId, w, true, parseInt(input_comic.value));
            } else {
                reviewLenderRequest(requestId, userId, w, false);
            }

        });

        divStars.appendChild(lender_savebtn);
        div.appendChild(divStars);
        popoverContent.appendChild(div);
        // Set up the popover attributes in order to show it
        const buttonId = ("reviewLender_btn_" + requestId + "_" + userId);
        $("#" + buttonId).popover({
            toggle: "popover",
            content: popoverContent,
            container: "body",
            placement: "right",
            html: true,
            //trigger: "focus",
            title: "REVIEW THE LENDER"
        }).popover("update");


        console.log("button after set attribute", button);
    });

    //it's better to manage comic-buttons and lender-buttons in 2 separate cycles because
    //there can be some cases where the borrower can review only the lender --> this means
    //that having a button for the lender doesn't imply having a button also to review the comic
    comic_buttons.forEach(button => {
        const requestId = button.id.split("_")[2];
        const userId = button.id.split("_")[3];
        console.log("user id in prepare content = " + userId);
        // Create  elements that must be shown in the data-content of the popover

        const div = document.createElement("div");
        const popoverContentComic = document.createElement("div");

        let st_arr_comic = [];
        const comic_divStars = document.createElement("div");
        ["1", "2", "3", "4", "5"].forEach(value => {
            const star = document.createElement("i");
            star.className = "fa-regular fa-star";
            st_arr_comic.push(star);
            console.log(st_arr_comic)
        });
        for(let i = 0; i < st_arr_comic.length; i++){
            st_arr_comic[i].onclick=() => {
                console.log("i" + i)
                for(let j = 0; j <= i; j++) {
                    if(i === 0 && st_arr_comic[i].className === "fa-solid fa-star" && st_arr_comic[1].className !== "fa-solid fa-star") {
                        st_arr_comic[j].className = "fa-regular fa-star";
                    } else {
                        st_arr_comic[j].className = "fa-solid fa-star";
                    }
                }
                for(let j = i+1; j < st_arr_comic.length; j++){
                    st_arr_comic[j].className = "fa-regular fa-star";
                }
            }
            comic_divStars.appendChild(st_arr_comic[i]);
        }


        const comic_savebtn = document.createElement("button");
        comic_savebtn.setAttribute("class", "save-button");
        comic_savebtn.setAttribute("type", "submit");
        const id_save_comic = ("save_comic_" + requestId + "_" + userId)
        console.log("id save btn" + id_save_comic);
        comic_savebtn.setAttribute("id", id_save_comic);
        comic_savebtn.setAttribute("name", "final_status");
        comic_savebtn.setAttribute("value", "score_comic");
        comic_savebtn.textContent = "Send";
        comic_savebtn.addEventListener('click', function () {
            let k = 0;
            for(; k < 5 && st_arr_comic[k].className !== "fa-regular fa-star"; k++){}
            $(popoverContentComic.parentElement.parentElement).hide();
            const label = document.createElement("label")
            label.textContent = "Comic's score: ";
            const comic_input = document.createElement("input");
            comic_input.id = "comic_score_" + requestId;
            comic_input.hidden = true;
            comic_input.value = k.toString();
            button.parentElement.appendChild(label);
            button.parentElement.appendChild(comic_input);

            for(let i = 0; i < 5; i++){
                st_arr_comic[i].onclick=() => {console.log("should do nothing")}
                button.parentElement.appendChild(st_arr_comic[i]);
            }
            //check if the comic has been already reviewed
            const lender_input = document.getElementById("lender_score_" + requestId);
            if(lender_input != null) {
                console.log("lender-score --> " + lender_input.value);
                console.log("lender already reviewed")
                reviewComicRequest(requestId, userId, k, true, parseInt(lender_input.value));
            } else {
                reviewComicRequest(requestId, userId, k, false);
            }

        });

        comic_divStars.appendChild(comic_savebtn);
        div.appendChild(comic_divStars);
        popoverContentComic.appendChild(div);
        // Set up the popover attributes

        const buttonId = ("reviewComic_btn_" + requestId + "_" + userId);
        $("#" + buttonId).popover({
            toggle: "popover",
            content: popoverContentComic,
            container: "body",
            placement: "right",
            html: true,
            //trigger: "focus",
            title: "REVIEW THE COMIC"
        }).popover("update");


        console.log("button after set attribute", button);
    });
}

function reviewLenderRequest(neg_id, user_id, score_lender, comic_already_reviewed, score_comic) {
    // get the value of the neg_id from the form field
    console.log("neg id " + neg_id)
    console.log("user id " + user_id)
    console.log("score comic " + score_comic + "  score lender " + score_lender )
    let url = "";

    //before check if the review of the comic has been already given
    if(comic_already_reviewed) {
        url = "http://localhost:8080/rest/negotiation/review/" + user_id + "/" + neg_id + "/asBorrower/forLender/" + score_lender + "/forComic/" + score_comic;
    } else {
        url = "http://localhost:8080/rest/negotiation/review/" + user_id + "/" + neg_id + "/asBorrower/forLender/" + score_lender;
    }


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
        processReviewLenderRequest(this);
    };

    // perform the request
    console.log("Performing the HTTP PUT request.");

    xhr.open("PUT", url, true);
    xhr.setRequestHeader("Content-Type", "application/json"); // Set content type to JSON

    xhr.send();

    console.log("HTTP PUT request sent.");
}

function processReviewLenderRequest(xhr) {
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
    const lender_buttons = document.querySelectorAll('button[id^="reviewLender_btn_"]');
    for (let i = 0; i < lender_buttons.length; i++) {
        const requestId = lender_buttons[i].id.split("_")[2];
        if (requestId === Object.keys(updatedRequest)[0]) {
            console.log("none");
            $(lender_buttons[i]).hide();
            break; // Exit the loop once the row is removed

        }
    }
}

//FOR THE COMIC

function reviewComicRequest(neg_id, user_id, score_comic, lender_already_reviewed, score_lender) {
    // get the value of the neg_id from the form field
    console.log("neg id " + neg_id)
    console.log("user id " + user_id)
    console.log("score comic " + score_comic + "  score lender " + score_lender )
    let url = "";
    if(lender_already_reviewed) {
        url = "http://localhost:8080/rest/negotiation/review/" + user_id + "/" + neg_id + "/asBorrower/forLender/" + score_lender + "/forComic/" + score_comic;

    }else {
        url = "http://localhost:8080/rest/negotiation/review/" + user_id + "/" + neg_id + "/asBorrower/forComic/" + score_comic;

    }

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
        processReviewComicRequest(this);
    };

    // perform the request
    console.log("Performing the HTTP PUT request.");

    xhr.open("PUT", url, true);
    xhr.setRequestHeader("Content-Type", "application/json"); // Set content type to JSON

    xhr.send();

    console.log("HTTP PUT request sent.");
}

function processReviewComicRequest(xhr) {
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
    const comic_buttons = document.querySelectorAll('button[id^="reviewComic_btn_"]');
    for (let i = 0; i < comic_buttons.length; i++) {
        const requestId = comic_buttons[i].id.split("_")[2];
        if (requestId === Object.keys(updatedRequest)[0]) {
            console.log("none");
            $(comic_buttons[i]).hide();
            break; // Exit the loop once the row is removed

        }
    }
}



