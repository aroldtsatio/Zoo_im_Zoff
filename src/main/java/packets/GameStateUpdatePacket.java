package packets;

import assets.Card;
import java.io.Serializable;
import java.util.ArrayList;

public class GameStateUpdatePacket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Card> newHand;
    private final Card playedCard;

    public GameStateUpdatePacket(ArrayList<Card> newHand, Card playedCard) {
        this.newHand = newHand;
        this.playedCard = playedCard;
    }

    public ArrayList<Card> getNewHand() {
        return newHand;
    }

    public Card getPlayedCard() {
        return playedCard;
    }
}
