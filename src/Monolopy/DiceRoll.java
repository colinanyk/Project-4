package Monolopy;

import java.util.concurrent.ThreadLocalRandom;
import java.util.Random;

public class DiceRoll {
    private final int die1;
    private final int die2;

    public DiceRoll() {
        this(
                ThreadLocalRandom.current().nextInt(1, 7),
                ThreadLocalRandom.current().nextInt(1, 7)
        );
    }

    public DiceRoll(int die1, int die2) {
        if (die1 < 1 || die1 > 6 || die2 < 1 || die2 > 6) {
            throw new IllegalArgumentException("Die values must be between 1 and 6");
        }
        this.die1 = die1;
        this.die2 = die2;
    }

    public DiceRoll(Random random) {
        this(random.nextInt(6) + 1, random.nextInt(6) + 1);
    }

    public int getTotal() {
        return die1 + die2;
    }

    public int getDie1() {
        return die1;
    }

    public int getDie2() {
        return die2;
    }

    public boolean isDoubles() {
        return die1 == die2;
    }

    @Override
    public String toString() {
        return "DiceRoll(" + die1 + ", " + die2 + ")=" + getTotal();
    }
}
