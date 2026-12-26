const message = document.getElementById("message");
const homePage = document.getElementById("home-page");
const practicePage = document.getElementById("practice-page");
const cardsDiv = document.getElementById("cards");

const createCardForm = document.getElementById("create-card-form");
const cardQuestion = document.getElementById("add-card-question");
const cardAnswer = document.getElementById("add-card-answer");

const practiceButton = document.getElementById("practice-button");
const backButton = document.getElementById("card-question-back-btn");
const revealAnswerButton = document.getElementById("reveal-answer-button");
const nextButton = document.getElementById("next-button");

const cardQuestionDisplay = document.getElementById("Card-question");
const cardAnswerDisplay = document.getElementById("Card-answer");

function showMessage(text) {
    message.textContent = text;
}

function post(path, params) {
    return fetch(path, { method: "POST", body: new URLSearchParams(params) });
}

function displayCards(cards) {
    cardsDiv.innerHTML = "";
    if (cards.length === 0) {
        cardsDiv.textContent = "No cards yet.";
        return;
    }
    let table = document.createElement("table");
    let header = table.insertRow();
    header.insertCell().textContent = "Question";
    header.insertCell().textContent = "Answer";
    header.insertCell();
    for (let i = 0; i < cards.length; i++) {
        let row = table.insertRow();
        row.insertCell().textContent = cards[i].question;
        row.insertCell().textContent = cards[i].answer;
        let delBtn = document.createElement("button");
        delBtn.type = "button";
        delBtn.textContent = "Delete";
        delBtn.onclick = makeDeleteHandler(cards[i].question);
        row.insertCell().appendChild(delBtn);
    }
    cardsDiv.appendChild(table);
}

function makeDeleteHandler(question) {
    return function () {
        removeCard(question);
    };
}

function loadCards() {
    fetch("/api/list")
        .then(function (res) { return res.json(); })
        .then(displayCards)
        .catch(function () { showMessage("Could not reach the server."); });
}

function removeCard(question) {
    post("/api/remove", { question: question })
        .then(function (res) {
            if (!res.ok) {
                return res.text().then(showMessage);
            }
            return res.json().then(function (data) {
                if (data.removed) {
                    showMessage("Removed \"" + question + "\".");
                } else {
                    showMessage("No card has the question \"" + question + "\".");
                }
                loadCards();
            });
        });
}

createCardForm.onsubmit = function (event) {
    event.preventDefault();   // stops the form from reloading the page
    post("/api/add", { question: cardQuestion.value, answer: cardAnswer.value })
        .then(function (res) {
            if (!res.ok) {
                return res.text().then(showMessage);
            }
            return res.json().then(function (cards) {
                showMessage("Added \"" + cardQuestion.value + "\".");
                cardQuestion.value = "";
                cardAnswer.value = "";
                displayCards(cards);
            });
        });
};

function drawCard() {
    fetch("/api/draw").then(function (res) {
        return res.text().then(function (text) {
            if (!res.ok) {
                showMessage("Add some cards before practicing.");
                practicePage.hidden = true;
                homePage.hidden = false;
                return;
            }
            showMessage("");
            cardQuestionDisplay.textContent = text;
            cardAnswerDisplay.textContent = "";
        });
    });
}

practiceButton.onclick = function () {
    homePage.hidden = true;
    practicePage.hidden = false;
    drawCard();
};

revealAnswerButton.onclick = function () {
    fetch("/api/answer?question=" + encodeURIComponent(cardQuestionDisplay.textContent))
        .then(function (res) { return res.text(); })
        .then(function (text) { cardAnswerDisplay.textContent = text; });
};

nextButton.onclick = drawCard;

backButton.onclick = function () {
    practicePage.hidden = true;
    homePage.hidden = false;
    loadCards();
};

loadCards();