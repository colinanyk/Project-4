package Monolopy;

public class Square {
    private final int index;
    private final String name;
    private final SquareType type;
    private int landingCount;

    public Square(int index, String name, SquareType type) {
        this.index = index;
        this.name = name;
        this.type = type;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public SquareType getType() {
        return type;
    }

    public int getLandingCount() {
        return landingCount;
    }

    public void recordLanding() {
        landingCount++;
    }

    public void resetLandingCount() {
        landingCount = 0;
    }

    @Override
    public String toString() {
        return "Square(" + index + ", " + name + ", " + type + ")";
    }
}
