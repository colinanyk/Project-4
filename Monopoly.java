/**
 * Monopoly Prototype yay
 * Colin, David, Dayanna
 * CS2430
 */
package Monolopy;

import java.util.*;

//
// Board and Structure
//

enum SquareType {
    GO("GO"),
    PROPERTY("PROPERTY"),
    CHANCE("CHANCE"),
    COMMUNITY_CHEST("COMMUNITY_CHEST"),
    JAIL("JAIL"),
    GO_TO_JAIL("GO_TO_JAIL"),
    RAILROAD("RAILROAD"),
    UTILITY("UTILITY"),
    TAX("TAX"),
    SPECIAL("SPECIAL");

    private final String displayName;

    SquareType(String name) {
        this.displayName = name;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

class Square {
    private int index;      
    private String name;
    private SquareType type;

    public Square(int index, String name, SquareType type) {
        this.index = index;
        this.name = name;
        this.type = type;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public SquareType getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Square(" + index + ", " + name + ", " + type + ")";
    }
}

class ChanceCard {
    private static final List<String> CARDS = Arrays.asList(
        "Advance to Go ($200)",
        "Bank error in your favor. Collect $200",
        "Doctor's fees. Pay $150",
        "From sale of stock you get $50",
        "Go back 3 spaces",
        "Go to Jail",
        "Get out of Jail Free",
        "It is your birthday. Collect $10 from each player",
        "Income tax refund. Collect $50",
        "It is Community Chest day. Collect $50",
        "Life insurance pays out $100",
        "Pay school taxes of $150",
        "Pay $50 for hospital bills",
        "Speeding fine - Pay $50",
        "Take a trip to Reading Railroad. Go to that space and buy it if you can",
        "You have won $10 from the bank"
    );

    private List<String> cards;
    private List<String> discardPile = new ArrayList<>();

    public ChanceCard() {
        this.cards = new ArrayList<>(CARDS);
    }

    /**
     * Draw a card from the deck.
     * @return The card text, or null if deck is empty
     */
    public String draw() {
        if (cards.isEmpty()) {
            return null;
        }

        // Shuffle and pop a card
        Collections.shuffle(cards);
        return cards.remove(cards.size() - 1);
    }

    /**
     * Add a card to the discard pile.
     */
    public void discard(String card) {
        discardPile.add(card);
    }

    /**
     * Reshuffle discard pile back into deck if empty.
     */
    public void reshuffle() {
        if (cards.isEmpty() && !discardPile.isEmpty()) {
            Collections.shuffle(discardPile);
            cards.addAll(discardPile);
            discardPile.clear();
        }
    }

    /**
     * Check if deck is empty.
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    @Override
    public String toString() {
        return "ChanceCard{cards=" + cards.size() + ", discardPile=" + discardPile.size() + "}";
    }
}

class CommunityChestCard extends ChanceCard {
    private static final List<String> CARDS = Arrays.asList(
        "Bank error in your favor. Collect $200",
        "Doctor's fees. Pay $150",
        "From sale of stock you get $50",
        "Go back 3 spaces",
        "Go to Jail",
        "Get out of Jail Free",
        "It is your birthday. Collect $10 from each player",
        "Income tax refund. Collect $50",
        "It is Community Chest day. Collect $50",
        "Life insurance pays out $100",
        "Pay school taxes of $150",
        "Pay $50 for hospital bills",
        "Speeding fine - Pay $50",
        "Take a trip to Reading Railroad. Go to that space and buy it if you can",
        "You have won $10 from the bank"
    );
	private ArrayList<String> cards;

    public CommunityChestCard() {
        super(); // Initialize with empty cards, will be populated below
        this.cards = new ArrayList<>(CARDS);
    }
}

class ChanceDeck {
    private final ChanceCard deck;

    public ChanceDeck() {
        this.deck = new ChanceCard();
    }

    /**
     * Draw a card from the chance deck.
     */
    public String draw() {
        return deck.draw();
    }

    /**
     * Reshuffle the deck if empty.
     */
    public void reshuffle() {
        deck.reshuffle();
    }

    /**
     * Check if deck is empty.
     */
    public boolean isEmpty() {
        return deck.isEmpty();
    }
}

class CommunityChestDeck {
    private final CommunityChestCard deck;

    public CommunityChestDeck() {
        this.deck = new CommunityChestCard();
    }

    /**
     * Draw a card from the community chest deck.
     */
    public String draw() {
        return deck.draw();
    }

    /**
     * Reshuffle the deck if empty.
     */
    public void reshuffle() {
        deck.reshuffle();
    }

    /**
     * Check if deck is empty.
     */
    public boolean isEmpty() {
        return deck.isEmpty();
    }
}

class MonopolyBoard {
    // Classic Monopoly square names (indices 0-39)
    private static final String[] SQUARE_NAMES = {
        "GO",                          // 0 - GO
        "Mediterranean Ave",           // 1 - Property (Blue)
        "Community Chest",             // 2 - Community Chest
        "Baltic Ave",                  // 3 - Property (Blue)
        "Income Tax",                  // 4 - Tax (-$200)
        "Reading RR",                  // 5 - Railroad
        "Oriental Ave",                // 6 - Property (Brown)
        "Community Chest",             // 7 - Community Chest
        "Virginia Ave",                // 8 - Property (Light Blue)
        "Pennsylvania RR",             // 9 - Railroad
        "St. Charles Place",           // 10 - Property (Light Blue)
        "Electric Company",            // 11 - Utility
        "States Avenue",               // 12 - Property (Pink)
        "Virginia Ave",                // 13 - Property (Orange)
        "Pennsylvania RR",             // 14 - Railroad
        "St. James Place",             // 15 - Property (Orange)
        "Community Chest",             // 16 - Community Chest
        "Comm. Place",                 // 17 - Property (Red)
        "B&O Railroad",                // 18 - Railroad
        "Park Place",                  // 19 - Property (Dark Blue)
        "Luxury Tax",                  // 20 - Tax (-$100)
        "Boardwalk",                   // 21 - Property (Dark Blue)
        "Community Chest",             // 22 - Community Chest
        "Utility",                     // 23 - Utility
        "Ventnor Ave",                 // 24 - Property (Light Blue)
        "Kentucky Avenue",             // 25 - Property (Pink)
        "Chance",                      // 26 - Chance
        "Indiana Avenue",              // 27 - Property (Orange)
        "Illinois Ave",                // 28 - Property (Red)
        "B. & O. Railroad",            // 29 - Railroad
        "Atlantic Avenue",             // 30 - Property (Pink)
        "North Carolina Ave",          // 31 - Property (Orange)
        "Community Chest",             // 32 - Community Chest
        "Pennsylvania Ave",            // 33 - Property (Red)
        "Short Line",                  // 34 - Railroad
        "Chance",                      // 35 - Chance
        "Park Place",                  // 36 - Property (Dark Blue)
        "Luxury Tax",                  // 37 - Tax (-$100)
        "Boardwalk"                    // 38 - Property (Dark Blue)
    };

    private List<Square> squares;
    final ChanceDeck chanceDeck;
    final CommunityChestDeck communityChestDeck;
   
    // Tracking data structures
    public int totalMoves = 0;
    public int[] landingCounts;  // One counter per square (40 elements)

    /**
     * Constructor - initializes the board with all squares and decks.
     */
    public MonopolyBoard() {
        this.squares = new ArrayList<>();
        this.landingCounts = new int[40];
       
        for (int i = 0; i < SQUARE_NAMES.length; i++) {
            SquareType type = classifySquare(SQUARE_NAMES[i]);
            squares.add(new Square(i, SQUARE_NAMES[i], type));
        }

        // Initialize decks with classic card distributions
        this.chanceDeck = new ChanceDeck();
        this.communityChestDeck = new CommunityChestDeck();
    }

    /**
     * Classify a square by its type based on name.
     */
    private SquareType classifySquare(String name) {
        if (name.equals("GO")) {
            return SquareType.GO;
        } else if (name.equals("Income Tax") || name.equals("Luxury Tax")) {
            return SquareType.TAX;
        } else if (name.contains("RR") || name.contains("Railroad")) {
            return SquareType.RAILROAD;
        } else if (name.equals("Electric Company") || name.equals("Utility")) {
            return SquareType.UTILITY;
        } else if (name.equals("Go to Jail")) {
            return SquareType.GO_TO_JAIL;
        } else if (name.equals("Chance")) {
            return SquareType.CHANCE;
        } else if (name.equals("Community Chest")) {
            return SquareType.COMMUNITY_CHEST;
        } else {
            // Default to PROPERTY for all other squares
            return SquareType.PROPERTY;
        }
    }

    /**
     * Get a square by its index (0-39).
     */
    public Square getSquare(int index) {
        if (index >= 0 && index < squares.size()) {
            return squares.get(index);
        }
        return null;
    }

    /**
     * Get the total number of squares.
     */
    public int getSquaresCount() {
        return squares.size();
    }

    @Override
    public String toString() {
        return "MonopolyBoard{" +
               "squares=" + squares.size() +
               ", totalMoves=" + totalMoves +
               '}';
    }
}

// 
// Turn and Movement
// 

class DiceRoll {
    private int die1;
    private int die2;
    public int total;

    /**
     * Constructor - rolls two dice.
     */
    public DiceRoll() {
        this.die1 = (int) (Math.random() * 6) + 1;
        this.die2 = (int) (Math.random() * 6) + 1;
        this.total = die1 + die2;
    }

    /**
     * Check if the roll is doubles.
     */
    public boolean isDoubles() {
        return die1 == die2;
    }

    @Override
    public String toString() {
        return "DiceRoll(" + die1 + ", " + die2 + ")=" + total;
    }
}

class Player {
    private String name;
    public int position = 0;      // Current position (0-39)
    public int consecutiveDoubles = 0;
    public boolean sentToJailThisTurn = false;

    /**
     * Constructor.
     */
    public Player(String name) {
        this.name = name;
    }

    /**
     * Reset player state for a new turn.
     */
    public void resetTurn() {
        this.consecutiveDoubles = 0;
        this.sentToJailThisTurn = false;
    }

    @Override
    public String toString() {
        return "Player{name='" + name + "', position=" + position +
               ", consecutiveDoubles=" + consecutiveDoubles + "}";
    }

	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}
}

class MonopolyTurnEngine {
    private final MonopolyBoard board;

