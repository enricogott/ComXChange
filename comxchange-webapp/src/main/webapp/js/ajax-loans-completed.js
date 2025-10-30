


function reviewAsLenderRequest(neg_id, user_id, score) {
    // get the value of the neg_id from the form field
    console.log("neg id " + neg_id)
    console.log("user id " + user_id)
    console.log("score id " + score)

    const url = "http://localhost:8080/rest/negotiation/review/" + user_id + "/" + neg_id + "/asLender/" + score;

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
        processReviewAsLenderRequest(this);
    };

    // perform the request
    console.log("Performing the HTTP PUT request.");

    xhr.open("PUT", url, true);
    xhr.setRequestHeader("Content-Type", "application/json"); // Set content type to JSON

    xhr.send();

    console.log("HTTP PUT request sent.");
}

function processReviewAsLenderRequest(xhr) {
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
    const review_buttons = document.querySelectorAll('button[id^="review_btn_"]');
    for (let i = 0; i < review_buttons.length; i++) {
        const requestId = review_buttons[i].id.split("_")[2];
        if (requestId === Object.keys(updatedRequest)[0]) {
            console.log("none");
            $(review_buttons[i]).hide();
            $()
            break; // Exit the loop once the row is removed

        }
    }
}

//prepare the content for the popover used for the review
function prepareContent() {

    const review_buttons = document.querySelectorAll('button[id^="review_btn_"]');

    review_buttons.forEach(button => {
        const requestId = button.id.split("_")[2];
        const userId = button.id.split("_")[3];
        console.log("user id in prepare content = " + userId);
        // Create  elements that must be shown in the data-content of the popover

        const div = document.createElement("div");
        div.tagName = "divPopover";
        const popoverContent = document.createElement("div");

        const input1 = document.createElement("input");
        input1.setAttribute("type", "hidden");
        input1.setAttribute("name", "finished_exchange_id");
        input1.setAttribute("value", requestId);

        const input2 = document.createElement("input");
        input2.setAttribute("type", "hidden");
        input2.setAttribute("name", "operation");
        input2.setAttribute("value", "reviewAsLender");

        let st_arr = [];
        const divStars = document.createElement("div");
        ["1", "2", "3", "4", "5"].forEach(value => {
            const star = document.createElement("i");
            star.className = "fa-regular fa-star";
            st_arr.push(star);
            console.log(st_arr)
        });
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

        //add the button to send the review
        const savebtn = document.createElement("button");
        savebtn.setAttribute("class", "save-button");
        savebtn.setAttribute("type", "submit");
        const id_save_btn = ("save_btn_" + requestId + "_" + userId)
        console.log("id save btn" + id_save_btn);
        savebtn.setAttribute("id", id_save_btn);
        savebtn.setAttribute("name", "final_status");
        savebtn.setAttribute("value", "score_borrower");
        savebtn.textContent = "Send";
        savebtn.addEventListener('click', function () {
            let k = 0;
            for(; k < 5 && st_arr[k].className !== "fa-regular fa-star"; k++){}
            $(popoverContent.parentElement.parentElement).hide();
            for(let i = 0; i < 5; i++){
                st_arr[i].removeEventListener("click", function() {console.log("listener of the stars removed")})
                button.parentElement.appendChild(st_arr[i]);
            }
            reviewAsLenderRequest(requestId, userId, k);

        });

        divStars.appendChild(savebtn);
        div.appendChild(divStars);
        div.appendChild(input1);
        div.appendChild(input2);
        popoverContent.appendChild(div);
        // Set up the popover attributes

        const buttonId = ("review_btn_" + requestId + "_" + userId);
        $("#" + buttonId).popover({
            toggle: "popover",
            content: popoverContent,
            container: "body",
            placement: "right",
            html: true,
            //trigger: "focus",
            title: "REVIEW THE BORROWER"
        }).popover("update");


        console.log("button after set attribute", button);
    });


}

//when the DOM content is loaded, set the content of the review-popover
document.addEventListener("DOMContentLoaded", prepareContent)

