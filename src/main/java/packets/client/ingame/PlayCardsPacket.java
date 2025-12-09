package packets.client.ingame;

import packets.shared.InGamePacket;

public class PlayCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final int cardId;
    public final int numCards;

    public PlayCardsPacket(int cardId, int numCards) {
        this.cardId = cardId;
        this.numCards = numCards;
    }
}
