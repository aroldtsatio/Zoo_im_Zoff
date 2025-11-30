package packets.client.ingame;

import assets.Deck;

import java.io.Serializable;

public class PlayCardPacket implements Serializable {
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
