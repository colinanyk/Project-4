package Monolopy;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Random;

public class MonopolyTurnEngine {
    private static final int BOARD_SIZE = 40;

    private final MonopolyBoard board;
    private final JailStrategy jailStrategy;
    private final Random random;
    private final PrintStream output;

    public MonopolyTurnEngine(MonopolyBoard board) {
        this(board, JailStrategy.A);
    }

    public MonopolyTurnEngine(MonopolyBoard board, JailStrategy jailStrategy) {
        this(board, jailStrategy, new Random(), System.out);
    }

    public MonopolyTurnEngine(
            MonopolyBoard board, JailStrategy jailStrategy, Random random, PrintStream output) {
        if (jailStrategy == null) {
            throw new IllegalArgumentException("Jail strategy must not be null");
        }
        this.board = board;
        this.jailStrategy = jailStrategy;
        this.random = Objects.requireNonNull(random, "Random source must not be null");
        this.output = Objects.requireNonNull(output, "Output must not be null");
    }

    public DiceRoll rollDice() {
        return new DiceRoll(random);
    }

    public int movePlayer(Player player, int steps) {
        return Math.floorMod(player.getPosition() + steps, BOARD_SIZE);
    }

    public void handleGoToJail(Player player) {
        player.sendToJail();
    }

    public void handleSquare(Player player, int finalPosition) {
        Square square = board.getSquare(finalPosition);
        if (square == null) {
            return;
        }

        if (square.getType() == SquareType.GO_TO_JAIL) {
            handleGoToJail(player);
        } else if (square.getType() == SquareType.CHANCE) {
            ChanceDeck deck = board.getChanceDeck();
            MonopolyCard card = deck.draw();
            if (card != null) {
                processCard(card, player, deck, "Chance");
            }
        } else if (square.getType() == SquareType.COMMUNITY_CHEST) {
            CommunityChestDeck deck = board.getCommunityChestDeck();
            MonopolyCard card = deck.draw();
            if (card != null) {
                processCard(card, player, deck, "Community Chest");
            }
        }
    }

    void processCard(
            MonopolyCard card, Player player, CardDeck deck, String deckName) {
        output.println("  " + player.getName() + " drew " + deckName + ": "
                + card.description());

        switch (card.effect()) {
            case ADVANCE_TO -> advanceFromCard(player, card.destination());
            case ADVANCE_TO_NEAREST_RAILROAD ->
                    advanceToNearest(player, SquareType.RAILROAD);
            case ADVANCE_TO_NEAREST_UTILITY ->
                    advanceToNearest(player, SquareType.UTILITY);
            case MOVE_BACK -> advanceFromCard(player,
                    Math.floorMod(player.getPosition() - card.amount(), BOARD_SIZE));
            case GO_TO_JAIL -> handleGoToJail(player);
            case GET_OUT_OF_JAIL_FREE -> player.receiveGetOutOfJailFreeCard(card, deck);
            case COLLECT, PAY, COLLECT_FROM_EACH_PLAYER, PAY_EACH_PLAYER, REPAIRS -> {
                // Money and property are outside this simulator's tracked state.
            }
        }

        if (!card.isGetOutOfJailFree()) {
            deck.discard(card);
        }
    }

    private void advanceFromCard(Player player, int destination) {
        player.moveTo(destination);
        handleSquare(player, destination);
    }

    private void advanceToNearest(Player player, SquareType type) {
        int position = player.getPosition();
        for (int step = 1; step <= BOARD_SIZE; step++) {
            int destination = (position + step) % BOARD_SIZE;
            Square square = board.getSquare(destination);
            if (square != null && square.getType() == type) {
                advanceFromCard(player, destination);
                return;
            }
        }
    }

    public int completeTurn(Player player) {
        player.resetTurn();
        output.println("\n--- " + player.getName() + "'s Turn ---");

        DiceRoll jailExitRoll = null;
        if (player.isJailed()) {
            if (player.useGetOutOfJailFreeCard()) {
                output.println("  " + player.getName() + " used a Get Out of Jail Free card.");
            } else if (jailStrategy == JailStrategy.B && player.getJailAttempts() < 3) {
                DiceRoll attempt = rollDice();
                player.recordJailAttempt();
                output.println("  Jail attempt " + player.getJailAttempts() + ": " + attempt);
                if (!attempt.isDoubles()) {
                    return finishTurn(player);
                }
                player.leaveJail();
                jailExitRoll = attempt;
            } else {
                player.leaveJail();
                output.println("  " + player.getName() + " pays $50 and leaves Jail.");
            }
        }

        while (true) {
            boolean exitingOnDoubles = jailExitRoll != null;
            DiceRoll roll = exitingOnDoubles ? jailExitRoll : rollDice();
            jailExitRoll = null;
            output.println("Rolled: " + roll);

            if (roll.isDoubles() && !exitingOnDoubles) {
                player.recordDoubles();
                output.println("  Consecutive doubles: " + player.getConsecutiveDoubles());
                if (player.getConsecutiveDoubles() >= 3) {
                    output.println("  " + player.getName()
                            + " rolled three doubles! Going to Jail!");
                    handleGoToJail(player);
                    return finishTurn(player);
                }
            } else {
                player.resetConsecutiveDoubles();
            }

            int finalPosition = movePlayer(player, roll.getTotal());
            Square square = board.getSquare(finalPosition);
            output.println("  Moved " + roll.getTotal()
                    + " spaces. Now at position " + finalPosition + ": "
                    + (square != null ? square.getName() : "Unknown"));

            player.moveTo(finalPosition);
            handleSquare(player, finalPosition);

            if (player.wasSentToJailThisTurn()) {
                output.println("  " + player.getName() + " is in Jail!");
                return finishTurn(player);
            }
            if (!roll.isDoubles() || exitingOnDoubles) {
                break;
            }
        }

        return finishTurn(player);
    }

    private int finishTurn(Player player) {
        player.resetConsecutiveDoubles();
        board.recordLanding(player.getPosition());
        board.recordMove();
        return player.getPosition();
    }
}
