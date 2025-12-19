package packets.client.ingame;

import packets.shared.InGamePacket;
import shared.CardsOnTable;

public class PlayCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final CardsOnTable cards;

    public PlayCardsPacket(CardsOnTable cards) {
        this.cards = cards;
    }
}
