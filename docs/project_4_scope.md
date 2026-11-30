# Project 4 Scope – Monopoly Simulation

**Team:** CADD| **Members:** David Arreola, Anna Le, Colin Nykanen, Dayanna Porta Ayllon | **Course:** CS 2430, section 501 | **Project:** Programming Project 4 

This scope document defines the required features, constraints, deliverables, and out-of-scope items of Programming Project 4.

## Required features

- **Board and data structures:** 40 squares with name/type, a total-move counter, a landing counter for each square, and shuffled Chance and Community Chest decks with a discard pile that is reshuffled when empty.
- **Turn engine:** roll two dice, move forward with wraparound, track consecutive doubles (the third double sends the player to Jail), resolve Chance/Community Chest cards and the Go to Jail square, and count the landing after all movement effects.
- **Two jail-exit strategies:** Strategy A (use a Get Out of Jail Free card if held, otherwise pay and leave on the next turn) and Strategy B (use the card if held, otherwise try for doubles up to 3 turns, then pay and leave on the 4th).
- **Batch runs:** 10 independent simulations per strategy at n = 1,000, 10,000, 100,000, and 1,000,000 turns, for 80 datasets total. Each dataset prints raw counts and percentages for all 40 squares.
- **Comparison output:** a printed summary of the top 3–5 squares for each strategy, whether Strategy A and B converge at n = 1,000,000, and any anomalies.
- **Extra credit (optional):** a bar chart of the n = 1,000,000 results, or a comparison to a published Monopoly distribution with a citation.

## Constraints

- Rules follow the 2018 U.S. classic version, with a single player.
- One primary programming language for the whole team, and the program runs without modification on a standard environment.
- Every major code block is commented, and each source file has the required header (team name, members, course/section, project name).
- Output must be easy to copy into the report (tables, CSV-style lines, or labeled sections).
- The $50 jail payment is assumed, since money is not tracked.

## Deliverables

The deliverables are the GitHub link, a report, and a video where we all participate in them.

## Out-of-scope items

- Money, rent, property purchases, auctions, trading, and houses/hotels.
- Multiple players or player-versus-player strategy (only discussed conceptually in the report).
- Any graphical game interface.
