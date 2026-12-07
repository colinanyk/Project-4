# Strategy Comparison and Anomaly Review

The report's [methodology](METHODOLOGY.md) explains the board model, rules,
simulation parameters, independent runs, and measurement conventions.

Analysis date: 2026-12-06. Source: all 80 CSV datasets in
`data/strategy-a` and `data/strategy-b`, summarized in
[data/SUMMARY.md](../data/SUMMARY.md) and
[data/summary.csv](../data/summary.csv).
Each mean averages ten independent runs of the same length. Percentages
measure final position per turn, not every intermediate landing.

## One Million Turns

### Extra Credit: Comparison Bar Chart

![Grouped bar chart comparing both strategies across all 40 squares](../data/million-turn-comparison.svg)

The chart compares the ten-run average percentages for all 40 squares on one
shared, zero-based scale. Blue represents Strategy A and orange represents
Strategy B. Exact values are available in the SVG bar tooltips and the summary
tables. Source: this project's generated million-turn datasets; no external
published distribution is used, so no external citation is required.

Regenerate with `python3 scripts/generate_chart.py`. The script verifies every
plotted average against the ten raw runs before writing the SVG.

Each strategy contributes 10,000,000 completed turns to these averages.
Differences below are B minus A in percentage points.

| Square | Strategy A mean | Strategy B mean | Difference |
|---|---:|---:|---:|
| Jail / Just Visiting (10) | 6.925950% | 13.572540% | +6.646590 |
| Illinois Avenue (24) | 3.218120% | 2.935900% | -0.282220 |
| New York Avenue (19) | 3.177770% | 2.827130% | -0.350640 |
| Go (0) | 3.143250% | 2.909310% | -0.233940 |
| B. & O. Railroad (25) | 3.014850% | 2.818690% | -0.196160 |
| Community Chest (17) | See full summary | See full summary | -0.382520 |
| Pennsylvania Railroad (15) | See full summary | See full summary | -0.365880 |

Both strategies have the same top-five membership at this size, but not the
same ordering: A ranks New York Avenue ahead of Go; B ranks Go ahead of New
York Avenue. Their distributions do not appear to converge to the same
percentages: the jail-square difference remains 6.646590 percentage points.
Half the sum of absolute differences across all 40 squares (total variation
distance) is 6.721100 percentage points, or 0.067211 in probability units.
This is a descriptive comparison, not a formal convergence or significance test.

Strategy B spends additional completed turns in jail while attempting doubles.
Those turns are counted at square 10, increasing its share and generally
reducing the shares of other squares. Electric Company (+0.057830 points) and
Chance at 22 (+0.016680 points) are the only other squares with higher B means.
Successful jail doubles can reach those even-numbered destinations directly;
this is a plausible mechanism, not a measured causal decomposition.

## Recurring High-Frequency Squares

The table counts appearances in the top five across the four simulation sizes.

| Square | Strategy A appearances | Strategy B appearances |
|---|---:|---:|
| Jail / Just Visiting | 4/4 | 4/4 |
| Illinois Avenue | 4/4 | 4/4 |
| New York Avenue | 4/4 | 3/4 |
| Go | 3/4 | 3/4 |
| B. & O. Railroad | 2/4 | 4/4 |

Jail is the highest-frequency square at every size for both strategies.
Direct jail entry, Illinois Avenue movement cards, Advance to Go, and nearest
railroad cards provide plausible explanations for recurring leaders. Smaller
runs have more variable rankings: A's 1,000-turn top five includes Pennsylvania
Railroad and Free Parking; B's includes St. James Place.

Jail-square means across increasing run sizes:

| Turns per run | Strategy A | Strategy B |
|---:|---:|---:|
| 1,000 | 7.070000% | 14.250000% |
| 10,000 | 6.872000% | 13.210000% |
| 100,000 | 6.937800% | 13.502000% |
| 1,000,000 | 6.925950% | 13.572540% |

At one million turns, A's individual jail percentages range from 6.886200%
to 6.946100%; B's range from 13.517400% to 13.691700%. Sample standard deviations
across the ten runs are 0.016675 and 0.054472 percentage points respectively.
The between-strategy gap is much larger than this observed run-to-run spread.

## Anomaly Indicators and Investigation

| Indicator | Evidence / interpretation |
|---|---|
| Missing rows or inconsistent totals | All 80 saved files have ordered indexes 0-39, counts summing to their declared turns, and percentages summing to exactly 100. |
| Duplicate runs or seed reuse | Each strategy has 40 distinct recorded seeds and 40 distinct count vectors. Runner replay checks compare batch results with fresh standalone simulations. |
| Zero-frequency square | Go To Jail (30) is zero in every dataset. This is expected: its effect moves the player to jail before the final turn position is recorded. It is not evidence that movement skips square 30. |
| High jail frequency | Expected under final-position counting and Strategy B's failed attempts. Square 10 combines jailed players and Just Visiting; these datasets cannot separately quantify the two categories. |
| Stuck jail state | Strategy B tests assert three failed attempts followed by fourth-turn exit; Strategy A exits on the next turn. Both million-turn batches completed with valid count totals. |
| Card-resolution loops | Deterministic checks cover Chance 36 -> Chest 33 -> Go or Jail. All generated runs completed. Finite successful runs do not prove every possible sequence loop-free; no loop was observed. |
| Unexpected destination or double counting | Tests check all final counts on chained turns, third doubles, and jail exits. Intermediate squares are intentionally excluded. |

No data-integrity defect or stuck-state failure was observed in this review.
No production fix was required. Full movement-event traces and separate jail
occupancy counters were not collected, so unusual frequencies cannot be
attributed precisely to individual transitions from these aggregate files.
The findings describe this single-player simulator and its specified jail
policies, not a validated match to an external published Monopoly distribution.

## Reproduce

Regenerate batches using the seeds documented in each strategy directory,
then run `java -cp out Monolopy.ResultsSummary`. Run the verification harness
using [VERIFICATION.md](VERIFICATION.md) for the rule and replay assertions.
For each strategy/size/square, average the ten `percentage` values. Rank those
means descending, and subtract A's million-turn mean from B's at each index.
