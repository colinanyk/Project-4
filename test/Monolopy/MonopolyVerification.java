package Monolopy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MonopolyVerification {
    private MonopolyVerification() {}

    public static void main(String[] args) {
        verifyBoard();
        verifyLandingCounters();
        verifyDiceAndMovement();
        verifyConsecutiveDoubles();
        verifyCommunityChestMovement();
        verifyJailEntry();
        verifyCompleteTurn();
        verifyDeck(new ChanceDeck());
        verifyDeck(new CommunityChestDeck());
        verifyGetOutOfJailFreeTracking();
        System.out.println("All Monopoly verification checks passed.");
    }

    private static void verifyBoard() {
        MonopolyBoard board = new MonopolyBoard();
        check(board.getSquaresCount() == 40, "Board must contain 40 squares");
        for (int i = 0; i < 40; i++) {
            Square square = board.getSquare(i);
            check(square != null && square.getIndex() == i,
                    "Board index must match square position " + i);
        }
        checkSquare(board, 0, "Go", SquareType.GO);
        checkSquare(board, 10, "Jail / Just Visiting", SquareType.JAIL);
        checkSquare(board, 20, "Free Parking", SquareType.SPECIAL);
        checkSquare(board, 30, "Go To Jail", SquareType.GO_TO_JAIL);
        checkSquare(board, 39, "Boardwalk", SquareType.PROPERTY);
    }

    private static void checkSquare(
            MonopolyBoard board, int index, String name, SquareType type) {
        Square square = board.getSquare(index);
        check(square.getName().equals(name) && square.getType() == type,
                "Unexpected square at index " + index);
    }

    private static void verifyLandingCounters() {
        MonopolyBoard board = new MonopolyBoard();
        board.recordLanding(0);
        board.recordLanding(0);
        board.recordLanding(39);
        board.recordLanding(-1);
        board.recordLanding(40);
        board.recordMove();

        check(board.getSquare(0).getLandingCount() == 2, "Landing count must increment");
        check(board.getSquare(39).getLandingCount() == 1, "Last square count must increment");
        check(board.getLandingCounts().length == 40, "Expected 40 landing counters");

        board.resetCounters();
        check(board.getSquare(0).getLandingCount() == 0, "Square count must reset");
        check(board.getSquare(39).getLandingCount() == 0, "Last square count must reset");
        check(board.getTotalMoves() == 0, "Move count must reset");

        board.recordLanding(0);
        check(board.getSquare(0).getLandingCount() == 1,
                "Counter must increment normally after reset");
    }

    private static void verifyDiceAndMovement() {
        MonopolyTurnEngine engine = new MonopolyTurnEngine(new MonopolyBoard());
        for (int i = 0; i < 1_000; i++) {
            DiceRoll roll = new DiceRoll();
            check(roll.getDie1() >= 1 && roll.getDie1() <= 6, "Die 1 must be in range 1–6");
            check(roll.getDie2() >= 1 && roll.getDie2() <= 6, "Die 2 must be in range 1–6");
            check(roll.getTotal() == roll.getDie1() + roll.getDie2(), "Dice total is incorrect");
            check(roll.isDoubles() == (roll.getDie1() == roll.getDie2()),
                    "Doubles detection is incorrect");
        }

        Player player = new Player("verification");
        player.moveTo(38);
        check(engine.movePlayer(player, 5) == 3, "Forward movement must wrap around");
        player.moveTo(2);
        check(engine.movePlayer(player, -5) == 37, "Backward movement must wrap around");
        DiceRoll roll = new DiceRoll();
        player.moveTo(0);
        check(engine.movePlayer(player, roll.getTotal()) == roll.getTotal(),
                "Movement must use the dice total");
        expectIllegalArgument(() -> new DiceRoll(0, 6), "Invalid die value must be rejected");
        expectIllegalArgument(() -> new DiceRoll(1, 7), "Invalid die value must be rejected");
    }

    private static void verifyConsecutiveDoubles() {
        MonopolyBoard extraRollBoard = new MonopolyBoard();
        ScriptedTurnEngine extraRollEngine = new ScriptedTurnEngine(
                extraRollBoard,
                List.of(new DiceRoll(2, 2), new DiceRoll(3, 3), new DiceRoll(1, 2))
        );
        Player extraRollPlayer = new Player("extra-roll");
        int finalPosition = extraRollEngine.completeTurn(extraRollPlayer);
        check(extraRollEngine.getRollCount() == 3,
                "Doubles on roll one and two must each grant another roll");
        check(finalPosition == 13 && extraRollPlayer.getPosition() == 13,
                "Player must move by all three rolls in the turn");
        check(extraRollPlayer.getConsecutiveDoubles() == 0,
                "Doubles counter must reset when the turn ends");
        checkFinalLanding(extraRollBoard, 13, 1);

        MonopolyBoard jailBoard = new MonopolyBoard();
        ScriptedTurnEngine jailEngine = new ScriptedTurnEngine(
                jailBoard,
                List.of(new DiceRoll(2, 2), new DiceRoll(3, 3), new DiceRoll(4, 4))
        );
        Player jailedPlayer = new Player("third-double");
        int jailResult = jailEngine.completeTurn(jailedPlayer);
        check(jailResult == Player.JAIL_POSITION, "Third consecutive double must end the turn in jail");
        check(jailEngine.getRollCount() == 3, "Turn must end immediately on the third double");
        check(jailedPlayer.getPosition() == Player.JAIL_POSITION
                        && jailedPlayer.isJailed() && jailedPlayer.wasSentToJailThisTurn(),
                "Third double must send the player directly to jail");
        check(jailedPlayer.getConsecutiveDoubles() == 0,
                "Doubles counter must reset after the third-double jail event");
        check(jailBoard.getSquare(18).getLandingCount() == 0,
                "Player must not move normally on the third double");
        checkFinalLanding(jailBoard, Player.JAIL_POSITION, 1);
    }

    private static void verifyCommunityChestMovement() {
        CommunityChestDeck deck = new CommunityChestDeck();
        List<MonopolyCard> cards = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            cards.add(deck.draw());
        }

        MonopolyCard advanceToGo = findCard(cards, CardEffect.ADVANCE_TO);
        MonopolyBoard goBoard = new MonopolyBoard();
        MonopolyTurnEngine goEngine = new MonopolyTurnEngine(goBoard);
        Player goPlayer = new Player("advance-to-go");
        goPlayer.moveTo(17);
        goEngine.processCard(advanceToGo, goPlayer, deck, "Community Chest");
        check(goPlayer.getPosition() == 0, "Advance to Go must move player to Go");
        check(goBoard.getSquare(0).getLandingCount() == 0,
                "Card resolution must defer counting until the end of the turn");

        MonopolyCard goToJail = findCard(cards, CardEffect.GO_TO_JAIL);
        MonopolyBoard jailBoard = new MonopolyBoard();
        MonopolyTurnEngine jailEngine = new MonopolyTurnEngine(jailBoard);
        Player jailedPlayer = new Player("go-to-jail");
        jailedPlayer.moveTo(17);
        jailEngine.processCard(goToJail, jailedPlayer, deck, "Community Chest");
        check(jailedPlayer.getPosition() == Player.JAIL_POSITION
                        && jailedPlayer.isJailed() && jailedPlayer.wasSentToJailThisTurn(),
                "Go to Jail must send player to jail");
        check(jailBoard.getSquare(10).getLandingCount() == 0,
                "Jail card resolution must defer counting until the end of the turn");

        MonopolyCard nonMovement = findCard(cards, CardEffect.COLLECT);
        MonopolyBoard nonMovementBoard = new MonopolyBoard();
        MonopolyTurnEngine nonMovementEngine = new MonopolyTurnEngine(nonMovementBoard);
        Player stationaryPlayer = new Player("non-movement");
        stationaryPlayer.moveTo(17);
        nonMovementEngine.processCard(
                nonMovement, stationaryPlayer, new CommunityChestDeck(), "Community Chest");
        check(stationaryPlayer.getPosition() == 17,
                "A non-movement card must leave the player's position unchanged");
    }

    private static MonopolyCard findCard(List<MonopolyCard> cards, CardEffect effect) {
        return cards.stream()
                .filter(card -> card.effect() == effect)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing card effect " + effect));
    }

    private static void verifyJailEntry() {
        MonopolyBoard board = new MonopolyBoard();
        ScriptedTurnEngine engine = new ScriptedTurnEngine(
                board, List.of(new DiceRoll(1, 1)));
        Player player = new Player("go-to-jail-square");
        player.moveTo(28);
        check(engine.completeTurn(player) == Player.JAIL_POSITION,
                "Go to Jail square must move player to square 10");
        check(player.isJailed() && player.wasSentToJailThisTurn(),
                "Go to Jail square must set jail state");
        check(player.getConsecutiveDoubles() == 0 && engine.getRollCount() == 1,
                "Jail entry must reset doubles and prevent an extra roll");
        check(board.getSquare(Player.JAIL_POSITION).getLandingCount() == 1,
                "Jail entry must record arrival at square 10");
        check(engine.completeTurn(player) == Player.JAIL_POSITION && player.isJailed(),
                "Jail status must persist across turns");
        check(!player.wasSentToJailThisTurn() && engine.getRollCount() == 1,
                "New turn must clear the entry flag without rolling or clearing jail status");
        checkFinalLanding(board, Player.JAIL_POSITION, 2);

        Player visitor = new Player("just-visiting");
        ScriptedTurnEngine visitorEngine = new ScriptedTurnEngine(
                new MonopolyBoard(), List.of(new DiceRoll(1, 2)));
        visitor.moveTo(7);
        check(visitorEngine.completeTurn(visitor) == Player.JAIL_POSITION,
                "Normal movement may land on Jail / Just Visiting");
        check(!visitor.isJailed() && !visitor.wasSentToJailThisTurn(),
                "Just Visiting must not set jail state");

        ChanceDeck chanceDeck = new ChanceDeck();
        List<MonopolyCard> chanceCards = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            chanceCards.add(chanceDeck.draw());
        }
        Player chancePlayer = new Player("chance-jail");
        chancePlayer.recordDoubles();
        MonopolyBoard chanceBoard = new MonopolyBoard();
        new MonopolyTurnEngine(chanceBoard).processCard(
                findCard(chanceCards, CardEffect.GO_TO_JAIL),
                chancePlayer, chanceDeck, "Chance");
        check(chancePlayer.isJailed()
                        && chancePlayer.getPosition() == Player.JAIL_POSITION
                        && chancePlayer.wasSentToJailThisTurn()
                        && chancePlayer.getConsecutiveDoubles() == 0,
                "Chance jail card must set location, jail status, and reset doubles");
    }

    private static void verifyCompleteTurn() {
        MonopolyCard backThree = new MonopolyCard(
                "TEST_BACK", "Go back 3 spaces", CardEffect.MOVE_BACK, 3, -1);
        MonopolyCard advanceGo = new MonopolyCard(
                "TEST_GO", "Advance to Go", CardEffect.ADVANCE_TO, 200, 0);
        MonopolyBoard chainBoard = boardWithCards(backThree, advanceGo);
        Player chainPlayer = new Player("chained-cards");
        chainPlayer.moveTo(31);
        ScriptedTurnEngine chainEngine = new ScriptedTurnEngine(
                chainBoard, List.of(new DiceRoll(2, 3)));
        check(chainEngine.completeTurn(chainPlayer) == 0,
                "Chance at 36 must move back to Chest at 33 and resolve Advance to Go");
        checkFinalLanding(chainBoard, 0, 1);
        check(chainBoard.getChanceDeck().getDiscardCount() == 1
                        && chainBoard.getCommunityChestDeck().getDiscardCount() == 1,
                "Both cards in a chained turn must be discarded");

        MonopolyCard jailCard = new MonopolyCard(
                "TEST_JAIL", "Go to Jail", CardEffect.GO_TO_JAIL, 0, -1);
        MonopolyBoard jailBoard = boardWithCards(backThree, jailCard);
        Player jailPlayer = new Player("chained-jail");
        jailPlayer.moveTo(32);
        ScriptedTurnEngine jailEngine = new ScriptedTurnEngine(
                jailBoard, List.of(new DiceRoll(2, 2)));
        check(jailEngine.completeTurn(jailPlayer) == Player.JAIL_POSITION
                        && jailPlayer.isJailed() && jailEngine.getRollCount() == 1,
                "Chained jail card must end a doubles turn without an extra roll");
        checkFinalLanding(jailBoard, Player.JAIL_POSITION, 1);

        MonopolyCard collect = new MonopolyCard(
                "TEST_COLLECT", "Collect $200", CardEffect.COLLECT, 200, -1);
        MonopolyBoard stationaryBoard = boardWithCards(backThree, collect);
        Player stationaryPlayer = new Player("stationary-card");
        ScriptedTurnEngine stationaryEngine = new ScriptedTurnEngine(
                stationaryBoard, List.of(new DiceRoll(1, 1), new DiceRoll(1, 2)));
        check(stationaryEngine.completeTurn(stationaryPlayer) == 5,
                "Non-movement Chest card must allow doubles roll to continue from square 2");
        checkFinalLanding(stationaryBoard, 5, 1);
    }

    private static MonopolyBoard boardWithCards(MonopolyCard chance, MonopolyCard chest) {
        return new MonopolyBoard() {
            private final ChanceDeck chanceDeck = new ChanceDeck() {
                @Override
                public MonopolyCard draw() {
                    return chance;
                }
            };
            private final CommunityChestDeck chestDeck = new CommunityChestDeck() {
                @Override
                public MonopolyCard draw() {
                    return chest;
                }
            };

            @Override
            public ChanceDeck getChanceDeck() {
                return chanceDeck;
            }

            @Override
            public CommunityChestDeck getCommunityChestDeck() {
                return chestDeck;
            }
        };
    }

    private static void checkFinalLanding(MonopolyBoard board, int position, int turns) {
        int total = 0;
        int[] counts = board.getLandingCounts();
        for (int i = 0; i < counts.length; i++) {
            total += counts[i];
            check(counts[i] == (i == position ? turns : 0),
                    "Only the final square must be counted at index " + i);
        }
        check(total == turns && board.getTotalMoves() == turns,
                "Landing totals and simulation progress must equal completed turns");
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void verifyDeck(CardDeck deck) {
        check(deck.size() == 16, "Each deck must start with 16 cards");
        Set<String> identifiers = new HashSet<>();
        List<MonopolyCard> drawnCards = new ArrayList<>();

        for (int i = 0; i < 16; i++) {
            MonopolyCard card = deck.draw();
            check(card != null, "Drawing from a non-empty deck must return a card");
            check(identifiers.add(card.id()), "Card identifiers must be unique");
            check(card.effect() != null, "Every card must have an identifiable effect");
            drawnCards.add(card);
        }

        check(deck.isEmpty(), "Deck must be empty after 16 draws");
        check(deck.draw() == null, "Empty deck without discards must return null");
        for (MonopolyCard card : drawnCards) {
            deck.discard(card);
        }
        check(deck.getDiscardCount() == 16, "Discard pile must retain drawn cards");

        MonopolyCard reshuffledCard = deck.draw();
        check(reshuffledCard != null, "Drawing must reshuffle an exhausted deck");
        check(deck.size() == 15 && deck.getDiscardCount() == 0,
                "Reshuffle must move the discard pile back to the deck");
    }

    private static void verifyGetOutOfJailFreeTracking() {
        ChanceDeck deck = new ChanceDeck();
        MonopolyCard jailFreeCard = null;
        for (int i = 0; i < 16; i++) {
            MonopolyCard card = deck.draw();
            if (card.isGetOutOfJailFree()) {
                jailFreeCard = card;
            }
        }

        check(jailFreeCard != null, "Chance deck must include a Get Out of Jail Free card");
        Player player = new Player("verification");
        player.receiveGetOutOfJailFreeCard(jailFreeCard);
        check(player.getGetOutOfJailFreeCards().size() == 1,
                "Player must track the Get Out of Jail Free card separately");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class ScriptedTurnEngine extends MonopolyTurnEngine {
        private final List<DiceRoll> rolls;
        private int rollCount;

        private ScriptedTurnEngine(MonopolyBoard board, List<DiceRoll> rolls) {
            super(board);
            this.rolls = rolls;
        }

        @Override
        public DiceRoll rollDice() {
            if (rollCount >= rolls.size()) {
                throw new AssertionError("Turn continued beyond scripted dice rolls");
            }
            return rolls.get(rollCount++);
        }

        private int getRollCount() {
            return rollCount;
        }
    }
}
