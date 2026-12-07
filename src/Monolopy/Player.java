package Monolopy;

import java.util.ArrayList;
import java.util.List;

public class Player {
    public static final int JAIL_POSITION = 10;

    private record HeldJailFreeCard(MonopolyCard card, CardDeck deck) {}

    private final String name;
    private final List<HeldJailFreeCard> getOutOfJailFreeCards = new ArrayList<>();
    private int position;
    private int consecutiveDoubles;
    private boolean sentToJailThisTurn;
    private boolean jailed;
    private int jailAttempts;

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public void moveTo(int position) {
        this.position = position;
    }

    public int getConsecutiveDoubles() {
        return consecutiveDoubles;
    }

    public void recordDoubles() {
        consecutiveDoubles++;
    }

    public void resetConsecutiveDoubles() {
        consecutiveDoubles = 0;
    }

    public boolean wasSentToJailThisTurn() {
        return sentToJailThisTurn;
    }

    public boolean isJailed() {
        return jailed;
    }

    public int getJailAttempts() {
        return jailAttempts;
    }

    public void recordJailAttempt() {
        jailAttempts++;
    }

    public void receiveGetOutOfJailFreeCard(MonopolyCard card, CardDeck deck) {
        if (card == null || !card.isGetOutOfJailFree()) {
            throw new IllegalArgumentException("Expected a Get Out of Jail Free card");
        }
        if (deck == null) {
            throw new IllegalArgumentException("A held card must have an originating deck");
        }
        if (getOutOfJailFreeCards.stream().anyMatch(held -> held.card().equals(card))) {
            throw new IllegalArgumentException("Player already holds this card");
        }
        getOutOfJailFreeCards.add(new HeldJailFreeCard(card, deck));
    }

    public List<MonopolyCard> getGetOutOfJailFreeCards() {
        return getOutOfJailFreeCards.stream().map(HeldJailFreeCard::card).toList();
    }

    public boolean useGetOutOfJailFreeCard() {
        if (!jailed || getOutOfJailFreeCards.isEmpty()) {
            return false;
        }
        HeldJailFreeCard held = getOutOfJailFreeCards.get(0);
        held.deck().discard(held.card());
        getOutOfJailFreeCards.remove(0);
        leaveJail();
        return true;
    }

    public void leaveJail() {
        jailed = false;
        jailAttempts = 0;
        consecutiveDoubles = 0;
        sentToJailThisTurn = false;
    }

    public void sendToJail() {
        position = JAIL_POSITION;
        jailed = true;
        jailAttempts = 0;
        consecutiveDoubles = 0;
        sentToJailThisTurn = true;
    }

    public void resetTurn() {
        consecutiveDoubles = 0;
        sentToJailThisTurn = false;
    }

    @Override
    public String toString() {
        return "Player{name='" + name + "', position=" + position
                + ", consecutiveDoubles=" + consecutiveDoubles
                + ", jailed=" + jailed + "}";
    }
}
