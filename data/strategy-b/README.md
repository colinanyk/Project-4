# Strategy B Datasets

Generated 2026-12-06 using `Monolopy.SimulationRunner`, JDK 21, and the current
working-tree implementation. Each CSV is one independent simulation, named
`B_<turns>_run_<01-10>.csv`.

There are 40 datasets: ten runs at each of 1,000, 10,000, 100,000, and
1,000,000 turns. Each contains all square indexes 0–39 with raw landing counts
and percentages (`100 * landings / turns`). Each turn counts only its final
square after movement and effects, including failed jail attempts.

## Reproduction

Compile with `javac -d out src/Monolopy/*.java`, then run:

```bash
java -cp out Monolopy.SimulationRunner B 1000 10 2026120611
java -cp out Monolopy.SimulationRunner B 10000 10 2026120612
java -cp out Monolopy.SimulationRunner B 100000 10 2026120613
java -cp out Monolopy.SimulationRunner B 1000000 10 2026120614
```

These commands print ten datasets each in a combined CSV. The saved files
separate those rows by run number. The `seed` column records each run's seed
for replay through `SimulationRunner.runSingle`; it is not the batch seed.
All 40 runs use distinct seeds and fresh board, player, and deck state.

Validation checked 40 saved files and 1,600 data rows. Each file has 40 ordered
square indexes, counts summing to its turn count, percentages matching the
counts, and percentages summing to exactly 100.000000.
