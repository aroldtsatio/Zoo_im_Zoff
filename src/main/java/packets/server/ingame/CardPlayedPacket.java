package packets.server.ingame;

import packets.shared.InGamePacket;
import shared.CardsOnTable;

public class CardPlayedPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final CardsOnTable cards;

    public CardPlayedPacket(CardsOnTable cards) {
        this.cards = cards;
    }

}
