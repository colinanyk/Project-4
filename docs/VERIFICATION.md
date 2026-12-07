# Verification

This document is the repeatable verification record for the Monopoly prototype.
Run commands from the repository root with JDK 21 or later.

## Test plan

Use fixed dice sequences and selected cards for rule tests, as demonstrated by
`test/Monolopy/MonopolyVerification.java`. Give each independent scenario a fresh
board and player unless it explicitly checks state across turns. Select each
jail strategy through the turn-engine constructor.

The scenarios below define expected results, not claims that every scenario has
already been automated or executed. The automated coverage and execution record
follow this plan. When running additional scenarios, record the ID, date, actual
result, pass/fail, and any defect or evidence in the verification record.

| ID | Scenario / setup | Expected outcome |
|---|---|---|
| 2026-12-06 | Extra-credit comparison chart | Passed; 80 plotted averages verified against 20 million-turn datasets, valid SVG with 40 bars per strategy on a shared scale; embedded in `STRATEGY_COMPARISON.md` |
| BOARD-01 | Inspect all board squares against a standard U.S. board reference, clockwise from Go. | Exactly 40 squares with indexes 0–39, matching names and explicit types; corners at 0, 10, 20, 30. |
| MOVE-01 | Start at 0; roll `(1, 2)`. | Move to 3; turn ends; only square 3 receives one landing. |
| MOVE-02 | Inspect dice totals for `(1, 1)` and `(6, 6)`; inspect 1,000 random rolls. | Each die is 1–6; totals are 2–12 and equal the sum; equal dice report doubles. |
| MOVE-03 | Attempt to construct dice with values 0 or 7. | Reject invalid values with `IllegalArgumentException`. |
| WRAP-01 | Start at 38; move forward 5. | Destination is 3. |
| WRAP-02 | Start at 2; move backward 5. | Destination is 37. |
| WRAP-03 | Start at 0; calculate movements of 0, 40, 80, and -40. | All destinations remain 0; movement calculation alone does not record a turn. |
| DOUBLE-01 | From 0, roll `(2, 2)`, `(3, 3)`, then `(1, 2)`. | First and second doubles each grant another roll; finish at 13; doubles counter resets; only 13 is counted. |
| DOUBLE-02 | From 0, roll `(2, 2)`, `(3, 3)`, then `(4, 4)`. | Third double sends player to jailed square 10 without moving to 18; no fourth roll; counter resets; only 10 is counted. |
| DOUBLE-03 | Complete a non-double turn, then start another turn with doubles. | Doubles history does not carry between turns. |
| SPECIAL-01 | From 28, roll `(1, 1)` to Go to Jail at 30. | Player becomes jailed at 10; no extra roll despite doubles; only final square 10 is counted. |
| SPECIAL-02 | From 7, roll `(1, 2)` to Jail / Just Visiting. | Position is 10 but jailed status and jail-entry flag remain false. |
| SPECIAL-03 | Resolve Free Parking, taxes, railroad, utility, and ordinary property without a movement card. | Position is unchanged by the square; no money/property bookkeeping in this simulator. |
| DECK-01 | Draw all cards from each new deck without returning them. | 16 unique IDs per deck, identifiable effects, exactly one jail-free card per deck; draw pile becomes empty. |
| DECK-02 | Draw from an empty deck with no discards. | Return `null`; no cards are fabricated. |
| DECK-03 | Discard all 16 drawn cards, then draw again. | Discards automatically reshuffle into the draw pile; next draw leaves 15 cards and zero discards. |
| DECK-04 | Observe repeated new-deck orders and verify contents before/after reshuffle. | Shuffling preserves all IDs and counts; identical orders are possible and are not alone a failure. |
| CARD-01 | Resolve Community Chest Advance to Go from 17. | Player moves to 0; destination is resolved; a complete turn counts only 0. |
| CARD-02 | Resolve Go to Jail from each deck. | Player is jailed at 10; doubles reset; turn ends; card is discarded to its own deck. |
| CARD-03 | Resolve every non-movement card type, including collect, pay, repairs, and jail-free acquisition. | Position does not change; ordinary cards are discarded; jail-free card is held. |
| CARD-04 | Start at 31; roll `(2, 3)` to Chance 36; draw Go Back 3, then Chest Advance to Go. | Resolve 36 → 33 → 0; both cards discarded; only 0 counted. |
| CARD-05 | Start at 32; roll `(2, 2)` to Chance 36; draw Go Back 3, then Chest Go to Jail. | End jailed at 10 with no extra roll; both cards discarded; only 10 counted. |
| CARD-06 | From Chance 7, 22, and 36, draw nearest Railroad. | Destinations are 15, 25, and 5 respectively; wraparound works; destination resolves. |
| CARD-07 | From Chance 7, 22, and 36, draw nearest Utility. | Destinations are 12, 28, and 12 respectively; wraparound works; destination resolves. |
| CARD-08 | Resolve Chance Advance to Go, Boardwalk, Illinois Avenue, St. Charles Place, and Reading Railroad. | Destinations are 0, 39, 24, 11, and 5; no string parsing determines movement. |
| JAIL-01 | Enter jail from square 30, either deck, and third doubles. | All sources set jailed status, position 10, entry flag, and reset doubles/jail attempts. |
| JAIL-02 | Reset turn state while jailed, before evaluating the exit policy. | Entry flag and doubles clear; jailed status and attempts persist. |
| JAIL-03 | Exit jail, then enter it again. | New jail stay begins with zero attempts; no history leaks from the prior stay. |
| HAND-01 | Acquire jail-free cards from both decks; attempt duplicate acquisition and use while not jailed. | Two separately tracked cards; duplicates rejected; visiting player cannot consume a card. |
| HAND-02 | Use each held card on separate jailed turns. | Remove only the used card; return it to its original discard pile; clear jail state; roll and move that turn. |
| HAND-03 | Check each deck after acquisition, use, and reshuffle. | Draw pile + discard pile + held cards equals 16; used cards cannot be used twice; reshuffle includes exactly one jail-free card. |
| A-01 | Start jailed without a card; roll `(1, 2)` on the next turn. | Assume $50 payment; exit before rolling; move from 10 to 13; one final landing. |
| A-02 | Start jailed with a card. | Use card instead of payment; return it correctly; normal rolling and destination resolution follow. |
| A-03 | Exit by payment and roll `(3, 4)` to Chest 17; draw Advance to Go. | Finish unjailed at 0; only 0 counted; Chest card discarded. |
| B-01 | Start jailed without a card; fail doubles on three consecutive jail turns. | One attempt per turn; remain at 10 through attempt three; each turn records one jail landing. |
| B-02 | After three failures, roll `(1, 2)` on turn four. | Assume payment before rolling; move to 13; attempts reset; fourth turn does not remain jailed. |
| B-03 | Roll successful `(2, 2)` on jail attempt one, two, or three. | Exit and move to 14 using that roll; no second roll or ordinary doubles bonus; jail state resets. |
| B-04 | Start jailed with a card and a scripted non-double roll. | Card takes priority over a doubles attempt; return card and roll normally; attempts remain zero. |
| B-05 | Exit on `(6, 6)` to Chance 22; draw Advance to Go. | Resolve destination card and finish at 0; no extra roll; only 0 counted. |
| COUNT-01 | Complete normal, extra-roll, chained-card, and jail turns. | Exactly one final landing and one progress increment per completed turn; counts sum to completed turns. |
| RESET-01 | Increment all 40 square counters, some repeatedly, and progress; call `resetCounters()` twice. | All counters and progress are zero after either reset; subsequent increments work normally. |
| RESET-02 | Modify the array returned by `getLandingCounts()`. | Board counters are unaffected; returned array is a snapshot. |
| RESET-03 | Record landings at invalid indexes -1 and 40. | Existing API ignores them; valid counters and progress are unchanged. |
| RESET-04 | Start a fresh independent run using a new board and player. | Position 0, unjailed, no attempts/doubles/held cards, zero counters, two newly shuffled 16-card decks. |

