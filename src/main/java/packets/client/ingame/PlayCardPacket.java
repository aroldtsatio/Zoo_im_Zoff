package packets.client.ingame;

import packets.shared.InGamePacket;
import shared.Deck;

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
