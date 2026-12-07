package Monolopy;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class SimulationRunner {
    public List<SimulationResult> run(
            JailStrategy strategy, int turns, int runs, Long seed) {
        if (strategy == null) {
            throw new IllegalArgumentException("Select jail strategy A or B");
        }
        if (turns <= 0 || runs <= 0) {
            throw new IllegalArgumentException("Turn count and run count must be positive");
        }

        Random seedSource = seed == null ? new Random() : new Random(seed);
        List<SimulationResult> results = new ArrayList<>();
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            for (int run = 0; run < runs; run++) {
                long runSeed = seedSource.nextLong();
                results.add(runSingle(strategy, turns, run + 1, runSeed, quiet));
            }
        }
        return List.copyOf(results);
    }

    public SimulationResult runSingle(
            JailStrategy strategy, int turns, int runNumber, long seed, PrintStream output) {
        if (strategy == null || turns <= 0 || runNumber <= 0) {
            throw new IllegalArgumentException("Strategy and positive turn/run values are required");
        }
        Random random = new Random(seed);
        MonopolyBoard board = new MonopolyBoard(random);
        Player player = new Player("Player 1");
        MonopolyTurnEngine engine = new MonopolyTurnEngine(board, strategy, random, output);
        for (int turn = 0; turn < turns; turn++) {
            engine.completeTurn(player);
        }
        int[] counts = board.getLandingCounts();
        if (board.getTotalMoves() != turns || Arrays.stream(counts).sum() != turns) {
            throw new IllegalStateException("Simulation counts do not match completed turns");
        }
        return new SimulationResult(
                strategy, runNumber, turns, seed, Arrays.stream(counts).boxed().toList());
    }

    public static void main(String[] args) {
        if (args.length < 3 || args.length > 4) {
            throw new IllegalArgumentException(
                    "Usage: SimulationRunner <A|B> <turns> <runs> [seed]");
        }
        JailStrategy strategy = JailStrategy.valueOf(args[0]);
        int turns = Integer.parseInt(args[1]);
        int runs = Integer.parseInt(args[2]);
        Long seed = args.length == 4 ? Long.valueOf(args[3]) : null;
        List<SimulationResult> results = new SimulationRunner().run(strategy, turns, runs, seed);
        System.out.println("strategy,run,turns,seed,square,landings,percentage");
        for (SimulationResult result : results) {
            for (int square = 0; square < result.landingCounts().size(); square++) {
                int count = result.landingCounts().get(square);
                System.out.printf(Locale.ROOT, "%s,%d,%d,%d,%d,%d,%.6f%n",
                        result.strategy(), result.runNumber(), result.turns(),
                        result.seed(), square, count, 100.0 * count / result.turns());
            }
        }
    }
}