    /**
     * Constructor.
     */
    public MonopolyTurnEngine(MonopolyBoard board) {
        this.board = board;
    }

    /**
     * Roll two dice and return the result.
     */
    public DiceRoll rollDice() {
        return new DiceRoll();
    }

    /**
     * Move a player forward by the specified number of spaces.
     * Handles wrap-around using modulo arithmetic.
     *
     * @param player The player to move
     * @param steps Number of spaces to move (can be negative)
     * @return Final position after movement (0-39), or -1 if sent to Jail
     */
    public int movePlayer(Player player, int steps) {
        // Handle wrap-around
        int currentPos = player.position;

        for (int i = 0; i < steps; i++) {
            currentPos = (currentPos + 1) % 40;
        }

        return currentPos;
    }

    /**
     * Handle landing on Go to Jail square.
     */
    public void handleGoToJail(Player player) {
        player.position = -1;  // Position -1 indicates jail
        player.sentToJailThisTurn = true;
       
        // Update landing count for the special Go to Jail action
        board.landingCounts[39]++;  // Boardwalk (last square) as proxy
    }

    /**
     * Handle all effects of landing on a square.
     */
    public void handleSquare(Player player, int finalPosition) {
        Square square = board.getSquare(finalPosition);

        if (square == null) {
            return;
        }

        // Track landing count for this square
        board.landingCounts[finalPosition]++;

        // Handle special squares
        if (square.getType() == SquareType.GO_TO_JAIL) {
            handleGoToJail(player);
            return;
        } else if (square.getType() == SquareType.CHANCE) {
            String card = board.chanceDeck.draw();
            if (card != null) {
                processChanceCard(card, player);
            }
        } else if (square.getType() == SquareType.COMMUNITY_CHEST) {
            String card = board.communityChestDeck.draw();
            if (card != null) {
                processCommunityChestCard(card, player);
            }
        }
    }

