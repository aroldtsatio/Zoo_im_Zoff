package packets;

import assets.Deck;

import java.io.Serializable;

public class PlayCardPacket implements Serializable {
    private static final long serialVersionUID = 1L;
    private int cardId;

    public PlayCardPacket(int cardId) {
        this.cardId = cardId;
    }

    public int getCardId(){
        return cardId;
    }

    @Override
    public String toString() {
        return "PlayCardPacket{ cardName='" + Deck.getCard(cardId).getName() + "'}";
    }

}