For a full simulation reset, use a fresh board and player. `resetCounters()`
resets statistics only, not decks, held cards, player position, or jail state.
Dataset percentage, batch-output, and performance checks are deferred until
those output features are implemented.

## Automated checks

Compile the application and verification harness, then run the checks:

```bash
mkdir -p /tmp/monopoly-verification-out
javac -Xlint:all -d /tmp/monopoly-verification-out src/Monolopy/*.java test/Monolopy/MonopolyVerification.java
java -cp /tmp/monopoly-verification-out Monolopy.MonopolyVerification
```

The harness checks:

- The 40 board indexes, selected standard square names, and their types.
- Per-square landing counts, invalid-index handling, and counter reset behavior.
- 1,000 dice rolls for valid die values, totals, and doubles detection.
- Forward and backward board wraparound and movement by a dice total.
- Extra rolls after first and second doubles, and immediate jail/turn-end/reset
  behavior on the third consecutive double.
- Community Chest Advance to Go and Go to Jail movement, destination landing
  resolution, and unchanged position for non-movement cards.
- Jail entry from square 30, both card decks, and third doubles; jail position
  10, persistent jail status, turn-state reset, and non-jailed Just Visiting.
- Both decks have 16 uniquely identified cards with identifiable effects.
- Draw, empty-deck behavior, discard piles, and automatic reshuffling.
- Separate tracking of a drawn Get Out of Jail Free card in a player's inventory.
- Jail-free card acquisition from both decks, use before rolling on a jailed
  turn, return to the originating discard pile, and subsequent reshuffling.