    /**
     * Chance card and update player state.
     */
    private void processChanceCard(String cardText, Player player) {
        System.out.println("  " + player.getName() + " drew Chance: " + cardText);

        String action = cardText.toLowerCase();

        if (action.contains("go to jail")) {
            handleGoToJail(player);
        } else if (action.contains("advance to go") ||
                   (action.contains("$200") && action.contains("collect"))) {
            player.position = 0;
        } else if (action.contains("bank error") && action.contains("collect")) {
            // Collect $200 (money not tracked per requirements)
        } else if (action.contains("doctor's fees") ||
                   action.contains("hospital bills") ||
                   action.contains("pay")) {
            // Pay money (not tracked per requirements)
        } else if (action.contains("from sale of stock")) {
            // Collect $50
        } else if (action.contains("go back 3 spaces")) {
            player.position = movePlayer(player, -3);
        } else if (action.contains("get out of jail free")) {
            // Card is kept (not discarded per classic rules)
        } else if (action.contains("birthday") || action.contains("collect $10 from each player")) {
            // Collect money (not tracked)
        } else if (action.contains("income tax refund") ||
                   (action.contains("$50") && action.contains("refund"))) {
            // Collect money
        } else if (action.contains("community chest day")) {
            // Collect $50
        } else if (action.contains("life insurance")) {
            // Collect $100
        } else if (action.contains("school taxes") ||
                   (action.contains("$150") && action.contains("taxes"))) {
            // Pay money
        } else if (action.contains("speeding fine")) {
            // Pay $50
        } else if (action.contains("trip to reading railroad")) {
            // Go to Reading Railroad (index 5)
            player.position = 5;
        }
    }

