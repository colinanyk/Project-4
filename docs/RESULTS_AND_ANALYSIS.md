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
