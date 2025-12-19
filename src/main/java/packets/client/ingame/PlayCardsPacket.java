package packets.client.ingame;

import packets.shared.InGamePacket;

public class PlayCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final int cardId;
    public final int numCards;
    public final int numChameleons;
    public final int numMosquitos;

    public PlayCardsPacket(int cardId, int numCards, int numChameleons, int numMosquitos) {
        this.cardId = cardId;
        this.numCards = numCards;
        this.numChameleons = numChameleons;
        this.numMosquitos = numMosquitos;
    }
}
