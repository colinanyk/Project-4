# Monopoly Prototype

A console-based Monopoly prototype for CS 2430. Running the program initializes
the board, simulates five turns for one player, and displays landing and deck
statistics.

## Requirements

- Java Development Kit (JDK) 21 or later
- A terminal or Java IDE

## Run from the Terminal

From the project directory:

```bash
javac -d out src/Monolopy/*.java
java -cp out Monolopy.Monopoly
```

The compiled `.class` files are placed in the `out` directory.

## Run in IntelliJ IDEA

1. Open the project directory in IntelliJ IDEA.
2. Open `src/Monolopy/Monopoly.java`.
3. Select **Run > Run 'Monopoly.main()'**, or use the run button beside the
   `main` method.

The configured project SDK and output directory are also available in
`.idea/misc.xml`.

## Output

The program prints the initialized board, the first ten squares, five simulated
turns, landing statistics, remaining card deck status, and the final move count.
Each completed turn records one landing on its final square after all rolls and
card effects. Intermediate squares are not counted; the move count tracks turns.
Players keep Get Out of Jail Free cards until jailed, then use one before rolling
and return it to the originating deck's discard pile.
The turn engine uses jail Strategy A: if no card is held, the player is assumed
to pay $50 and leaves jail before rolling on the next turn.
To select Strategy B, construct the engine with
`new MonopolyTurnEngine(board, JailStrategy.B)`. Without a held card, it tries
doubles once per turn for three jail turns, then assumes payment on turn four.
Successful jail doubles move by that roll's total without granting an extra roll.

Turn, movement, doubles, card, jail, and landing pseudocode is documented in
[docs/pseudocode.md](docs/pseudocode.md).

The major components, responsibilities, state model, and data flow are documented
in [docs/architecture.md](docs/architecture.md).

Build and run the automated verification checks using
[docs/VERIFICATION.md](docs/VERIFICATION.md).
