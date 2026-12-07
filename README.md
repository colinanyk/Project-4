# Monopoly Prototype

A console-based Monopoly prototype for CS 2430. Running the program initializes
the board, simulates five turns for one player, and displays landing and deck
statistics.

## Requirements

- Java Development Kit (JDK) 21 or later
- A terminal or Java IDE

## Run from the Terminal

From the project directory:

```bash
javac -d out src/Monolopy/*.java
java -cp out Monolopy.Monopoly
```

The compiled `.class` files are placed in the `out` directory.

## Run in IntelliJ IDEA

1. Open the project directory in IntelliJ IDEA.
2. Open `src/Monolopy/Monopoly.java`.
3. Select **Run > Run 'Monopoly.main()'**, or use the run button beside the
   `main` method.

The configured project SDK and output directory are also available in
`.idea/misc.xml`.

## Independent Simulations

After compiling, select a strategy, turn count, independent run count, and
optional seed:

```bash
java -cp out Monolopy.SimulationRunner A 1000 10 42
java -cp out Monolopy.SimulationRunner B 1000000 10 42
```

Both strategies support 1,000, 10,000, 100,000, and 1,000,000 turns, as well as
other positive counts. Output is CSV with strategy, run number, turns, run seed,
square index, landing count, and percentage for all 40 squares per run.
Every run starts with a fresh board, player, shuffled decks, and zero counters.
The optional batch seed controls dice and all shuffles; repeating the same
configuration reproduces results. Each result records its own seed for standalone
replay with `SimulationRunner.runSingle`. The batch runner suppresses per-turn
traces without changing the console prototype's output.

## Results Summary

Generate all 80 dataset CSVs using Python 3 and JDK 21:

```bash
python3 scripts/generate_datasets.py --output /tmp/monopoly-datasets
```

Omit `--output` to use `data/`. Existing dataset files are preserved unless
`--overwrite` is supplied. The script compiles Java in a temporary directory,
uses the documented batch seeds, and validates counts and percentages.

After generating both strategy datasets, run
`java -cp out Monolopy.ResultsSummary` to save [data/SUMMARY.md](data/SUMMARY.md)
and [data/summary.csv](data/summary.csv). The summary includes average percentages
across ten runs, top five squares for each strategy and size, and all-square
Strategy A/B comparison tables. Pass a data-directory argument to summarize
datasets stored elsewhere.

The million-turn comparison, recurring high-frequency squares, and anomaly
review are documented in [docs/STRATEGY_COMPARISON.md](docs/STRATEGY_COMPARISON.md).
The report methodology is in [docs/METHODOLOGY.md](docs/METHODOLOGY.md).
The report's results, interpretation, and limitations are in
[docs/RESULTS_AND_ANALYSIS.md](docs/RESULTS_AND_ANALYSIS.md).
The integrated standalone report is [docs/REPORT.pdf](docs/REPORT.pdf), with
editable Markdown in [docs/REPORT.md](docs/REPORT.md). Export instructions and
the pending team peer-review checklist are in
[docs/REPORT_REVIEW.md](docs/REPORT_REVIEW.md).

## Prototype Output

The program prints the initialized board, the first ten squares, five simulated
turns, landing statistics, remaining card deck status, and the final move count.
Each completed turn records one landing on its final square after all rolls and
card effects. Intermediate squares are not counted; the move count tracks turns.
Players keep Get Out of Jail Free cards until jailed, then use one before rolling
and return it to the originating deck's discard pile.
The turn engine uses jail Strategy A: if no card is held, the player is assumed
to pay $50 and leaves jail before rolling on the next turn.
To select Strategy B, construct the engine with
`new MonopolyTurnEngine(board, JailStrategy.B)`. Without a held card, it tries
doubles once per turn for three jail turns, then assumes payment on turn four.
Successful jail doubles move by that roll's total without granting an extra roll.

Turn, movement, doubles, card, jail, and landing pseudocode is documented in
[docs/pseudocode.md](docs/pseudocode.md).

The major components, responsibilities, state model, and data flow are documented
in [docs/architecture.md](docs/architecture.md).

Build and run the automated verification checks using
[docs/VERIFICATION.md](docs/VERIFICATION.md).
