package Monolopy;

import java.util.List;
import java.util.Random;

public class ChanceDeck extends CardDeck {
    private static final List<MonopolyCard> CARDS = List.of(
            card("CHANCE_01", "Advance to Boardwalk", CardEffect.ADVANCE_TO, 0, 39),
            card("CHANCE_02", "Advance to Go. Collect $200", CardEffect.ADVANCE_TO, 200, 0),
            card("CHANCE_03", "Advance to Illinois Avenue. If you pass Go, collect $200",
                    CardEffect.ADVANCE_TO, 200, 24),
            card("CHANCE_04", "Advance to St. Charles Place. If you pass Go, collect $200",
                    CardEffect.ADVANCE_TO, 200, 11),
            card("CHANCE_05", "Advance token to nearest Utility",
                    CardEffect.ADVANCE_TO_NEAREST_UTILITY, 0, -1),
            card("CHANCE_06", "Advance token to nearest Railroad. Pay twice the rent if owned",
                    CardEffect.ADVANCE_TO_NEAREST_RAILROAD, 0, -1),
            card("CHANCE_07", "Advance token to nearest Railroad. Pay twice the rent if owned",
                    CardEffect.ADVANCE_TO_NEAREST_RAILROAD, 0, -1),
            card("CHANCE_08", "Bank pays you dividend of $50", CardEffect.COLLECT, 50, -1),
            card("CHANCE_09", "Get Out of Jail Free", CardEffect.GET_OUT_OF_JAIL_FREE, 0, -1),
            card("CHANCE_10", "Go back 3 spaces", CardEffect.MOVE_BACK, 3, -1),
            card("CHANCE_11", "Go directly to Jail", CardEffect.GO_TO_JAIL, 0, -1),
            card("CHANCE_12", "Make general repairs: pay $25 per house and $100 per hotel",
                    CardEffect.REPAIRS, 0, -1),
            card("CHANCE_13", "Pay poor tax of $15", CardEffect.PAY, 15, -1),
            card("CHANCE_14", "Take a trip to Reading Railroad. If you pass Go, collect $200",
                    CardEffect.ADVANCE_TO, 200, 5),
            card("CHANCE_15", "You have been elected Chairman of the Board. Pay each player $50",
                    CardEffect.PAY_EACH_PLAYER, 50, -1),
            card("CHANCE_16", "Building loan matures. Collect $150", CardEffect.COLLECT, 150, -1)
    );

    public ChanceDeck() {
        super(CARDS);
    }

    public ChanceDeck(Random random) {
        super(CARDS, random);
    }

    private static MonopolyCard card(
            String id, String description, CardEffect effect, int amount, int destination) {
        return new MonopolyCard(id, description, effect, amount, destination);
    }
}
