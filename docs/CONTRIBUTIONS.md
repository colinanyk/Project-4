# Contributions

Team CADD (Colin, Anna, David, Dayanna), CS 2430, Fall 2026
Repository: https://github.com/colinanyk/Project-4/tree/develop

## Attribution Basis

This account combines the supplied Project 4 Trello export, the project plan,
and repository history. A card assigned to a member and placed in Done is
treated as the board's record of that member's responsibility, not proof that
they worked alone. Commit and file links provide supporting implementation
evidence. Unassigned cards are not attributed to a person without other evidence.

The export lists Colin, David, and Dayanna as board members; Anna is listed in
the project scope but has no member entry or assigned card in this export.
All team members verified the README instructions, as confirmed by the team.

## Members, Roles, and Work

| Member | Assigned project role | Documented contributions |
|---|---|---|
| Colin Nykanen (`colinanyk`) | Verification Lead | Established the repository and structure; designed the architecture and turn pseudocode; completed the board, counters, decks, dice, doubles, Chance movement, jail state, complete-turn integration, jail-card tracking, and both jail strategies. Developed the verification plan and tested movement, jail policies, resets, and edge cases. Built the batch runner, generated both strategies' datasets, summarized distributions, investigated anomalies, and produced the chart, report sections, report export, and run instructions. The Trello board assigns these completed tasks to Colin, extending beyond his initial verification role. |
| David Arreola (`Darkness9823`) | Implementation Lead | Created the initial `Monopoly.java` prototype, providing the starting implementation for later restructuring and integration. The project plan assigns him engine implementation and integration oversight; the supplied Trello export does not assign him individual cards, so subsequent completed implementation tasks are not attributed to him solely from that planned role. |
| Dayanna Porta (`DayannaP03`) | Communications Lead | Created and revised the project plan, scope, design notes, task list, and early contributions documentation. Managed documentation/checkpoint merges and merged the initial prototype. Trello assigns her the completed role-assignment and project-plan tasks. |
| Anna Le | Not specified in the supplied project plan/export | Participated in team verification of README instructions according to the team's confirmation. No additional individual implementation, writing, or assigned-role evidence is available in the supplied export; further attribution requires team confirmation. |

## Responsibility and Evidence Pointers

| Work area | Member / evidence |
|---|---|
| Repository, architecture, pseudocode | Colin: [repository card](https://trello.com/c/gR4kFGTQ), [architecture card](https://trello.com/c/jtpRpeeE), [pseudocode card](https://trello.com/c/Sy1s6YFa); commits [dbc2202](https://github.com/colinanyk/Project-4/commit/dbc2202), [6dff662](https://github.com/colinanyk/Project-4/commit/6dff662), [5380af6](https://github.com/colinanyk/Project-4/commit/5380af6); `docs/architecture.md`, `docs/pseudocode.md`. |
| Initial prototype | David: [b81965f](https://github.com/colinanyk/Project-4/commit/b81965f), “Create Monopoly.java”; merged in #1. The original single-file prototype was subsequently split into `src/Monolopy/`. |
| Team planning and communication | Dayanna: [role assignment card](https://trello.com/c/L8om8jRe), [plan card](https://trello.com/c/VmxogpTM); commits [7aebeea](https://github.com/colinanyk/Project-4/commit/7aebeea), [e4736f8](https://github.com/colinanyk/Project-4/commit/e4736f8), [585e03a](https://github.com/colinanyk/Project-4/commit/585e03a), [0e98aff](https://github.com/colinanyk/Project-4/commit/0e98aff); `docs/project_4_plan.md`, `docs/project_4_scope.md`, `docs/proj_4_design-notes.md`; checkpoint/documentation merges #2, #3, #4, #5, #8, #9. |
| Movement, cards, and complete turns | Colin: [complete-turn card](https://trello.com/c/dg4cmNHB), [Chance movement card](https://trello.com/c/iYXRCGJS), [deck card](https://trello.com/c/DjbAkrUn); `MonopolyTurnEngine.completeTurn`, `handleSquare`, `processCard`, `CardDeck`, and `MonopolyBoard`; phase commits [c549407](https://github.com/colinanyk/Project-4/commit/c549407), [752ea29](https://github.com/colinanyk/Project-4/commit/752ea29). |
| Jail policies and card ownership | Colin: [jail-card card](https://trello.com/c/8v2xzCXO), [Strategy A card](https://trello.com/c/T2gNciGE), [Strategy B card](https://trello.com/c/f0KLa1Ec); `Player.sendToJail`, `useGetOutOfJailFreeCard`, and `MonopolyTurnEngine.completeTurn`. |
| Verification | Colin: [test plan](https://trello.com/c/0E5Luiqm), [movement verification](https://trello.com/c/EaJafbyi), [strategy verification](https://trello.com/c/oTgHkHPj), [edge cases](https://trello.com/c/z2OTbWhS); `test/Monolopy/MonopolyVerification.java`, `docs/VERIFICATION.md`, `docs/test-results.md`. |
| Independent runs, datasets, and statistics | Colin: [runner](https://trello.com/c/mulL2egN), [A runs](https://trello.com/c/VZIIOxcW), [B runs](https://trello.com/c/JkRJoxvA), [summary](https://trello.com/c/AkRkp2F4); `SimulationRunner`, `ResultsSummary`, `scripts/generate_datasets.py`, `data/strategy-a/`, `data/strategy-b/`, `data/summary.csv`. |
| Analysis, visualization, report, and README | Colin: [analysis](https://trello.com/c/Z8CHykwY), [chart](https://trello.com/c/cJgAuYJ6), [methodology](https://trello.com/c/XmmmXOMO), [results](https://trello.com/c/EFevcwts), [report integration](https://trello.com/c/Qyh9FoFp), [README](https://trello.com/c/2Gu3cQOB); `docs/METHODOLOGY.md`, `docs/RESULTS_AND_ANALYSIS.md`, `docs/STRATEGY_COMPARISON.md`, `docs/REPORT.pdf`, `scripts/generate_chart.py`, `scripts/export_report.py`; phase commits [fb4ed01](https://github.com/colinanyk/Project-4/commit/fb4ed01), [4f61626](https://github.com/colinanyk/Project-4/commit/4f61626). |

## Role Rotation

The project plan states that David, Colin, and Dayanna hold roles different
from Project 3. However, it does not identify their prior roles, and the
Trello role-assignment card's rotation checklist remains unchecked even though
the card is in Done. Anna's assigned role is also absent. Therefore, this
record documents the stated rotation policy but does not claim independent
verification that every member satisfied it. The team should supply prior
roles and Anna's assignment to complete that evidence.

## Unassigned and Remaining Deliverables

Community Chest movement and checkpoint preparation are marked Done but
unassigned in the export; their artifacts exist, but the board alone does not
identify an owner. The contributions card is assigned to Colin and shown
In Progress in the supplied snapshot.

The report PDF exists in `docs/REPORT.pdf`. The export places screencast
preparation and final submission packaging in TODO without assigned members;
completion is not claimed here. Weekly status reports and peer reviews are
submitted separately in Canvas and are not established by this export.
