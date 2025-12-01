package packets.server.ingame;

import assets.Deck;
import packets.shared.InGamePacket;

public class PlayCardPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final int cardId;

    public PlayCardPacket(int cardId) {
        this.cardId = cardId;
    }

    @Override
    public String toString() {
        return "PlayCardPacket{ cardName='" + Deck.getCard(cardId).getName() + "'}";
    }
}
