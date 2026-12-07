# Monopoly Simulation: Comparing Jail-Exit Strategies

Team CADD | CS 2430, Section 501 | Programming Project 4

## Introduction

Monopoly movement is not uniformly distributed across the board. Dice totals,
additional rolls for doubles, movement cards, and jail rules influence where a
player finishes a turn. This project investigates how two jail-exit policies
affect those final-position frequencies in a single-player simulation.

Strategy A leaves jail on the next turn, using a held Get Out of Jail Free card
or an assumed payment. Strategy B also prioritizes a held card, but otherwise
attempts doubles on three jail turns before paying on the fourth. We implemented
both policies in Java and generated ten independent runs at each of four sizes:
1,000, 10,000, 100,000, and 1,000,000 turns per strategy.

The report describes the model, presents the resulting averages, and asks which
squares recur most frequently, whether the strategies produce similar long-run
distributions, and whether unusual results indicate simulation defects. The
experiment measures one final position per completed turn rather than every
square visited during movement. It does not model Monopoly's economic game.

# Methodology

## Purpose and Scope

We simulated the final position of a single Monopoly player to compare two
jail-exit policies. The Java program models dice, movement, card effects, and
jail, rather than a complete economic game. Money, rent, purchases, trading,
houses, and hotels are not tracked. Payments are assumed where needed, and
cards concerning money or repairs do not change the player's position.

## Board and Player Representation

The board contains the 40 U.S. Monopoly squares in clockwise order, indexed
0 through 39. Each square stores its name, an explicit type, and a landing
counter. Go is index 0, Jail / Just Visiting is 10, Free Parking is 20, and
Go To Jail is 30. Types distinguish properties, railroads, utilities, taxes,
card squares, and special squares.

The player starts at Go. Player state includes position, consecutive doubles
within the current turn, jail status, jail-attempt history, and held Get Out
of Jail Free cards. Jail status is separate from position: landing normally
on square 10 means Just Visiting, not imprisonment.

## Complete Turns and Movement

An ordinary roll generates two pseudorandom die values, each uniformly selected
from 1 through 6. The player moves forward by their sum. Position is calculated
modulo 40, so movement beyond Boardwalk wraps around to Go. The same modular
calculation supports backward movement from cards.

After moving, the engine resolves the destination square. Properties, railroads,
utilities, taxes, and Free Parking do not cause further movement by themselves.
Chance and Community Chest cause a card draw, while Go To Jail sends the player
directly to square 10 and ends the turn.

Doubles on the first or second ordinary roll grant another roll after square
effects are resolved, unless those effects send the player to jail. A third
consecutive double sends the player to jail before normal movement from that
roll. A non-double roll ends the ordinary turn. The doubles counter resets at
turn completion and jail entry.

## Card Handling

Chance and Community Chest each begin with 16 cards, shuffled at the start of
each simulation. Cards have unique identifiers and typed effects; movement is
not inferred by parsing their descriptive text. Effects include advancing to
Go or a specified square, moving to the next railroad or utility, going back
three spaces, and entering jail.

Movement cards update the position and resolve the destination again. This
allows chained effects: Go Back 3 Spaces from Chance at 36 reaches Community
Chest at 33, where another card is drawn. Non-movement cards leave position
unchanged.

Ordinary used cards enter their originating deck's discard pile after their
effects resolve. When the draw pile is exhausted, the discard pile is shuffled
back into it before the next draw. Get Out of Jail Free cards are held instead
of discarded. Each held card retains its originating deck; using it removes it
from the player's hand and returns it to that deck's discard pile. Consequently,
each deck has 16 cards across its draw pile, discard pile, and held cards.

## Jail Rules and Strategies

Jail entry can result from Go To Jail, either deck's jail card, or the third
ordinary double. Entry sets the player's position to 10, sets jailed status,
resets doubles and jail attempts, and ends the turn. Exit decisions occur at
the start of a later turn; a card already held does not cancel the entry event
on the turn it occurs.

Both strategies first use the earliest-acquired held Get Out of Jail Free card,
if available, and then roll normally from square 10 on that turn.

| Policy | Behavior without a held card |
|---|---|
| Strategy A | Assume a $50 payment and leave jail at the start of the next turn, then roll, move, and resolve the destination normally. |
| Strategy B | Attempt one doubles roll on each of the first three jail turns. A failure ends that turn at square 10. Success leaves jail and moves by that successful roll's total, resolving the destination without an additional roll or ordinary doubles bonus. After three failures, assume payment at the start of the fourth turn and roll normally. |

Leaving jail resets the attempt counter. Entering jail again begins a new
attempt history. Under either strategy, destination cards or Go To Jail may
send the player back to jail after an exit.

## Simulation Parameters and Independent Runs

We ran ten independent simulations for each strategy at each required size:

| Turns per run | Strategy A runs | Strategy B runs |
|---:|---:|---:|
| 1,000 | 10 | 10 |
| 10,000 | 10 | 10 |
| 100,000 | 10 | 10 |
| 1,000,000 | 10 | 10 |

