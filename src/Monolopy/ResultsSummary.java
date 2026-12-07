package Monolopy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ResultsSummary {
    private static final int[] TURN_COUNTS = {1000, 10000, 100000, 1000000};

    private ResultsSummary() {}

    private record Averages(JailStrategy strategy, int turns, double[] percentages) {}

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: ResultsSummary [data-directory]");
        }
        Path data = Path.of(args.length == 1 ? args[0] : "data");
        List<Averages> averages = new ArrayList<>();
        for (JailStrategy strategy : JailStrategy.values()) {
            for (int turns : TURN_COUNTS) {
                averages.add(calculate(data, strategy, turns));
            }
        }
        MonopolyBoard board = new MonopolyBoard();
        StringBuilder csv = new StringBuilder(
                "strategy,turns,runs,square,name,average_percentage,rank\n");
        StringBuilder report = new StringBuilder("# Landing Distribution Summary\n\n")
                .append("Each percentage is the arithmetic mean of ten independent runs. ")
                .append("All 80 datasets were validated before averaging. ")
                .append("One final landing is counted per turn, including jail turns. ")
                .append("Ranks use unrounded averages; ties use square index.\n\n")
                .append("## Top Five Squares\n\n")
                .append("| Strategy | Turns per run | Rank | Square | Mean percentage |\n")
                .append("|---|---:|---:|---|---:|\n");
        for (Averages group : averages) {
            List<Integer> ranking = new ArrayList<>();
            for (int square = 0; square < 40; square++) {
                ranking.add(square);
            }
            ranking.sort(Comparator.<Integer>comparingDouble(
                    square -> group.percentages()[square]).reversed()
                    .thenComparingInt(Integer::intValue));
            for (int square = 0; square < 40; square++) {
                csv.append(String.format(Locale.ROOT, "%s,%d,10,%d,%s,%.6f,%d%n",
                        group.strategy(), group.turns(), square,
                        board.getSquare(square).getName(), group.percentages()[square],
                        ranking.indexOf(square) + 1));
            }
            for (int rank = 0; rank < 5; rank++) {
                int square = ranking.get(rank);
                report.append(String.format(Locale.ROOT, "| %s | %,d | %d | %d: %s | %.6f%% |%n",
                        group.strategy(), group.turns(), rank + 1, square,
                        board.getSquare(square).getName(), group.percentages()[square]));
            }
        }
        report.append("\n## All Squares: Strategy Comparison\n\n")
                .append("Difference is B minus A in percentage points, not relative percent.\n");
        for (int turns : TURN_COUNTS) {
            double[] a = find(averages, JailStrategy.A, turns);
            double[] b = find(averages, JailStrategy.B, turns);
            report.append(String.format(Locale.ROOT,
                    "%n### %,d Turns per Run%n%n", turns))
                    .append("| Index | Square | Strategy A mean | Strategy B mean | B - A (pp) |\n")
                    .append("|---:|---|---:|---:|---:|\n");
            for (int square = 0; square < 40; square++) {
                report.append(String.format(Locale.ROOT, "| %d | %s | %.6f%% | %.6f%% | %+.6f |%n",
                        square, board.getSquare(square).getName(), a[square], b[square],
                        b[square] - a[square]));
            }
        }
        report.append("\n## Reproduce\n\n```bash\njavac -d out src/Monolopy/*.java\n")
                .append("java -cp out Monolopy.ResultsSummary\n```\n\n")
                .append("`summary.csv` contains all 320 strategy/size/square averages and ranks. ")
                .append("Displayed percentages are rounded to six decimal places. ")
                .append("These descriptive averages do not establish statistical convergence.\n");
        Files.writeString(data.resolve("summary.csv"), csv);
        Files.writeString(data.resolve("SUMMARY.md"), report);
        System.out.println("Saved summary.csv and SUMMARY.md: 80 datasets, 320 averages, 40 top-five entries.");
    }

    private static double[] find(List<Averages> averages, JailStrategy strategy, int turns) {
        return averages.stream()
                .filter(group -> group.strategy() == strategy && group.turns() == turns)
                .findFirst().orElseThrow().percentages();
    }

    private static Averages calculate(Path data, JailStrategy strategy, int turns) throws IOException {
        long[] totals = new long[40];
        for (int run = 1; run <= 10; run++) {
            Path file = data.resolve("strategy-" + strategy.name().toLowerCase(Locale.ROOT))
                    .resolve(String.format(Locale.ROOT, "%s_%d_run_%02d.csv", strategy, turns, run));
            List<String> lines = Files.readAllLines(file);
            if (lines.size() != 41 || !lines.get(0).equals(
                    "strategy,run,turns,seed,square,landings,percentage")) {
                throw new IllegalArgumentException("Invalid dataset shape: " + file);
            }
            long total = 0;
            String seed = null;
            for (int square = 0; square < 40; square++) {
                String[] row = lines.get(square + 1).split(",", -1);
                if (row.length != 7 || !row[0].equals(strategy.name())
                        || Integer.parseInt(row[1]) != run || Integer.parseInt(row[2]) != turns
                        || Integer.parseInt(row[4]) != square) {
                    throw new IllegalArgumentException("Invalid row metadata: " + file);
                }
                Long.parseLong(row[3]);
                if (seed != null && !seed.equals(row[3])) {
                    throw new IllegalArgumentException("Inconsistent run seed: " + file);
                }
                seed = row[3];
                int count = Integer.parseInt(row[5]);
                double percentage = Double.parseDouble(row[6]);
                if (count < 0 || !Double.isFinite(percentage)
                        || Math.abs(percentage - 100.0 * count / turns) > 0.0000005) {
                    throw new IllegalArgumentException("Invalid count or percentage: " + file);
                }
                totals[square] += count;
                total += count;
            }
            if (total != turns) {
                throw new IllegalArgumentException("Counts do not sum to turns: " + file);
            }
        }
        double[] percentages = new double[40];
        for (int square = 0; square < 40; square++) {
            percentages[square] = 100.0 * totals[square] / (10L * turns);
        }
        return new Averages(strategy, turns, percentages);
    }
}
