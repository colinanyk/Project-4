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
javac -d out Monopoly.java
java -cp out Monolopy.Monopoly
```

The compiled `.class` files are placed in the `out` directory.

## Run in IntelliJ IDEA

1. Open the project directory in IntelliJ IDEA.
2. Open `Monopoly.java`.
3. Select **Run > Run 'Monopoly.main()'**, or use the run button beside the
   `main` method.

The configured project SDK and output directory are also available in
`.idea/misc.xml`.

## Output

The program prints the initialized board, the first ten squares, five simulated
turns, landing statistics, remaining card deck status, and the final move count.

Turn, movement, doubles, card, jail, and landing pseudocode is documented in
[docs/pseudocode.md](docs/pseudocode.md).

The major components, responsibilities, state model, and data flow are documented
in [docs/architecture.md](docs/architecture.md).
