package Monolopy;

public enum SquareType {
    GO("GO"),
    PROPERTY("PROPERTY"),
    CHANCE("CHANCE"),
    COMMUNITY_CHEST("COMMUNITY_CHEST"),
    JAIL("JAIL"),
    GO_TO_JAIL("GO_TO_JAIL"),
    RAILROAD("RAILROAD"),
    UTILITY("UTILITY"),
    TAX("TAX"),
    SPECIAL("SPECIAL");

    private final String displayName;

    SquareType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
