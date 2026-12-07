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