This produces 80 datasets and 22,220,000 completed turns in total. Every run
creates a new board, player, decks, and random generator. It starts at Go with
zero counters, no held cards, and no jail or doubles history. State is not
carried between runs, and no initial warm-up turns are discarded.

The runner accepts an optional batch seed. It generates a separate recorded
seed for every run, then uses that run's Java `Random` generator for dice,
initial deck shuffles, and later reshuffles. Repeating a configuration and seed
reproduces its results. Saved batches use the seeds documented in
[Strategy A datasets](../data/strategy-a/README.md) and
[Strategy B datasets](../data/strategy-b/README.md). Independent initialization
and separate pseudorandom streams are used; this is not a claim of mathematical
independence of all generated values.

## Measurement and Summarization

Exactly one landing is counted per completed turn: the player's final square
after all rolls, movement, and card effects. Intermediate destinations are not
counted. Failed Strategy B jail attempts count at square 10. Thus the sum of
the 40 counters equals the number of completed turns.

For a run of `n` turns, each square's percentage is `100 * count / n`.
Every CSV records strategy, run number, turn count, run seed, square index,
raw count, and percentage for all 40 squares. We calculate the arithmetic mean
of the ten percentages for each strategy, size, and square. Since runs within
each group have equal length, this also equals the pooled percentage.
Top-five ranks use unrounded means, with square index breaking ties; displayed
values are rounded to six decimal places.

The million-turn comparison subtracts Strategy A's average from Strategy B's
at each square, expressed in percentage points. The comparison chart uses the
same zero-based scale for both strategies. These are descriptive results,
not formal statistical convergence tests or a comparison to a published
external distribution.

## Verification and Interpretation

Verification covers fixed-roll movement, wraparound, doubles, special squares,
card chains, jail transitions, both exit strategies, deck conservation,
counter resets, and seeded replay. Dataset validation checks 40 ordered rows,
count totals, and percentages. See [VERIFICATION.md](VERIFICATION.md) for the
plan and commands and [test-results.md](test-results.md) for execution evidence.

The measurements describe final position per turn, not the probability of
visiting a square on each dice roll. Square 10 combines Just Visiting and
jailed turns. Square 30 has zero final landings because its effect always
resolves to jail before counting. These conventions, the single-player scope,
and the chosen jail policies must be considered when interpreting results.


# Results and Analysis

## Results Overview

We compared Strategy A (leave jail immediately on the next turn) with Strategy
B (attempt doubles for three jail turns before paying on the fourth). Both use
a held Get Out of Jail Free card first. Each strategy was simulated ten times
at each of four run lengths, producing 80 datasets. The
[methodology](METHODOLOGY.md) defines the rules and measurement conventions.

The tables below summarize the saved data in
[summary.csv](../data/summary.csv). Percentages are averages across ten runs.
[SUMMARY.md](../data/SUMMARY.md) provides all 40 square averages and top-five
rankings for every strategy and size.

| Turns per run | A: Jail / Just Visiting | B: Jail / Just Visiting | Distribution distance (percentage points) |
|---:|---:|---:|---:|
| 1,000 | 7.070000% | 14.250000% | 7.760000 |
| 10,000 | 6.872000% | 13.210000% | 6.396000 |
| 100,000 | 6.937800% | 13.502000% | 6.621300 |
| 1,000,000 | 6.925950% | 13.572540% | 6.721100 |

Distribution distance is half the sum of absolute differences between the two
strategies' 40 mean percentages (total variation distance expressed in
percentage points). It compares the entire distribution, not just jail.

## High-Frequency Squares

The five most frequent final positions at one million turns were:

| Rank | Strategy A square | A mean | Strategy B square | B mean |
|---:|---|---:|---|---:|
| 1 | Jail / Just Visiting | 6.925950% | Jail / Just Visiting | 13.572540% |
| 2 | Illinois Avenue | 3.218120% | Illinois Avenue | 2.935900% |
| 3 | New York Avenue | 3.177770% | Go | 2.909310% |
| 4 | Go | 3.143250% | New York Avenue | 2.827130% |
| 5 | B. & O. Railroad | 3.014850% | B. & O. Railroad | 2.818690% |

Both strategies therefore share the same long-run top-five membership, but
Go and New York Avenue exchange ranks. Jail and Illinois Avenue are in the
top five at every tested size for both strategies. New York Avenue is in all
four A top-five lists and three B lists; B. & O. Railroad appears in all four
B lists. Direct jail entry and movement cards targeting Go, Illinois Avenue,
and railroads offer plausible explanations for several recurring leaders.
Aggregate counts alone do not measure how much each mechanism contributes.

## Strategy Comparison and Long-Run Behavior

At one million turns per run, Strategy B's jail-square share exceeds A's by
6.646590 percentage points. B can end several consecutive turns in jail after
failed doubles attempts, whereas A leaves before rolling on the next turn.
Because we count one final position per turn, this policy difference naturally
increases B's jail share and lowers most other square shares.

