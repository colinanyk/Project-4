package Monolopy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.io.OutputStream;
import java.io.PrintStream;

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
        verifyMovementAndSquareResolution();
        verifyDeck(new ChanceDeck());
        verifyDeck(new CommunityChestDeck());
        verifyGetOutOfJailFreeTracking();
        verifyStrategyA();
        verifyStrategyB();
        verifySimulationRunner();
        verifyResetAndIndependentRuns();
        verifyRepeatedDeckExhaustion();
        verifySimulationProgress();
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
        player.resetTurn();
        check(player.isJailed() && player.getPosition() == Player.JAIL_POSITION,
                "Resetting turn state must preserve jail status before the exit decision");
        check(!player.wasSentToJailThisTurn(),
                "Resetting turn state must clear the jail-entry flag");
        checkFinalLanding(board, Player.JAIL_POSITION, 1);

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

    private static void verifyMovementAndSquareResolution() {
        for (int[] movement : new int[][] {{0, 3}, {38, 1}, {17, 20}, {1, 4},
                {35, 38}, {2, 5}, {9, 12}, {36, 39}}) {
            MonopolyBoard board = new MonopolyBoard();
            Player player = new Player("movement-and-passive-square");
            player.moveTo(movement[0]);
            ScriptedTurnEngine engine = new ScriptedTurnEngine(
                    board, List.of(new DiceRoll(1, 2)));
            check(engine.completeTurn(player) == movement[1] && !player.isJailed(),
                    "Normal movement or passive square changed the expected destination");
            checkFinalLanding(board, movement[1], 1);
        }

        ChanceDeck chanceDeck = new ChanceDeck();
        CommunityChestDeck chestDeck = new CommunityChestDeck();
        for (int i = 0; i < 16; i++) {
            MonopolyCard chance = chanceDeck.draw();
            MonopolyCard chest = chestDeck.draw();
            verifyCardTurn(chance, true, 7);
            verifyCardTurn(chest, false, 17);
            if (chance.effect() == CardEffect.ADVANCE_TO_NEAREST_RAILROAD
                    || chance.effect() == CardEffect.ADVANCE_TO_NEAREST_UTILITY) {
                verifyCardTurn(chance, true, 22);
                verifyCardTurn(chance, true, 36);
            }
        }
        System.out.println("PASS: regular movement, wraparound, passive squares, and all 32 card effects.");
    }

    private static void verifyCardTurn(MonopolyCard card, boolean chance, int origin) {
        int expected = switch (card.effect()) {
            case ADVANCE_TO -> card.destination();
            case MOVE_BACK -> Math.floorMod(origin - card.amount(), 40);
            case GO_TO_JAIL -> Player.JAIL_POSITION;
            case ADVANCE_TO_NEAREST_RAILROAD -> switch (origin) {
                case 7 -> 15;
                case 22 -> 25;
                case 36 -> 5;
                default -> throw new AssertionError("Unexpected card origin");
            };
            case ADVANCE_TO_NEAREST_UTILITY -> origin == 22 ? 28 : 12;
            default -> origin;
        };
        MonopolyBoard board = boardWithCards(card, card);
        Player player = new Player(card.id() + "-resolution");
        player.moveTo(origin - 3);
        ScriptedTurnEngine engine = new ScriptedTurnEngine(
                board, List.of(new DiceRoll(1, 2)));
        check(engine.completeTurn(player) == expected,
                "Incorrect movement for " + card.id() + " from " + origin);
        check(player.isJailed() == (card.effect() == CardEffect.GO_TO_JAIL),
                "Incorrect jail status for " + card.id());
        checkFinalLanding(board, expected, 1);
        CardDeck deck = chance ? board.getChanceDeck() : board.getCommunityChestDeck();
        check(deck.getDiscardCount() == (card.isGetOutOfJailFree() ? 0 : 1),
                "Incorrect discard behavior for " + card.id());
        check(player.getGetOutOfJailFreeCards().size() == (card.isGetOutOfJailFree() ? 1 : 0),
                "Incorrect held-card behavior for " + card.id());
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
        MonopolyBoard board = new MonopolyBoard();
        Player player = new Player("verification");
        acquireJailFreeCard(board, player, board.getChanceDeck(), "Chance");
        acquireJailFreeCard(board, player, board.getCommunityChestDeck(), "Community Chest");
        check(player.getGetOutOfJailFreeCards().size() == 2,
                "Player must track one jail-free card from each deck");
        check(!player.useGetOutOfJailFreeCard(), "A visiting player must not use a jail-free card");
        check(board.getChanceDeck().getDiscardCount() == 15
                        && board.getCommunityChestDeck().getDiscardCount() == 15,
                "Held cards must not be discarded");
        expectIllegalArgument(
                () -> player.receiveGetOutOfJailFreeCard(
                        player.getGetOutOfJailFreeCards().get(0), board.getChanceDeck()),
                "Duplicate ownership must be rejected");

        player.sendToJail();
        ScriptedTurnEngine engine = new ScriptedTurnEngine(
                board, List.of(new DiceRoll(1, 2), new DiceRoll(1, 2)));
        check(engine.completeTurn(player) == 13 && !player.isJailed(),
                "Using a card must leave jail and allow normal movement in the same turn");
        check(player.getGetOutOfJailFreeCards().size() == 1
                        && board.getChanceDeck().getDiscardCount() == 16
                        && board.getCommunityChestDeck().getDiscardCount() == 15,
                "Used Chance card must return only to its original deck");
        player.sendToJail();
        check(engine.completeTurn(player) == 13 && !player.isJailed(),
                "Community Chest card must also allow jail exit and normal movement");
        check(player.getGetOutOfJailFreeCards().isEmpty()
                        && board.getCommunityChestDeck().getDiscardCount() == 16,
                "Used Community Chest card must return to its original deck");
        checkFinalLanding(board, 13, 2);
        check(!player.useGetOutOfJailFreeCard(), "A used card must not be usable again");
        verifyReturnedDeck(board.getChanceDeck());
        verifyReturnedDeck(board.getCommunityChestDeck());
    }

    private static void acquireJailFreeCard(
            MonopolyBoard board, Player player, CardDeck deck, String name) {
        int initialHandSize = player.getGetOutOfJailFreeCards().size();
        for (int i = 0; i < 16; i++) {
            MonopolyCard card = deck.draw();
            if (card.isGetOutOfJailFree()) {
                new MonopolyTurnEngine(board).processCard(card, player, deck, name);
            } else {
                deck.discard(card);
            }
            int heldCount = player.getGetOutOfJailFreeCards().size() - initialHandSize;
            check(deck.size() + deck.getDiscardCount() + heldCount == 16,
                    "Draw pile, discard pile, and held cards must total 16 during acquisition");
        }
    }

    private static void verifyReturnedDeck(CardDeck deck) {
        Set<String> ids = new HashSet<>();
        int jailFreeCount = 0;
        for (int i = 0; i < 16; i++) {
            MonopolyCard card = deck.draw();
            check(card != null && ids.add(card.id()),
                    "Returned deck must reshuffle with 16 unique cards");
            if (card.isGetOutOfJailFree()) {
                jailFreeCount++;
            }
        }
        check(jailFreeCount == 1, "Returned deck must contain exactly one jail-free card");
    }

    private static void verifyStrategyA() {
        MonopolyBoard board = new MonopolyBoard();
        Player player = new Player("strategy-a-payment");
        player.sendToJail();
        ScriptedTurnEngine engine = new ScriptedTurnEngine(
                board, List.of(new DiceRoll(1, 2)));
        check(engine.completeTurn(player) == 13 && !player.isJailed(),
                "Strategy A must assume payment and move on the next turn without a card");
        check(!player.wasSentToJailThisTurn() && engine.getRollCount() == 1,
                "Payment exit must reset jail-entry state and roll normally");
        checkFinalLanding(board, 13, 1);

        MonopolyCard advanceGo = new MonopolyCard(
                "TEST_GO", "Advance to Go", CardEffect.ADVANCE_TO, 200, 0);
        MonopolyBoard cardBoard = boardWithCards(advanceGo, advanceGo);
        Player cardPlayer = new Player("strategy-a-destination");
        cardPlayer.sendToJail();
        ScriptedTurnEngine cardEngine = new ScriptedTurnEngine(
                cardBoard, List.of(new DiceRoll(3, 4)));
        check(cardEngine.completeTurn(cardPlayer) == 0 && !cardPlayer.isJailed(),
                "Strategy A must resolve the destination card after leaving jail");
        checkFinalLanding(cardBoard, 0, 1);
        check(cardBoard.getCommunityChestDeck().getDiscardCount() == 1,
                "Destination card must be processed and discarded");
    }

    private static void verifySimulationRunner() {
        SimulationRunner runner = new SimulationRunner();
        expectIllegalArgument(() -> runner.run(null, 1000, 1, 42L),
                "Runner must reject missing strategy");
        expectIllegalArgument(() -> runner.run(JailStrategy.A, 0, 1, 42L),
                "Runner must reject zero turns");
        expectIllegalArgument(() -> runner.run(JailStrategy.A, 1000, 0, 42L),
                "Runner must reject zero runs");
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            for (JailStrategy strategy : JailStrategy.values()) {
                List<SimulationResult> results = runner.run(strategy, 1000, 3, 42L);
                check(results.equals(runner.run(strategy, 1000, 3, 42L)),
                        "Same seed and configuration must reproduce every result");
                check(results.size() == 3, "Runner must execute the configured run count");
                Set<Long> seeds = new HashSet<>();
                for (SimulationResult result : results) {
                    check(seeds.add(result.seed()), "Independent runs must use separate seeds");
                    check(result.equals(runner.runSingle(strategy, 1000,
                                    result.runNumber(), result.seed(), quiet)),
                            "Each batch run must match a fresh standalone simulation");
                }
                for (int turns : new int[] {1000, 10000, 100000, 1000000}) {
                    SimulationResult result = runner.run(strategy, turns, 1, 42L).get(0);
                    check(result.strategy() == strategy && result.turns() == turns
                                    && result.landingCounts().size() == 40
                                    && result.landingCounts().stream()
                                            .mapToInt(Integer::intValue).sum() == turns,
                            "Runner must support every required turn count and collect 40 counters");
                }
            }
        }
        check(runner.run(JailStrategy.A, 10, 1, null).size() == 1,
                "Runner must allow an omitted seed");
        System.out.println("PASS: runner configuration, independent runs, seeds, and all four turn counts for both strategies.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void verifyResetAndIndependentRuns() {
        MonopolyBoard board = new MonopolyBoard();
        Player player = new Player("reset-state");
        acquireJailFreeCard(board, player, board.getChanceDeck(), "Chance");
        player.sendToJail();
        player.recordJailAttempt();
        for (int index = 0; index < 40; index++) {
            board.recordLanding(index);
            board.recordLanding(index);
            board.recordMove();
        }
        int[] snapshot = board.getLandingCounts();
        snapshot[0] = 99;
        check(board.getSquare(0).getLandingCount() == 2,
                "Modifying a counter snapshot must not change board state");
        for (int reset = 0; reset < 2; reset++) {
            board.resetCounters();
            for (int count : board.getLandingCounts()) {
                check(count == 0, "Every square counter must reset to zero");
            }
            check(board.getTotalMoves() == 0, "Progress must reset to zero");
        }
        check(player.isJailed() && player.getJailAttempts() == 1
                        && player.getGetOutOfJailFreeCards().size() == 1,
                "Statistics reset must not alter player state");
        check(board.getChanceDeck().getDiscardCount() == 15,
                "Statistics reset must not alter decks");
        board.recordLanding(39);
        board.recordMove();
        checkFinalLanding(board, 39, 1);

        MonopolyBoard freshBoard = new MonopolyBoard();
        Player freshPlayer = new Player("independent-run");
        check(freshPlayer.getPosition() == 0 && !freshPlayer.isJailed()
                        && !freshPlayer.wasSentToJailThisTurn()
                        && freshPlayer.getJailAttempts() == 0
                        && freshPlayer.getConsecutiveDoubles() == 0
                        && freshPlayer.getGetOutOfJailFreeCards().isEmpty(),
                "Independent run must start with fresh player state");
        check(freshBoard.getTotalMoves() == 0
                        && freshBoard.getChanceDeck().size() == 16
                        && freshBoard.getCommunityChestDeck().size() == 16
                        && freshBoard.getChanceDeck().getDiscardCount() == 0
                        && freshBoard.getCommunityChestDeck().getDiscardCount() == 0,
                "Independent run must have zero progress and fresh decks");
        for (int count : freshBoard.getLandingCounts()) {
            check(count == 0, "Independent run must have zero landing counts");
        }
    }

    private static void verifyRepeatedDeckExhaustion() {
        for (CardDeck deck : List.of(new ChanceDeck(), new CommunityChestDeck())) {
            for (int cycle = 0; cycle < 20; cycle++) {
                Set<String> ids = new HashSet<>();
                List<MonopolyCard> drawn = new ArrayList<>();
                for (int i = 0; i < 16; i++) {
                    MonopolyCard card = deck.draw();
                    check(card != null && ids.add(card.id()),
                            "Each exhaustion cycle must draw 16 unique cards");
                    drawn.add(card);
                }
                check(deck.draw() == null, "Exhausted deck without discards must return null");
                for (MonopolyCard card : drawn) {
                    deck.discard(card);
                }
                check(deck.size() + deck.getDiscardCount() == 16,
                        "Repeated exhaustion must preserve the deck total");
            }
        }
    }

    private static void verifySimulationProgress() {
        for (JailStrategy strategy : JailStrategy.values()) {
            MonopolyBoard board = new MonopolyBoard();
            Player player = new Player("progress-" + strategy);
            List<DiceRoll> rolls = new ArrayList<>();
            for (int i = 0; i < 1_000; i++) {
                rolls.add(new DiceRoll(1, 2));
            }
            ScriptedTurnEngine engine = new ScriptedTurnEngine(board, strategy, rolls);
            int consecutiveJailedTurns = 0;
            for (int turn = 1; turn <= 1_000; turn++) {
                int position = engine.completeTurn(player);
                check(position >= 0 && position < 40 && position == player.getPosition(),
                        "Every completed turn must return a valid player position");
                consecutiveJailedTurns = player.isJailed() ? consecutiveJailedTurns + 1 : 0;
                check(consecutiveJailedTurns <= (strategy == JailStrategy.A ? 1 : 4),
                        "Player must not remain stuck in jail");
                int total = 0;
                for (int count : board.getLandingCounts()) {
                    check(count >= 0, "Landing counters must remain nonnegative");
                    total += count;
                }
                check(total == turn && board.getTotalMoves() == turn,
                        "Every turn must advance progress and record exactly one final landing");
                for (CardDeck deck : List.of(board.getChanceDeck(), board.getCommunityChestDeck())) {
                    String prefix = deck instanceof ChanceDeck ? "CHANCE_" : "CHEST_";
                    long held = player.getGetOutOfJailFreeCards().stream()
                            .filter(card -> card.id().startsWith(prefix)).count();
                    check(deck.size() + deck.getDiscardCount() + held == 16,
                            "Simulation must preserve each deck's 16-card total");
                }
            }
        }
        System.out.println("PASS: resets, independent state, 20 exhaustion cycles per deck, and 1,000 turns per strategy.");
    }

    private static void verifyStrategyB() {
        MonopolyBoard board = new MonopolyBoard();
        Player player = new Player("strategy-b-fourth-turn");
        player.sendToJail();
        ScriptedTurnEngine engine = new ScriptedTurnEngine(
                board, JailStrategy.B,
                List.of(new DiceRoll(1, 2), new DiceRoll(2, 3),
                        new DiceRoll(3, 4), new DiceRoll(1, 2)));
        for (int attempt = 1; attempt <= 3; attempt++) {
            check(engine.completeTurn(player) == 10 && player.isJailed(),
                    "Strategy B must remain jailed after failed attempt " + attempt);
            check(player.getJailAttempts() == attempt && engine.getRollCount() == attempt,
                    "Strategy B must make exactly one attempt per jail turn");
            checkFinalLanding(board, 10, attempt);
        }
        check(engine.completeTurn(player) == 13 && !player.isJailed(),
                "Strategy B must exit and move on the fourth turn");
        check(player.getJailAttempts() == 0 && engine.getRollCount() == 4,
                "Fourth-turn exit must reset attempts and roll once");
        check(board.getLandingCounts()[10] == 3 && board.getLandingCounts()[13] == 1
                        && board.getTotalMoves() == 4,
                "Strategy B must record all failed and successful turn landings");

        for (int successAttempt = 1; successAttempt <= 3; successAttempt++) {
            MonopolyBoard successBoard = new MonopolyBoard();
            Player successPlayer = new Player("strategy-b-doubles");
            successPlayer.sendToJail();
            List<DiceRoll> rolls = new ArrayList<>();
            for (int i = 1; i < successAttempt; i++) {
                rolls.add(new DiceRoll(1, 2));
            }
            rolls.add(new DiceRoll(2, 2));
            ScriptedTurnEngine successEngine = new ScriptedTurnEngine(
                    successBoard, JailStrategy.B, rolls);
            for (int i = 1; i < successAttempt; i++) {
                successEngine.completeTurn(successPlayer);
            }
            check(successEngine.completeTurn(successPlayer) == 14 && !successPlayer.isJailed(),
                    "Successful jail doubles must move by the attempt total");
            check(successEngine.getRollCount() == successAttempt
                            && successPlayer.getJailAttempts() == 0
                            && successPlayer.getConsecutiveDoubles() == 0,
                    "Jail doubles must reset jail state and not grant another roll");
            int[] counts = successBoard.getLandingCounts();
            for (int index = 0; index < counts.length; index++) {
                int expected = index == 10 ? successAttempt - 1 : index == 14 ? 1 : 0;
                check(counts[index] == expected,
                        "Successful jail doubles must count failed turns and final movement only");
            }
            check(successBoard.getTotalMoves() == successAttempt,
                    "Jail doubles progress must match completed turns");
        }

        MonopolyCard go = new MonopolyCard(
                "TEST_GO", "Advance to Go", CardEffect.ADVANCE_TO, 200, 0);
        MonopolyBoard destinationBoard = boardWithCards(go, go);
        Player destinationPlayer = new Player("strategy-b-destination");
        destinationPlayer.sendToJail();
        ScriptedTurnEngine destinationEngine = new ScriptedTurnEngine(
                destinationBoard, JailStrategy.B, List.of(new DiceRoll(6, 6)));
        check(destinationEngine.completeTurn(destinationPlayer) == 0,
                "Successful jail doubles must resolve the destination Chance card");
        checkFinalLanding(destinationBoard, 0, 1);

        MonopolyBoard cardBoard = new MonopolyBoard();
        Player cardPlayer = new Player("strategy-b-card-first");
        acquireJailFreeCard(cardBoard, cardPlayer, cardBoard.getChanceDeck(), "Chance");
        cardPlayer.sendToJail();
        ScriptedTurnEngine cardEngine = new ScriptedTurnEngine(
                cardBoard, JailStrategy.B, List.of(new DiceRoll(1, 2)));
        check(cardEngine.completeTurn(cardPlayer) == 13 && !cardPlayer.isJailed()
                        && cardPlayer.getJailAttempts() == 0,
                "Strategy B must use a held card before attempting doubles");
        check(cardPlayer.getGetOutOfJailFreeCards().isEmpty()
                        && cardBoard.getChanceDeck().getDiscardCount() == 16,
                "Strategy B must return the used card to its deck");
        checkFinalLanding(cardBoard, 13, 1);
        cardPlayer.sendToJail();
        check(cardPlayer.getJailAttempts() == 0, "New jail entry must reset attempt history");
    }

    private static final class ScriptedTurnEngine extends MonopolyTurnEngine {
        private final List<DiceRoll> rolls;
        private int rollCount;

        private ScriptedTurnEngine(MonopolyBoard board, List<DiceRoll> rolls) {
            this(board, JailStrategy.A, rolls);
        }

        private ScriptedTurnEngine(
                MonopolyBoard board, JailStrategy strategy, List<DiceRoll> rolls) {
            super(board, strategy);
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
