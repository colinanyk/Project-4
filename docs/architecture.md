# Monopoly Movement Simulator Architecture

## Purpose

This document defines the major components and data flow for the Monopoly
movement simulator. It is the implementation reference for the board, players,
dice, card decks, jail behavior, turn engine, and simulation output.

## Component Responsibilities

| Component | Responsibility |
|---|---|
| `SimulationRunner` (`Monopoly.main`) | Reads configuration, creates the board and players, runs the requested number of turns, and prints the report. |
| `MonopolyBoard` | Owns the ordered 40-square board and the Chance and Community Chest decks. Converts square indices into `Square` objects and tracks landing counts. |
| `Square` / `SquareType` | Represents one board position and classifies its behavior, such as GO, property, railroad, utility, tax, card, jail, or special square. |
| `Player` | Stores the player name, board position, consecutive-doubles count, jail state, and jail exit resources. |
| `DiceRoll` | Represents a two-die roll and exposes its total and whether it is doubles. Dice randomness belongs to the dice component. |
| `MovementEngine` / `MonopolyTurnEngine` | Rolls dice, applies wrap-around movement, resolves landing effects, and coordinates complete turns. |
| `CardDeck` | Stores shuffled cards and discarded cards, draws cards, and reshuffles discarded cards when necessary. Chance and Community Chest decks provide different card sets. |
| `JailStrategy` | Determines how a player leaves jail: through doubles, a Get Out of Jail Free card, or the configured payment rule. |
| `SimulationReport` / output | Collects final positions and aggregate landing statistics and formats console output. |

## Board Representation

The board is an ordered array or list of exactly 40 `Square` objects. Each
square has:

- a board index from `0` through `39`;
- a display name;
- a `SquareType`;
- optional type-specific data or behavior.

`GO` is index `0`. Position `10` is Jail. Index `30` is Go to Jail. Movement
uses modular arithmetic:

```text
newPosition = (oldPosition + rollTotal) mod 40
```

This gives one GO pass whenever movement wraps from position 39 to 0. Returning
to index 0 does not depend on board order or separate wrap logic in callers.

The board owns the Chance and Community Chest deck instances. It also stores
landing counts by square index and can expose an immutable snapshot to reporting
code.

## Player State

Each player is represented by a `Player` value containing:

```text
name
position
consecutiveDoubles
isInJail
jailTurns
getOutOfJailCards
```

These states have distinct responsibilities:

- `position` is `-1` only while an implementation is resolving jail; it does
  not need to be persisted when the board has an explicit Jail position.
  Prefer the canonical position `10` plus `isInJail`.
- `consecutiveDoubles` applies only within one turn.
- `isInJail` indicates whether the player is currently held.
- `jailTurns` counts turns already spent in jail.
- `getOutOfJailCards` counts owned release cards.

The turn engine should mutate player state only through movement and jail APIs
or methods exposed by `Player`. `Player` should not create dice rolls or shuffle
decks.

## Dice and Movement

`DiceRoll` is produced once per roll and includes the values of both dice and
their total. `MonopolyTurnEngine` is responsible for:

1. requesting a roll;
2. updating consecutive-doubles state;
3. sending the player to Jail after a third doubles roll;
4. moving the player by the roll total;
5. awarding for passing GO;
6. resolving the landing square;
7. ending the turn or continuing for another roll if doubles are rolled.

A turn is complete when the player rolls non-doubles, is sent to Jail, or reaches
three consecutive doubles. Square effects may alter movement or jail state before
the turn result is returned.

## Card and Deck Components

The shared deck component supports:

- initialization from a card-definition list;
- random shuffling;
- drawing the next card;
- discard tracking;
- reshuffling discarded cards when the draw pile is empty.

Chance and Community Chest card types should be separate deck configurations.
Each card defines an action rather than being implemented as free-form console
text. Example action categories include collect, pay, move to position, move
by offset, go to Jail, and Get Out of Jail Free.

The turn engine resolves card actions through a card-effect handler. Card
processing may update player position or jail state but should not directly
modify the board's landing counts.

## Jail Strategy

`JailStrategy` selects policy A or B through the turn-engine constructor.
The one-argument constructor defaults to A. Both policies use a held Get Out
of Jail Free card first and return it to its originating deck.

Strategy A otherwise assumes payment and exits before rolling on the next turn.
Strategy B otherwise rolls once per jail turn for up to three turns. A successful
doubles attempt leaves jail and moves by that roll without an extra roll. A
failed attempt ends the turn in jail. After three failures, the fourth turn
assumes payment and rolls normally. Money is not tracked.

`Player` stores jail status separately from position and tracks failed/attempted
jail rolls across turns. Jail entry and exit reset the attempt counter. The
engine resolves destination effects and records exactly one final landing per
turn, including failed jail attempts.

## Simulation Runner and Data Output

`SimulationRunner.run(strategy, turns, runs, seed)` returns an immutable list of
`SimulationResult` records containing strategy, run number, turn count, run seed,
and 40 landing counts. The optional batch seed generates a distinct random seed
for each independent run. `runSingle` replays a recorded run seed directly.

For each run, it creates dependencies in this order:

```text
1. Create a fresh Random from the run seed.
2. Create MonopolyBoard and shuffled decks with that random source.
3. Create fresh player state at Go.
4. Create MonopolyTurnEngine with the selected strategy and random source.
5. Run the configured number of complete turns.
6. Verify count totals and collect an immutable result.
```

Dice, initial deck shuffles, and later reshuffles all use the same per-run random
source, so replay does not depend on previous runs. Batch traces are suppressed
through an engine output stream rather than changing global standard output.
The runner CLI prints CSV rows for all 40 square counts with run metadata.
`Monopoly.main` retains the five-turn interactive-style console trace.

## Data Flow

```text
SimulationRunner
      |
      | creates
      v
MonopolyBoard ---> Square[]
      |                 |
      | owns             | type and name
      v
ChanceDeck / CommunityChestDeck

SimulationRunner
      |
      +--> Player
      |
      +--> JailStrategy
      |
      v
MonopolyTurnEngine
      |
      +--> DiceRoll
      +--> MonopolyBoard.getSquare(position)
      +--> CardDeck.draw()
      +--> JailStrategy.resolveTurn(player)
      |
      v
TurnResult / player-state changes
      |
      v
SimulationRunner / SimulationReport
```

The flow for one turn is:

```text
runTurn(player)
  -> reset turn-only doubles state
  -> JailStrategy or DiceRoll
  -> MovementEngine moves with modulo 40
  -> board resolves landing
  -> card deck returns a Card when applicable
  -> player and landing statistics are updated
  -> turn result is returned to the runner
  -> report records the result
```