    /**
     * Community Chest card and update player state.
     */
    private void processCommunityChestCard(String cardText, Player player) {
        System.out.println("  " + player.getName() + " drew Community Chest: " + cardText);

        String action = cardText.toLowerCase();

        if (action.contains("go to jail")) {
            handleGoToJail(player);
        } else if (action.contains("advance to go") ||
                   (action.contains("$200") && action.contains("collect"))) {
            player.position = 0;
        } else if (action.contains("bank error") && action.contains("collect")) {
            // Collect $200 (money not tracked per requirements)
        } else if (action.contains("doctor's fees") ||
                   action.contains("hospital bills") ||
                   action.contains("pay")) {
            // Pay money (not tracked per requirements)
        } else if (action.contains("from sale of stock")) {
            // Collect $50
        } else if (action.contains("go back 3 spaces")) {
            player.position = movePlayer(player, -3);
        } else if (action.contains("get out of jail free")) {
            // Card is kept (not discarded per classic rules)
        } else if (action.contains("birthday") || action.contains("collect $10 from each player")) {
            // Collect money (not tracked)
        } else if (action.contains("income tax refund") ||
                   (action.contains("$50") && action.contains("refund"))) {
            // Collect money
        } else if (action.contains("community chest day")) {
            // Collect $50
        } else if (action.contains("life insurance")) {
            // Collect $100
        } else if (action.contains("school taxes") ||
                   (action.contains("$150") && action.contains("taxes"))) {
            // Pay money
        } else if (action.contains("speeding fine")) {
            // Pay $50
        } else if (action.contains("trip to reading railroad")) {
            // Go to Reading Railroad (index 5)
            player.position = 5;
        }
    }

