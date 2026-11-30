# Monopoly Prototype

A console-based Monopoly movement simulator for CS 2430.

## Requirements

- Java Development Kit (JDK) 21 or later
- A terminal or Java IDE

## Run from the Terminal

From the project directory:

```bash
javac -d out Monopoly.java
java -cp out Monolopy.Monopoly
```

Compiled `.class` files are placed in the `out` directory.

## Run in IntelliJ IDEA

1. Open the project directory in IntelliJ IDEA.
2. Open `Monopoly.java`.
3. Select **Run > Run 'Monopoly.main()'**, or use the run button beside the
   `main` method.

## Output

The program initializes the board, simulates turns for a player, and prints
landing and deck status statistics.

## Architecture

The major components and data flow are documented in
[docs/architecture.md](docs/architecture.md).

Turn, movement, doubles, card, jail, and landing pseudocode is documented in
[docs/pseudocode.md](docs/pseudocode.md).
