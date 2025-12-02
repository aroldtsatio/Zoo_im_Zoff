package packets.server.ingame;

import packets.shared.InGamePacket;
import shared.Deck;

public class CardPlayedPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final int cardId;

    public CardPlayedPacket(int cardId) {
        this.cardId = cardId;
    }

    @Override
    public String toString() {
        return "PlayCardPacket{ cardName='" + Deck.getCard(cardId).getName() + "'}";
    }
}
