
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;


public class FlashDeckTest {

    // constructors

    @Test
    void newDeckIsEmpty() {
        FlashDeck d = new FlashDeck();
        assertThrows(NoSuchElementException.class, () -> d.getRandomCard());
    }

    @Test
    void newSeededDeckIsEmpty() {
        FlashDeck d = new FlashDeck(new Random(1));
        assertThrows(NoSuchElementException.class, () -> d.getRandomCard());
    }

    @Test
    void constructorRejectsNullRandom() {
        assertThrows(IllegalArgumentException.class, () -> new FlashDeck(null));
    }

    // addCard

    @Test
    void addOneCard() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        assertEquals("4", d.getAnswer("2 + 2?"));
    }

    @Test
    void addTwoCards() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        assertEquals("Paris", d.getAnswer("Capital of France?"));
    }

    @Test
    void addExistingQuestionReplacesAnswer() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "5");
        d.addCard("2 + 2?", "4");
        assertEquals("4", d.getAnswer("2 + 2?"));
    }

    @Test
    void addExistingQuestionDoesNotDuplicateCard() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "5");
        d.addCard("2 + 2?", "4");
        d.removeCard("2 + 2?");
        assertThrows(NoSuchElementException.class, () -> d.getRandomCard());
    }

    @Test
    void addNullQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.addCard(null, "4"));
    }

    @Test
    void addBlankQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.addCard("   ", "4"));
    }

    @Test
    void addNullAnswerThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.addCard("2 + 2?", null));
    }

    @Test
    void addBlankAnswerThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.addCard("2 + 2?", "   "));
    }

    // getAnswer

    @Test
    void getAnswerOfFirstCard() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        assertEquals("4", d.getAnswer("2 + 2?"));
    }

    @Test
    void getAnswerOfSecondCard() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        assertEquals("Paris", d.getAnswer("Capital of France?"));
    }

    @Test
    void getAnswerMissingQuestionThrows() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        assertThrows(NoSuchElementException.class, () -> d.getAnswer("3 + 3?"));
    }

    @Test
    void getAnswerOnEmptyDeckThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(NoSuchElementException.class, () -> d.getAnswer("2 + 2?"));
    }

    @Test
    void getAnswerNullQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.getAnswer(null));
    }

    @Test
    void getAnswerBlankQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.getAnswer("   "));
    }

    // removeCard

    @Test
    void removePresentCardReturnsTrue() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        assertTrue(d.removeCard("2 + 2?"));
    }

    @Test
    void removedCardIsGone() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.removeCard("2 + 2?");
        assertThrows(NoSuchElementException.class, () -> d.getAnswer("2 + 2?"));
    }

    @Test
    void removeKeepsOtherCards() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        d.addCard("Color of the sky?", "Blue");
        d.removeCard("Capital of France?");
        assertEquals("Blue", d.getAnswer("Color of the sky?"));
    }

    @Test
    void removeMissingCardReturnsFalse() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        assertFalse(d.removeCard("3 + 3?"));
    }

    @Test
    void removeMissingCardLeavesDeckUnchanged() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.removeCard("3 + 3?");
        assertEquals("4", d.getAnswer("2 + 2?"));
    }

    @Test
    void removeFromEmptyDeckReturnsFalse() {
        FlashDeck d = new FlashDeck();
        assertFalse(d.removeCard("2 + 2?"));
    }

    @Test
    void removeNullQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.removeCard(null));
    }

    @Test
    void removeBlankQuestionThrows() {
        FlashDeck d = new FlashDeck();
        assertThrows(IllegalArgumentException.class, () -> d.removeCard("   "));
    }

    // getRandomCard

    @Test
    void randomOnEmptyDeckThrows() {
        FlashDeck d = new FlashDeck(new Random(1));
        assertThrows(NoSuchElementException.class, () -> d.getRandomCard());
    }

    @Test
    void randomWithOneCardReturnsIt() {
        FlashDeck d = new FlashDeck(new Random(1));
        d.addCard("2 + 2?", "4");
        assertEquals("2 + 2?", d.getRandomCard());
    }

    @Test
    void randomWithManyCardsReturnsOneOfThem() {
        FlashDeck d = new FlashDeck(new Random(1));
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        d.addCard("Color of the sky?", "Blue");
        Set<String> questions = Set.of("2 + 2?", "Capital of France?", "Color of the sky?");
        assertTrue(questions.contains(d.getRandomCard()));
    }

    @Test
    void randomNeverReturnsRemovedCard() {
        FlashDeck d = new FlashDeck(new Random(1));
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        d.removeCard("2 + 2?");
        assertEquals("Capital of France?", d.getRandomCard());
    }

    @Test
    void randomAfterRemovingLastCardThrows() {
        FlashDeck d = new FlashDeck(new Random(1));
        d.addCard("2 + 2?", "4");
        d.removeCard("2 + 2?");
        assertThrows(NoSuchElementException.class, () -> d.getRandomCard());
    }

    // getQuestions

    @Test
    void questionsOfEmptyDeck() {
        FlashDeck d = new FlashDeck();
        assertEquals(List.of(), d.getQuestions());
    }

    @Test
    void questionsOfOneCard() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        assertEquals(List.of("2 + 2?"), d.getQuestions());
    }

    @Test
    void questionsOfManyCards() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        d.addCard("Color of the sky?", "Blue");
        assertEquals(Set.of("2 + 2?", "Capital of France?", "Color of the sky?"),
                Set.copyOf(d.getQuestions()));
    }

    @Test
    void changingReturnedQuestionsDoesNotChangeDeck() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.getQuestions().clear();
        assertEquals(1, d.numOfCards());
    }

    // numOfCards

    @Test
    void emptyDeckHasZeroCards() {
        FlashDeck d = new FlashDeck();
        assertEquals(0, d.numOfCards());
    }

    @Test
    void countAfterAdds() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        assertEquals(2, d.numOfCards());
    }

    @Test
    void overwriteDoesNotChangeCount() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "5");
        d.addCard("2 + 2?", "4");
        assertEquals(1, d.numOfCards());
    }

    @Test
    void countAfterRemove() {
        FlashDeck d = new FlashDeck();
        d.addCard("2 + 2?", "4");
        d.addCard("Capital of France?", "Paris");
        d.removeCard("2 + 2?");
        assertEquals(1, d.numOfCards());
    }
}
