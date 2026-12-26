import java.util.LinkedHashMap;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.Random;

/**
 * A FlashDeck is a mutable set of flashcards, each with a non-blank
 * question and answer, in which no two cards share a question.
 */

public class FlashDeck {

    // Representation Invariant:
    //   deck != null && questions != null && rand != null &&
    //   for every (q, a) in deck: q != null && a != null &&
    //                             !q.isBlank() && !a.isBlank() &&
    //   questions contains no duplicates &&
    //   the elements of questions are exactly the keys of deck
    // Abstraction Function:
    //   AF(this) = the set of flashcards { (q, deck.get(q)) | q is a key in deck },
    //              where (q, a) is the card with question q and answer a

    private static final boolean TEST = true;
    private final LinkedHashMap<String, String> deck;
    private final ArrayList<String> questions;
    private final Random rand;

    /**
     * Creates an empty deck.
     */
    public FlashDeck() {
        this(new Random());
    }

    /**
     * Creates an empty deck with a given random
     * @param randy the random number generator to use, cant be null
     * @throws IllegalArgumentException if randy is null
     */
    public FlashDeck(Random randy) {
        if(randy == null) {
            throw new IllegalArgumentException("random can't be null");
        }
        this.deck = new LinkedHashMap<>();
        this.questions = new ArrayList<>();
        this.rand = randy;
        checkRep();
    }

    /**
     * Adds a new card to the deck. if card with same question already exists in the deck,
     * overwrites the old answer to the new provided answer.
     * @param question the question on the card, cant be null or blank
     * @param answer the answer to the question on the card, cant be null or blank
     * @throws IllegalArgumentException if question or answer is null or blank.
     * @modifies this
     * @effects if this has a card with the given question, replaces its answer with answer;
     *          otherwise adds the card (question, answer) to this
     */
    public void addCard(String question, String answer) {
        checkRep();
        if (question == null || question.isBlank()) {
                throw new IllegalArgumentException("question must be non-null and cant be blank");
        }
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("answer must have a non-null and it cant be blank");
        }
        if (!deck.containsKey(question)) {
            questions.add(question);
        }
        deck.put(question, answer);
        checkRep();
    }

    /**
     * gets an answer to a question in the deck
     * @param question question on the card, cant be null or blank
     * @return returns the answer to the question if that question is in deck
     * @throws IllegalArgumentException if the question is null or blank
     * @throws NoSuchElementException if question is not in the deck
     */
    public String getAnswer(String question) {
        checkRep();
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question cant be null or blank");
        }
        if (!deck.containsKey(question)) {
            throw new NoSuchElementException("question is not in current deck");
        }
        return deck.get(question);
    }

    /**
     * removes a card from the deck
     * @param question the question of the card to remove; if null or blank, cant be null or blank
     * @return True if card is successfully removed from deck, otherwise false
     * @throws IllegalArgumentException if question is null or blank
     * @modifies this
     * @effects if the question doesn't exist in the deck it removes nothing;
     *          otherwise remove the card from the deck.
     */
    public boolean removeCard(String question) {
        checkRep();
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question cant be null or blank");
        }
        boolean removed =  deck.remove(question) != null;
        questions.remove(question);
        checkRep();
        return removed;
    }

    /**
     * Returns the question of a card chosen at random from this deck.
     * @return a random question from the deck; cant ever be null
     * @throws NoSuchElementException if the deck is empty
     */
    public String getRandomCard() {
        checkRep();
        if (questions.size() == 0) {
            throw new NoSuchElementException("deck is currently empty");
        }
        int ranNum = rand.nextInt(questions.size());
        return questions.get(ranNum);
    }

    /**
     * Returns a list of all the questions in the deck.
     * @return a list of all the questions in the deck; cant ever be null
     */
    public ArrayList<String> getQuestions() {
        checkRep();
        return new ArrayList<>(questions);
    }

    /**
     * Returns the number of cards in the deck.
     * @return the number of cards in the deck; cant ever be negative
     */
    public int numOfCards() {
        checkRep();
        return questions.size();
    }

    /**
     * Checks the representation invariants of the FlashDeck.
     * @throws IllegalStateException if any invariant is violated
     */
    private void checkRep() {
        if (deck == null) {
            throw new IllegalStateException("RI violated: deck cannot be null");
        } else if (deck.keySet().size() != questions.size()) {
            throw new IllegalStateException("RI: violated: the elements of questions have to exactly match the keys of deck");
        } else if (rand == null) {
            throw new IllegalStateException("RI: violated: rand can't be null");
        }

        if (!TEST) {
            return;
        }
        for (String question : deck.keySet()) {
            if (question == null || question.isBlank()) {
                throw new IllegalStateException("RI violated: each card question must be non-null and cant be blank");
            }
            String answer = deck.get(question);
            if (answer == null || answer.isBlank()) {
                throw new IllegalStateException("RI violated: each card answer must have a non-null and it cant be blank");
            }
            if (!questions.contains(question)) {
                throw new IllegalStateException("RI: violated: the elements of questions have to exactly match the keys of deck");
            }
        }
    }
}