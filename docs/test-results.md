# Movement and Square-Resolution Results

Execution date: 2026-12-06. Tests run against the working tree using JDK 21.
Scenarios are defined in [VERIFICATION.md](VERIFICATION.md); automated assertions
are in `test/Monolopy/MonopolyVerification.java`.

## Reproduce

```bash
javac -Xlint:all -d /tmp/monopoly-verification-out src/Monolopy/*.java test/Monolopy/MonopolyVerification.java
java -cp /tmp/monopoly-verification-out Monolopy.MonopolyVerification
```

Compilation and execution both exited with code 0. Output included:

```text
PASS: regular movement, wraparound, passive squares, and all 32 card effects.
All Monopoly verification checks passed.
```

## Expected vs. Actual

| Scenarios | Expected | Observed result |
|---|---|---|
| MOVE-01 | From 0, roll (1, 2), finish at 3. | Passed; position 3 and exactly one landing at 3. |
| MOVE-02, MOVE-03 | Valid dice, correct totals/doubles, reject values outside 1–6. | Passed; 1,000 random rolls and invalid-value assertions. |
| WRAP-01, WRAP-02 | 38 + 5 → 3; 2 - 5 → 37. | Passed; movement calculations match. |
| Integrated forward wrap | From 38, roll (1, 2), finish at 1. | Passed; only square 1 counted. |
| DOUBLE-01 | Two doubles grant extra rolls; final non-double ends at 13. | Passed; three rolls, one landing at 13, doubles reset. |
| DOUBLE-02 | Third double sends player to 10 instead of moving to 18. | Passed; no fourth roll, jailed status set, only 10 counted. |
| SPECIAL-01, SPECIAL-02 | Go to Jail ends turn; Just Visiting is not jailed. | Passed; doubles do not grant an extra roll after jail entry. |
| SPECIAL-03 | Free Parking, taxes, railroad, utility, and property do not move the player again. | Passed; destination and single final count preserved. |
| CARD-01, CARD-02, CARD-03, CARD-08 | All 16 Chance and 16 Chest cards apply their typed location effect; non-movement cards leave position unchanged. | Passed; expected destinations, jail status, held cards, and discards asserted for every card. |
| CARD-04 | Chance 36 → Chest 33 → Go 0. | Passed; both cards discarded and only 0 counted. |
| CARD-05 | Doubles to Chance 36 → Chest 33 → jailed 10. | Passed; turn ended without an extra roll and only 10 counted. |
| CARD-06 | Nearest railroad from 7/22/36 → 15/25/5. | Passed for both nearest-railroad cards at all three origins. |
| CARD-07 | Nearest utility from 7/22/36 → 12/28/12. | Passed at all three origins, including wraparound. |
| JAIL-01 | Square, Chance, Chest, and third doubles all set jail state at 10. | Passed; entry flag and doubles reset asserted. |
| COUNT-01 | One final landing and progress increment per completed turn. | Passed for normal turns, doubles, chained cards, jail entry, and both jail strategies. |

No defects were observed in these executed scenarios. This is not a claim that
every planned scenario has been executed; for example, exhaustive board-reference
comparison and shuffle-order observation remain outside these results.

## Jail Strategy Results

Execution date: 2026-12-06. Re-ran the commands above after adding per-square
counter assertions for successful Strategy B exits on attempts one, two, and
three. Compilation and execution exited with code 0, ending with
`All Monopoly verification checks passed.`

| Scenarios | Expected | Observed result |
|---|---|---|
| HAND-01 | Cards from both decks are held separately; no use while visiting; duplicate acquisition rejected. | Passed; two held cards, 15 discarded cards per deck, duplicate rejection and non-jailed use checks passed. |
| HAND-02, HAND-03 | Use a held card before rolling; return it to its original deck; preserve 16-card totals. | Passed for both decks; each exit moved 10 → 13, consumed one card, and returned it only to the originating discard pile. |
| A-01 | No card: assume payment and exit on the next turn, then roll (1, 2). | Passed; unjailed at 13, one roll, cleared entry flag, one landing and progress increment. |
| A-02 | Held card: use it instead of payment, then move normally. | Passed with both Chance and Chest cards; card removed and returned, unjailed at 13. |
| A-03 | Payment exit → Chest 17 → Advance to Go. | Passed; final position 0, destination card discarded, only Go counted. |
| B-01 | Three failed doubles attempts each end the turn in jail. | Passed; attempts increased 1 → 2 → 3, one roll per turn, three final landings at 10. |
| B-02 | Exit by assumed payment on turn four after three failures. | Passed; fourth roll (1, 2) moved to 13; attempts reset; counts were 10:3 and 13:1, progress 4. |
| B-03 | Successful doubles on any of attempts one, two, or three move once without an extra roll. | Passed for each attempt; (2, 2) moved to 14; no extra roll; jail/doubles counters reset; prior failures counted at 10 and exit counted once at 14. |
| B-04 | Held card takes priority over jail doubles attempts. | Passed; card used and returned, normal (1, 2) roll moved to 13, attempts remained zero. |
| B-05 | Successful (6, 6) exit → Chance 22 → Advance to Go. | Passed; final position 0, only Go counted, no extra roll. |
| JAIL-03 | New jail entry clears old attempt history. | Passed; attempts zero after re-entry. |

No failures were observed in this verification run; no production fixes were
needed. The additional counter assertions strengthen evidence rather than
correcting a detected defect.

## Edge-Case and Progress Results

Execution date: 2026-12-06. The same compile/run commands above exited with code
0 after adding exhaustion, reset, independent-state, and long-run assertions.
Output ended with:

```text
PASS: resets, independent state, 20 exhaustion cycles per deck, and 1,000 turns per strategy.
All Monopoly verification checks passed.
```

| Scenarios | Expected | Observed result |
|---|---|---|
| DECK-02, DECK-03 | Empty decks return null without discards; available discards reshuffle on the next draw. | Passed across 20 exhaustion cycles for each deck; each cycle drew 16 unique cards. |
| RESET-01 | All 40 counters and progress reset repeatedly; increments work afterward. | Passed; each counter incremented twice, two resets cleared everything, subsequent square-39 increment worked. |
| RESET-02 | Counter snapshots cannot mutate board state. | Passed; setting snapshot index 0 to 99 left the board count at 2. |
| RESET-04 | New board/player provide independent initialization. | Passed after dirtying prior state: position 0, no jail/attempts/doubles/held cards, zero counts/progress, fresh 16-card decks with empty discards. |
| Statistics-only reset | Reset does not silently reset player, held cards, or decks. | Passed; prior jail state, attempt history, held Chance card, and discard pile remained intact. |
| COUNT-01 and progress | Every turn returns a valid position, counts sum to turns, progress advances, decks retain 16 cards including held cards. | Passed after every turn for 1,000 turns per strategy. |
| Stuck-state investigation | Strategy A exits by the next turn; Strategy B exits after at most three failed attempts, on turn four. | Passed; consecutive jailed turns never exceeded one for A or four for B. Both runs completed. |

No defects were observed and no production fixes were needed. Long-run rolls
were fixed at (1, 2); decks used normal randomized shuffling. Separate tests
cover doubles and explicit chained movement. Completing these finite runs is
evidence against stuck states in the executed paths, not proof that every
possible random sequence is loop-free.
