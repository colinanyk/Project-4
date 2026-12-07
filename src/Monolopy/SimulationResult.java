package Monolopy;

import java.util.List;

public record SimulationResult(
        JailStrategy strategy, int runNumber, int turns, long seed, List<Integer> landingCounts) {
    public SimulationResult {
        landingCounts = List.copyOf(landingCounts);
    }
}
