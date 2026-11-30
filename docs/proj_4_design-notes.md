# Project 4 Design Notes

**Team:** CADD | **Course:** CS 2430, section 501 | **Project:** Programming Project 4 – Term 2026

1. **Board.** Array of 40 squares (index 0–39) storing name and type. GO = 0, Jail = 10, Go to Jail = 30; Chance at 7, 22, 36; Community Chest at 2, 17, 33.
2. **Counters.** A 40-element landing array plus a total-turns counter. One landing is counted per turn, on the final square after all effects, so counts sum to n. 
3. **Decks.** Each deck has 16 cards, shuffled at the start of every simulation. Used cards go to a discard pile, which is reshuffled when the draw pile is empty. A Get Out of Jail Free card stays with the player until used, then returns to the discard pile.
4. **Card effects.** Move first, then resolve the new square, since a card can land on another card square (for example, Go Back 3 Spaces from Chance at 36 lands on Community Chest at 33).
5. **Jail and strategies.** Three doubles, Go to Jail, or a card sends the player to square 10 and ends the turn. Both strategies share one turn engine and differ only in the jail-exit branch. After leaving Jail (by card, payment, or doubles), the player rolls, moves, and resolves the landing on that same turn.
6. **Invariants to test.** Position stays in 0–39; each deck always totals 16 cards (draw pile + discard + player's hand); counts sum to n; percentages sum to 100%.
7. **Assumptions and tradeoffs.** The $50 payment is assumed (no money tracked). Each simulation starts fresh (GO, new shuffled decks, zero counters). Single player only, so multi-player results may differ.