The gap is not merely a difference in which squares rank highest: the full
distribution distance remains 6.721100 percentage points at the largest size.
Thus the generated results do not support the two strategies converging to
the same distribution. Similar top-five membership should not be confused
with equal probabilities.

Within each strategy, the larger-run averages appear more stable than the
1,000-turn results. A's jail mean changes from 6.937800% at 100,000 turns to
6.925950% at one million; B's changes from 13.502000% to 13.572540%.
These observations are consistent with stabilization, but four tested sizes
do not establish a mathematical limiting distribution. Neither the jail means
nor the between-strategy distance change monotonically with run length.
No formal hypothesis test or convergence threshold was specified or applied.

## Limitations and Anomalies

This is a single-player movement simulation, not a full Monopoly game. Money,
rent, ownership, trading, and buildings are omitted. Economic card effects are
identified but do not affect movement. Strategy B uses the project's specified
fourth-turn payment rule; conclusions are conditional on that policy.

Final-position counting excludes intermediate squares reached during doubles
or card chains. Go To Jail at index 30 consequently has zero final landings in
every dataset: reaching it sends the player to index 10 before recording.
Square 10 combines Just Visiting with actual jail occupancy, so its reported
percentage is not exclusively time imprisoned.

Runs start at Go with fresh decks and no warm-up period, so short runs include
initialization effects. Ten runs provide evidence of variability but not
exhaustive sampling. Seeded pseudorandom runs are reproducible; repeated results
are not independent new evidence. The million-turn comparison pools ten million
turns per strategy, but successive turns within a run are dependent.

Validation found no missing square rows, inconsistent count totals, or duplicate
count vectors within either strategy's 40 datasets. All percentages sum to
100%, and all runs completed. These checks and the rule tests support data
integrity but do not prove every possible random path is error-free. Frequencies
were not validated against an external published distribution. See
[STRATEGY_COMPARISON.md](STRATEGY_COMPARISON.md) for the anomaly investigation
and [test-results.md](test-results.md) for execution evidence.

## Extra Credit and Evidence

![Million-turn strategy comparison](../data/million-turn-comparison.svg)

The grouped bar chart is the selected extra-credit option. Its 80 values were
checked against the 20 raw million-turn datasets; source attribution is to
this project's generated data, not an external reference distribution.

The table figures above were checked against `data/summary.csv`. The summary's
320 means and rankings were independently verified against the 80 raw CSVs.
Regenerate the summary with `Monolopy.ResultsSummary` and the chart with
`python3 scripts/generate_chart.py`, as documented in the README.

Overall, jail is the dominant final position under both policies, and Strategy
B substantially increases that share. Several other high-frequency squares
recur under both strategies, but their shared rankings do not imply identical
long-run distributions.


## Conclusion

The 80 simulations show that jail-exit policy materially changes the
distribution of final turn positions. At one million turns per run, Jail / Just
Visiting averaged 6.925950% under Strategy A and 13.572540% under Strategy B.
The difference of 6.646590 percentage points is consistent with Strategy B
counting additional failed jail-attempt turns at square 10.

Both strategies share the same five leading squares at the largest size:
Jail / Just Visiting, Illinois Avenue, New York Avenue, Go, and B. & O.
Railroad. However, similar leaders do not imply equal probabilities. The
full-distribution distance remains 6.721100 percentage points at one million
turns, so these results do not support convergence to the same distribution.
Within-strategy averages appear more stable at larger sizes, without proving
a limiting distribution or meeting a formal statistical threshold.

Rule tests, seeded replay, and dataset validation found no failures in the
executed cases. These checks support the reported results while leaving the
usual limits of finite testing. Conclusions apply to this single-player model,
its specified fourth-turn jail policy, and final-position counting. Future
work could separate jailed occupancy from Just Visiting, introduce warm-up
periods, quantify uncertainty, and compare against a cited external distribution.

## Sources and Reproducibility

All numerical results and the chart are original project outputs. No external
published distribution was used. Source references below identify the
implementation and evidence included in the project repository:

- Board, card, player, and turn implementation: src/Monolopy/.
- Methodology source: docs/METHODOLOGY.md.
- Results source: docs/RESULTS_AND_ANALYSIS.md.
- Raw datasets: data/strategy-a/ and data/strategy-b/, 40 CSV files each.
- Per-square averages and ranks: data/summary.csv and data/SUMMARY.md.
- Rule verification plan and execution evidence: docs/VERIFICATION.md and docs/test-results.md.
- Comparison chart: data/million-turn-comparison.svg; generated by scripts/generate_chart.py.
- Dataset regeneration: scripts/generate_datasets.py.

The recorded batch seeds are:

| Turns per run | Strategy A batch seed | Strategy B batch seed |
|---:|---:|---:|
| 1,000 | 2026120601 | 2026120611 |
| 10,000 | 2026120602 | 2026120612 |
| 100,000 | 2026120603 | 2026120613 |
| 1,000,000 | 2026120604 | 2026120614 |

Each CSV additionally records its individual run seed. The Python generation
script compiles Java and reproduces all 80 datasets. The Java ResultsSummary
command validates inputs and regenerates the average tables.
