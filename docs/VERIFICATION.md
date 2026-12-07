# Verification

This document is the repeatable verification record for the Monopoly prototype.
Run commands from the repository root with JDK 21 or later.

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
- Complete turns with chained Chance-to-Community-Chest movement, card-induced
  jail ending a doubles turn, and non-movement cards allowing extra rolls.
- Exactly one final landing and one progress increment per completed turn,
  including turns spent in jail; intermediate squares are not counted.

Run the five-turn console simulation as an integration smoke test:

```bash
java -cp /tmp/monopoly-verification-out Monolopy.Monopoly
```

Expected output includes the 40-square board, five completed turns, landing
statistics, deck status, and a final total of five moves.

## Verification record

| Date | Command/check | Result |
|---|---|---|
| 2026-12-06 | Verification harness compile and run (commands above) | Passed; existing checks plus chained cards, jail turn termination, and one final landing/progress increment per turn |
| 2026-12-06 | Five-turn simulation smoke test (command above) | Passed; output showed 40 squares and completed five turns |

## Scope notes

The simulator identifies card effects, but it does not track money, property, or
repairs. Get Out of Jail Free cards are held in a player's inventory; using and
returning a held card to its deck is not currently implemented.
Jail status persists across turns at square 10. Jail-exit strategies are not yet
implemented, so a jailed player remains there without rolling on later turns.