    /**
     * Simulate one complete player turn under classic rules.
     *
     * @param player The player whose turn is being simulated
     * @return Final position (0-39) after all movement and effects are resolved,
     *         or -1 if sent to Jail
     */
    public int completeTurn(Player player) {
        // Reset player state for new turn
        player.resetTurn();

        System.out.println("\n--- " + player.getName() + "'s Turn ---");

        while (true) {  // Continue until not on doubles or jail
            // Roll dice
            DiceRoll roll = rollDice();
            System.out.println("Rolled: " + roll);

            // Check for consecutive doubles
            if (roll.isDoubles()) {
                player.consecutiveDoubles++;
                System.out.println("  Consecutive doubles: " + player.consecutiveDoubles);

                if (player.consecutiveDoubles >= 3) {
                    System.out.println("  " + player.getName() +
                                     " rolled three doubles! Going to Jail!");
                    handleGoToJail(player);
                    return -1;  // Sent to jail
                }
            } else {
                player.consecutiveDoubles = 0;
            }

            // Move the player
            int finalPosition = movePlayer(player, roll.total);

            Square square = board.getSquare(finalPosition);
            System.out.println("  Moved " + roll.total +
                             " spaces. Now at position " + finalPosition + ": " +
                             (square != null ? square.getName() : "Unknown"));

            // Handle square effects (this may change position again)
            handleSquare(player, finalPosition);

            // Check if player was sent to Jail during this turn
            if (player.sentToJailThisTurn) {
                System.out.println("  " + player.getName() + " is in Jail!");
                return -1;
            }

            // If not doubles or we landed on Go to Jail, turn ends
            if (!roll.isDoubles()) {
                break;
            }
        }

        return player.position;
    }
}

// 
// Main
//

public class Monopoly {
    public static void main(String[] args) {
        System.out.println("----------");
        System.out.println("Monopoly");
        System.out.println("----------");

        // Create board and initialize decks
        MonopolyBoard board = new MonopolyBoard();
        MonopolyTurnEngine engine = new MonopolyTurnEngine(board);

        // Display board info
        System.out.println("\nBoard initialized with " + board.getSquaresCount() + " squares");
        System.out.println("Total moves: " + board.totalMoves);

        // Show first few squares
        System.out.println("\nFirst 10 squares:");
        for (int i = 0; i < Math.min(10, board.getSquaresCount()); i++) {
            Square square = board.getSquare(i);
            if (square != null) {
                System.out.println("  [" + i + "] " + square.getName() +
                                 " (" + square.getType() + ")");
            }
        }

        // Create a player and simulate some turns
        Player player = new Player("Player 1");

        System.out.println("---------");
        System.out.println("Turns:");
        System.out.println("----------");

        for (int turnNum = 0; turnNum < 5; turnNum++) {
            int finalPos = engine.completeTurn(player);
            board.totalMoves++;

            if (finalPos == -1) {
                System.out.println("Turn " + (turnNum + 1) + ": Player sent to Jail");
            } else {
                Square square = board.getSquare(finalPos);
                System.out.println("Turn " + (turnNum + 1) +
                                 ": Landed on " +
                                 (square != null ? square.getName() : "Unknown") +
                                 " (position " + finalPos + ")");
            }
        }

        // Display landing stats
        System.out.println("-------");
        System.out.println("Landed Spot:");
        System.out.println("------");

        for (int i = 0; i < board.landingCounts.length; i++) {
            if (board.landingCounts[i] > 0) {
                Square square = board.getSquare(i);
                if (square != null) {
                    System.out.println("Square " + i + ": " +
                                     square.getName() + " - Landed " +
                                     board.landingCounts[i] + " times");
                }
            }
        }

        // Display deck status
        System.out.println("\nDeck Status:");
        System.out.println("Chance Deck: " + (board.chanceDeck.isEmpty() ? 0 : ">0") +
                         " cards remaining");
        System.out.println("Community Chest Deck: " +
                         (board.communityChestDeck.isEmpty() ? 0 : ">0") +
                         " cards remaining");

        System.out.println("------------");
        System.out.println("Board Done!");
        System.out.println("Total Moves: " + board.totalMoves);
        System.out.println("------------");
    }
}
