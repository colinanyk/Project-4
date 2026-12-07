package Monolopy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MonopolyBoard {
    private record BoardSpace(String name, SquareType type) {}

    private static final BoardSpace[] BOARD_SPACES = {
            new BoardSpace("Go", SquareType.GO),
            new BoardSpace("Mediterranean Avenue", SquareType.PROPERTY),
            new BoardSpace("Community Chest", SquareType.COMMUNITY_CHEST),
            new BoardSpace("Baltic Avenue", SquareType.PROPERTY),
            new BoardSpace("Income Tax", SquareType.TAX),
            new BoardSpace("Reading Railroad", SquareType.RAILROAD),
            new BoardSpace("Oriental Avenue", SquareType.PROPERTY),
            new BoardSpace("Chance", SquareType.CHANCE),
            new BoardSpace("Vermont Avenue", SquareType.PROPERTY),
            new BoardSpace("Connecticut Avenue", SquareType.PROPERTY),
            new BoardSpace("Jail / Just Visiting", SquareType.JAIL),
            new BoardSpace("St. Charles Place", SquareType.PROPERTY),
            new BoardSpace("Electric Company", SquareType.UTILITY),
            new BoardSpace("States Avenue", SquareType.PROPERTY),
            new BoardSpace("Virginia Avenue", SquareType.PROPERTY),
            new BoardSpace("Pennsylvania Railroad", SquareType.RAILROAD),
            new BoardSpace("St. James Place", SquareType.PROPERTY),
            new BoardSpace("Community Chest", SquareType.COMMUNITY_CHEST),
            new BoardSpace("Tennessee Avenue", SquareType.PROPERTY),
            new BoardSpace("New York Avenue", SquareType.PROPERTY),
            new BoardSpace("Free Parking", SquareType.SPECIAL),
            new BoardSpace("Kentucky Avenue", SquareType.PROPERTY),
            new BoardSpace("Chance", SquareType.CHANCE),
            new BoardSpace("Indiana Avenue", SquareType.PROPERTY),
            new BoardSpace("Illinois Avenue", SquareType.PROPERTY),
            new BoardSpace("B. & O. Railroad", SquareType.RAILROAD),
            new BoardSpace("Atlantic Avenue", SquareType.PROPERTY),
            new BoardSpace("Ventnor Avenue", SquareType.PROPERTY),
            new BoardSpace("Water Works", SquareType.UTILITY),
            new BoardSpace("Marvin Gardens", SquareType.PROPERTY),
            new BoardSpace("Go To Jail", SquareType.GO_TO_JAIL),
            new BoardSpace("Pacific Avenue", SquareType.PROPERTY),
            new BoardSpace("North Carolina Avenue", SquareType.PROPERTY),
            new BoardSpace("Community Chest", SquareType.COMMUNITY_CHEST),
            new BoardSpace("Pennsylvania Avenue", SquareType.PROPERTY),
            new BoardSpace("Short Line", SquareType.RAILROAD),
            new BoardSpace("Chance", SquareType.CHANCE),
            new BoardSpace("Park Place", SquareType.PROPERTY),
            new BoardSpace("Luxury Tax", SquareType.TAX),
            new BoardSpace("Boardwalk", SquareType.PROPERTY)
    };

    private final List<Square> squares = new ArrayList<>();
    private final ChanceDeck chanceDeck;
    private final CommunityChestDeck communityChestDeck;
    private int totalMoves;

    public MonopolyBoard() {
        this(new Random());
    }

    public MonopolyBoard(Random random) {
        chanceDeck = new ChanceDeck(random);
        communityChestDeck = new CommunityChestDeck(random);
        if (BOARD_SPACES.length != 40) {
            throw new IllegalStateException("The Monopoly board must have 40 squares");
        }
        for (int i = 0; i < BOARD_SPACES.length; i++) {
            BoardSpace space = BOARD_SPACES[i];
            squares.add(new Square(i, space.name(), space.type()));
        }
    }

    public Square getSquare(int index) {
        if (index >= 0 && index < squares.size()) {
            return squares.get(index);
        }
        return null;
    }

    public int getSquaresCount() {
        return squares.size();
    }

    public void recordLanding(int index) {
        Square square = getSquare(index);
        if (square != null) {
            square.recordLanding();
        }
    }

    public int[] getLandingCounts() {
        int[] landingCounts = new int[squares.size()];
        for (int i = 0; i < squares.size(); i++) {
            landingCounts[i] = squares.get(i).getLandingCount();
        }
        return landingCounts;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void recordMove() {
        totalMoves++;
    }

    public void resetCounters() {
        for (Square square : squares) {
            square.resetLandingCount();
        }
        totalMoves = 0;
    }

    public ChanceDeck getChanceDeck() {
        return chanceDeck;
    }

    public CommunityChestDeck getCommunityChestDeck() {
        return communityChestDeck;
    }

    @Override
    public String toString() {
        return "MonopolyBoard{squares=" + squares.size()
                + ", totalMoves=" + totalMoves + "}";
    }
}
