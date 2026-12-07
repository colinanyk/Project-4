package Monolopy;

public record MonopolyCard(
        String id,
        String description,
        CardEffect effect,
        int amount,
        int destination
) {
    public MonopolyCard {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Card id must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Card description must not be blank");
        }
        if (effect == null) {
            throw new IllegalArgumentException("Card effect must not be null");
        }
    }

    public boolean isGetOutOfJailFree() {
        return effect == CardEffect.GET_OUT_OF_JAIL_FREE;
    }
}
