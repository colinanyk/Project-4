package Monolopy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public abstract class CardDeck {
    private final List<MonopolyCard> cards;
    private final List<MonopolyCard> discardPile = new ArrayList<>();
    private final Random random;

    protected CardDeck(List<MonopolyCard> cards) {
        this(cards, new Random());
    }

    protected CardDeck(List<MonopolyCard> cards, Random random) {
        this.random = random;
        this.cards = new ArrayList<>(cards);
        Collections.shuffle(this.cards, random);
    }

    public MonopolyCard draw() {
        reshuffle();
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(cards.size() - 1);
    }

    public void discard(MonopolyCard card) {
        if (card == null) {
            throw new IllegalArgumentException("Cannot discard a null card");
        }
        discardPile.add(card);
    }

    public void reshuffle() {
        if (cards.isEmpty() && !discardPile.isEmpty()) {
            Collections.shuffle(discardPile, random);
            cards.addAll(discardPile);
            discardPile.clear();
        }
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public int getDiscardCount() {
        return discardPile.size();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{cards=" + cards.size()
                + ", discardPile=" + discardPile.size() + "}";
    }
}
