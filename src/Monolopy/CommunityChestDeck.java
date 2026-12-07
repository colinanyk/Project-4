package Monolopy;

import java.util.List;
import java.util.Random;

public class CommunityChestDeck extends CardDeck {
    private static final List<MonopolyCard> CARDS = List.of(
            card("CHEST_01", "Advance to Go. Collect $200", CardEffect.ADVANCE_TO, 200, 0),
            card("CHEST_02", "Bank error in your favor. Collect $200",
                    CardEffect.COLLECT, 200, -1),
            card("CHEST_03", "Doctor's fee. Pay $50", CardEffect.PAY, 50, -1),
            card("CHEST_04", "From sale of stock you get $50", CardEffect.COLLECT, 50, -1),
            card("CHEST_05", "Get Out of Jail Free", CardEffect.GET_OUT_OF_JAIL_FREE, 0, -1),
            card("CHEST_06", "Go directly to Jail", CardEffect.GO_TO_JAIL, 0, -1),
            card("CHEST_07", "Holiday fund matures. Receive $100",
                    CardEffect.COLLECT, 100, -1),
            card("CHEST_08", "Income tax refund. Collect $20",
                    CardEffect.COLLECT, 20, -1),
            card("CHEST_09", "It is your birthday. Collect $10 from each player",
                    CardEffect.COLLECT_FROM_EACH_PLAYER, 10, -1),
            card("CHEST_10", "Life insurance matures. Collect $100",
                    CardEffect.COLLECT, 100, -1),
            card("CHEST_11", "Pay hospital fees of $100", CardEffect.PAY, 100, -1),
            card("CHEST_12", "Pay school fees of $50", CardEffect.PAY, 50, -1),
            card("CHEST_13", "Receive $25 consultancy fee",
                    CardEffect.COLLECT, 25, -1),
            card("CHEST_14", "You are assessed for street repairs",
                    CardEffect.REPAIRS, 0, -1),
            card("CHEST_15", "You have won second prize in a beauty contest. Collect $10",
                    CardEffect.COLLECT, 10, -1),
            card("CHEST_16", "You inherit $100", CardEffect.COLLECT, 100, -1)
    );

    public CommunityChestDeck() {
        super(CARDS);
    }

    public CommunityChestDeck(Random random) {
        super(CARDS, random);
    }

    private static MonopolyCard card(
            String id, String description, CardEffect effect, int amount, int destination) {
        return new MonopolyCard(id, description, effect, amount, destination);
    }
}
