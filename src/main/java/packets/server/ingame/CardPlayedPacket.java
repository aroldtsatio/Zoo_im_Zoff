package packets.server.ingame;

import packets.shared.InGamePacket;

public class CardPlayedPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final int cardId;
    public final int numCards;

    public CardPlayedPacket(int cardId, int numCards) {
        this.cardId = cardId;
        this.numCards = numCards;
    }

}
