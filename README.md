# Deck Creator

Deck Creator is a web app for making a deck of flashcards and practicing with it. Each card has a question and an answer. You can add cards, see every card in the deck, delete cards, and go through the deck one random card at a time.

## Compiling and running

Run all commands from the project's root folder (`FlashCards/`).

```
src/   Java source (FlashDeck, FlashCardWebApp, FlashDeckTest) and frontend (index.html, index.js, style.css)
lib/   junit-platform-console-standalone-6.0.3.jar
bin/   compiled .class files
```

### Compile

```bash
javac -cp lib/junit-platform-console-standalone-6.0.3.jar -d bin src/*.java
```

### Run the app

```bash
java -cp bin FlashCardWebApp
```

Then open **http://localhost:7070/** in a web browser. Press Ctrl+C in the terminal to stop the server. The deck is kept in memory, so it starts empty each time the server starts.

### Run the tests

```bash
java -jar lib/junit-platform-console-standalone-6.0.3.jar execute -cp bin --scan-classpath
```

All tests in `FlashDeckTest` should pass.

## Using the app

The app has two pages: the **home page**, where you build the deck, and the **practice page**, where you study it.

**Adding a card.** On the home page, under *Add a card*, type a question and its answer and click **Add card**. The card appears in the *Cards* table. Both boxes must contain text. If either is empty or only spaces, the card is not added and a message explains why. If you add a question that is already in the deck, its answer is replaced with the new one, which is how you fix a wrong answer.

**Viewing cards.** The *Cards* table lists every card's question and answer, in the order the cards were added. When the deck is empty, it says "No cards yet."

**Deleting a card.** Click **Delete** next to a card in the table. The card is removed, and a message confirms which card was deleted.

**Practicing.** Under *Go Through Cards*, click **Start**. The practice page shows the question of a random card. Click **Reveal Answer** to see its answer, and **Next** to draw another random card. Click **Back to home page** to return to the deck. If you click **Start** while the deck is empty, you stay on the home page with a message asking you to add cards first.

## Changes since the proposal
Removed the **prev** option
Removed the ability to hide the list of cards.
Removed the ability to reset the card list.
Changed so that **addCard** also rejects questions or answers that is all spaces too instead of just being empty or null
Changed **addCard** method such that its a void and doesnt return a boolean no more and insteads throw an error if not a valid input
**addCard** accepts identicial questions in which case it overwrites the old answer with the new one
Changed **getCards** to **getQuestions** and removed the part about it being sorted alphabettically; instead it now returns the order in which cards were added
**getQuestions** returns only a list of questions instead of a list of (question, answer) pairs
## AI tools used

I used **Claude** (Anthropic) throughout the final project:
  **FlashDeck** informed me about .isBlank() method for strings.
- **ADT design and documentation.** Reviewed my abstraction function, representation invariant, `checkRep()`, and method specifications against the CSE 331 code quality guidelines and explained the feedback.
- **Tests.** Used to help me write and confirm that the JUnit tests i wrote in FlashDeckTest.java followed all the coverage rules for this class.
- **JS.** Used to help debug code and explain how to code certain parts in javascript such as the drawCards function.
  **APP.** Used to help me write the create json functions.
  Used AI to help me write the comments in  **FlashCardWebApp.java**
- **Setup and docs.** Helped me draft this ReadMe file.