- Each deck totals 16 cards across draw pile, discard pile, and held cards;
  duplicate ownership and repeat use are prevented.
- Strategy A uses a held card first; otherwise assumes payment, exits on the
  next turn, rolls from square 10, and resolves the destination and final count.
- Strategy B prioritizes a held card, attempts doubles once on each of three
  jail turns, moves on success without an extra roll, and pays/exits on turn
  four after three failures. Checks cover success on each attempt, destination
  card resolution, attempt resets, and final landing counts.
- Complete turns with chained Chance-to-Community-Chest movement, card-induced
  jail ending a doubles turn, and non-movement cards allowing extra rolls.
- Exactly one final landing and one progress increment per completed turn,
  including turns spent in jail; intermediate squares are not counted.
- Runner configuration validation, optional seeds, three independent runs per
  strategy, seeded batch replay, standalone run replay, and all four required
  turn counts (1,000 through 1,000,000) for both strategies.
- Deterministic regular movement and passive-square turns, every Chance and
  Community Chest card, and nearest railroad/utility from all Chance origins.
- Twenty exhaustion/reshuffle cycles per deck, repeated all-counter resets,
  snapshot isolation, and independent board/player initialization.
- 1,000 turns per jail strategy with fixed non-double rolls and randomized
  decks; per-turn position, progress, landing totals, deck conservation, and
  maximum consecutive jail-stay assertions.

Detailed executed movement and square-resolution evidence is recorded in
[test-results.md](test-results.md).

Run the five-turn console simulation as an integration smoke test:

```bash
java -cp /tmp/monopoly-verification-out Monolopy.Monopoly
```

Expected output includes the 40-square board, five completed turns, landing
statistics, deck status, and a final total of five moves.

## Verification record

| Date | Command/check | Result |
|---|---|---|
| 2026-12-06 | Report results and analysis | Figures checked against `data/summary.csv`; distribution distances recomputed for all four sizes; documented in `RESULTS_AND_ANALYSIS.md` |
| 2026-12-06 | Million-turn strategy comparison and anomaly review | Documented in `STRATEGY_COMPARISON.md`; 80 dataset shapes/totals, unique seeds/count vectors, recurring leaders, and jail differences reviewed; no observed integrity defect |
| 2026-12-06 | Results summary generation and independent CSV verification | Passed; 320 averages recomputed from all 80 input datasets, eight percentage totals equal 100, and all rankings verified; saved in `data/SUMMARY.md` and `data/summary.csv` |
| 2026-12-06 | Strategy B batch generation | Passed; 40 labeled CSV datasets saved in `data/strategy-b`, 40 squares per file, counts sum to turns and percentages sum to 100 |
| 2026-12-06 | Strategy A batch generation | Passed; 40 labeled CSV datasets saved in `data/strategy-a`, 40 squares per file, counts sum to turns and percentages sum to 100 |
| 2026-12-06 | Jail-card and Strategy A/B verification, including per-attempt counter assertions | Passed; no failures or production fixes; detailed evidence in `test-results.md` |
| 2026-12-06 | Simulation runner verification | Passed; both strategies at 1,000, 10,000, 100,000, and 1,000,000 turns; each result has 40 counters summing to its turn count; seeded batches and standalone replays match |
| 2026-12-06 | `SimulationRunner B 1000 2 42` CLI smoke check | CSV header and per-run landing rows produced without turn traces |
| 2026-12-06 | Edge-case and 2,000-turn integrity checks | Passed; no defects observed; scope and evidence in `test-results.md` |
| 2026-12-06 | Expanded movement and square-resolution suite | Passed; all 32 cards, nearest destinations, special squares, doubles, jail, and final counts; see `test-results.md` |
| 2026-12-06 | Verification harness compile and run (commands above) | Passed; both jail strategies, attempt timing, destination resolution, complete turns, jail-free card returns, and 16-card conservation |
| 2026-12-06 | Five-turn simulation smoke test (command above) | Passed; output showed 40 squares and completed five turns |

## Scope notes

The simulator identifies card effects, but it does not track money, property, or
repairs. A jailed player automatically uses the first held Get Out of Jail Free
card before rolling, returns it to its original deck, and moves on that turn.
Strategy A is the current jail-exit behavior: without a held card, payment of
$50 is assumed and the player exits before rolling on the next turn. Money is
not tracked. Strategy B attempts doubles on the first three jail turns, moving
by the successful roll without an extra roll. After three failures, it assumes
payment and rolls normally on the fourth turn. Both strategies use a held card
first and reset jail attempts when entering or leaving jail.
