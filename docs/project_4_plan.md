# CS 2430 — Project Plan (Plan + Trace)

Programming Project 4 (Team): Monopoly Simulation. Updated at least twice per project; each Done task includes an evidence pointer. The detailed 36-card backlog is in `docs/Ticket_List.xlsx`; the tasks below group those cards (card numbers shown in the Notes column).

## 1) Project Information

- **Course / Term:** CS 2430, section 501 / Term 2026
- **Project:** Project 4 (Team) – Monopoly Simulation
- **Team:** CADD 
- **Start Date:** 11/18/2026
- **Due Date:** 12/06/2026
- **Checkpoint Date (mid-project):** 11/29/2026

## 2) Team & Roles

Roles are assigned per project and rotate between projects. Each member holds a different role than in Project 3.

- **David Arreola – Implementation Lead:** builds the simulation engine (board, decks, turns, both jail strategies); integrates modules; keeps main branch healthy.
- **Colin Nykanen – Verification Lead:** creates test plan and edge cases; validates outputs and datasets; documents verification evidence.
- **Dayanna Porta – Communications Lead:** assembles report/video; writes README and CONTRIBUTIONS.md; tracks deliverables; merges documentation.

## 3) Repository & Access

- **Platform:** GitHub
- **Repository URL:** https://github.com/colinanyk/Project-4/tree/develop
- **Repo Structure Requirement:** Include /docs with Project Plan, Scope, and Design Notes.

## 4) Milestones (Timeline)

| Milestone | Target Date | Owner | Definition of Done | Status (NS/IP/D) | Evidence Link / Pointer |
|---|---|---|---|---|---|
| 1. Setup + checkpoint docs | 11/29| Communications Lead | Repo created with README and /docs; instructor has viewer access; Project Plan and 2 design artifacts committed. | D| See commit (docs/proj_4_plan.md; docs/proj_4_scope.md; docs/proj_4_design-notes.md) |
| 2. Core engine + jail strategies | 12/01 | Implementation Lead | Board, decks, turn engine, Get Out of Jail Free tracking, and Strategies A and B run end-to-end. | NS | |
| 3. Verification complete | 12/03 | Verification Lead | Test plan written; movement, jail strategy, and edge-case tests pass or defects are documented. | NS | |
| 4. Data complete | 12/04| Implementation Lead | Batch runner works; 80 datasets saved and labeled; summary statistics and run summary produced. | NS | |
| 5. Report/video draft complete | 12/05 | Communications Lead | Report sections drafted; Section 8 questions answered; extra credit done; video outline + script notes. | NS | |
| 6. Final integration + submission | 12/06 | Team | README and CONTRIBUTIONS.md done; report, zip, and screencast submitted. | NS | |

## 5) Task Backlog (Assignments + Status)

| ID | Task | Owner | Due Date | Status (NS/IP/D) | Evidence Link / Pointer | Notes / Dependencies |
|---|---|---|---|---|---|---|
| 1 | Establish repository and project structure; invite instructor | Communications Lead | 11/29 | D | See commit | Card 1 |
| 2 | Assign and document team roles (plan + CONTRIBUTIONS.md) | Team | 11/29 | D | See commit (docs/proj_4_plan.md) | Card 2; CONTRIBUTIONS.md is task 14|
| 3 | Create Project Plan in /docs | Communications Lead | 11/29 | D | See commit (docs/proj_4_plan.md) | Card 3 |
| 4 | Design artifacts in /docs and checkpoint check | Communications Lead | 11/29 | D| See commit (docs/proj_4_scope.md; docs/proj_4_design-notes.md) | Cards 4, 5, 34; Scope + Design Notes chosen as the 2 artifacts |
| 5 | Implement 40 squares, landing counters, and Chance/Community Chest decks | Implementation Lead | 11/30 | NS | | Cards 6–8; after task 4 |
| 6 | Implement dice, movement, doubles, card movement, jail state, and full turn engine | Implementation Lead | 12/01| NS | | Cards 9–14; after task 5 |
| 7 | Implement Get Out of Jail Free tracking and Strategies A and B | Implementation Lead | 12/01 | NS | | Cards 15–17; after task 6 |
| 8 | Create simulation test plan | Verification Lead | 12/02 | NS | | Card 18; after tasks 5–7 |
| 9 | Verify movement, both jail strategies, and edge cases; log in docs/test-results.md | Verification Lead | 12/03 | NS | | Cards 19–21; after task 8 |
| 10 | Implement batch runner; run Strategy A and B (10 runs each at 4 values of n) | Implementation Lead; Communications Lead | 12/04 | NS | | Cards 22–24; after tasks 7 and 9 |
| 11 | Summary statistics and long-run analysis (top squares, A vs. B, anomalies) | Communications Lead; Verification Lead | 12/04 | NS | | Cards 25–26; after task 10 |
| 12 | Report: outline, methodology, results/analysis, final review and PDF export | Communications Lead; Team | 12/05 | NS | | Cards 27–30; after task 11 |
| 13 | Extra credit: bar chart or cross-validation with cited source | TBD | TBD | NS | | Card 31; optional |
| 14 | README and CONTRIBUTIONS.md | Communications Lead; Team | 12/05 | NS | | Cards 32–33 |
| 15 | Screencast (≤ 10 min, all members) and final submission packaging | Communications Lead; Team | 12/06 | NS | | Cards 35–36; after tasks 12 and 14 |

## 6) Verification Plan 

Owner: Colin Nykanen

- **Correctness checks / tests to run**
  - Rule tests: dice range 2–12, wraparound movement, three consecutive doubles send the player to Jail, Go to Jail square, and cards that move the player or send it to Jail.
  - Deck tests: each deck keeps 16 cards, and shuffle, discard, and reshuffle work; a Get Out of Jail Free card is held, used, and returned.
  - Strategy tests: Strategy A leaves Jail on the next turn; Strategy B tries doubles for up to 3 turns and leaves on the 4th; after leaving, the player rolls and moves that turn.
  - Dataset checks: counts sum to n and percentages sum to 100% for every dataset; all 80 datasets exist.
- **Edge cases**
  - Go Back 3 Spaces from Chance at 36 lands on Community Chest at 33; nearest railroad/utility cards; no card loops or stuck-in-Jail runs; reset between independent runs.
- **Expected vs. actual**
  - Document expected outputs for at least 3 representative cases in docs/test-results.md; Jail should be among the most-landed-on squares.
- **Performance and evidence**
  - Time one run at each n (up to 1,000,000 turns). Keep a results log with date, result, and a pointer to the commit.
  - Status: Not yet run.

## 7) Risks / Blockers

- **Card/jail rules interpreted differently (High, Implementation Lead):** document the chosen interpretation in /docs before coding decks.
- **Integration conflicts / broken builds (High/Med, Implementation Lead):** use PR reviews, merge small changes, and run tests before merge.
- **1,000,000-turn runs too slow (Med, Verification Lead):** time runs early and keep counters and the random generator efficient.

## 8) Update Log (Required: at least 2 per project)

- **11/29:** Project Plan created; roles chosen with the team; requirements mapped to tasks. Link: docs/proj_4_plan.md
- **11/29:** Scope and Design Notes drafted; plan tasks updated. Links: docs/proj_4_scope.md, docs/proj_4_design-notes.md
- **11/29:** Team Ticket List reviewed; plan milestones and tasks aligned with its 36 cards (grouped into 15 tasks). Link: docs/Ticket_List.xlsx
