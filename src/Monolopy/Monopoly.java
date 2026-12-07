package Monolopy;

public class Monopoly {
    public static void main(String[] args) {
        System.out.println("----------");
        System.out.println("Monopoly");
        System.out.println("----------");

        MonopolyBoard board = new MonopolyBoard();
        MonopolyTurnEngine engine = new MonopolyTurnEngine(board);

        System.out.println("\nBoard initialized with " + board.getSquaresCount() + " squares");
        System.out.println("Total moves: " + board.getTotalMoves());
        System.out.println("\nFirst 10 squares:");
        for (int i = 0; i < Math.min(10, board.getSquaresCount()); i++) {
            Square square = board.getSquare(i);
            if (square != null) {
                System.out.println("  [" + i + "] " + square.getName()
                        + " (" + square.getType() + ")");
            }
        }

        Player player = new Player("Player 1");
        System.out.println("---------");
        System.out.println("Turns:");
        System.out.println("----------");

        for (int turnNum = 0; turnNum < 5; turnNum++) {
            int finalPos = engine.completeTurn(player);

            if (player.wasSentToJailThisTurn()) {
                System.out.println("Turn " + (turnNum + 1) + ": Player sent to Jail");
            } else if (player.isJailed()) {
                System.out.println("Turn " + (turnNum + 1) + ": Player remains in Jail");
            } else {
                Square square = board.getSquare(finalPos);
                System.out.println("Turn " + (turnNum + 1)
                        + ": Landed on "
                        + (square != null ? square.getName() : "Unknown")
                        + " (position " + finalPos + ")");
            }
        }

        System.out.println("-------");
        System.out.println("Landed Spot:");
        System.out.println("------");
        int[] landingCounts = board.getLandingCounts();
        for (int i = 0; i < landingCounts.length; i++) {
            if (landingCounts[i] > 0) {
                Square square = board.getSquare(i);
                if (square != null) {
                    System.out.println("Square " + i + ": "
                            + square.getName() + " - Landed "
                            + landingCounts[i] + " times");
                }
            }
        }

        System.out.println("\nDeck Status:");
        System.out.println("Chance Deck: "
                + (board.getChanceDeck().isEmpty() ? 0 : ">0")
                + " cards remaining");
        System.out.println("Community Chest Deck: "
                + (board.getCommunityChestDeck().isEmpty() ? 0 : ">0")
                + " cards remaining");
        System.out.println("------------");
        System.out.println("Board Done!");
        System.out.println("Total Moves: " + board.getTotalMoves());
        System.out.println("------------");
    }
}
