package Monolopy;

import java.util.ArrayList;
import java.util.List;

public class Player {
    public static final int JAIL_POSITION = 10;

    private final String name;
    private final List<MonopolyCard> getOutOfJailFreeCards = new ArrayList<>();
    private int position;
    private int consecutiveDoubles;
    private boolean sentToJailThisTurn;
    private boolean jailed;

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

    public void receiveGetOutOfJailFreeCard(MonopolyCard card) {
        if (card == null || !card.isGetOutOfJailFree()) {
            throw new IllegalArgumentException("Expected a Get Out of Jail Free card");
        }
        getOutOfJailFreeCards.add(card);
    }

    public List<MonopolyCard> getGetOutOfJailFreeCards() {
        return List.copyOf(getOutOfJailFreeCards);
    }

    public void sendToJail() {
        position = JAIL_POSITION;
        jailed = true;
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
