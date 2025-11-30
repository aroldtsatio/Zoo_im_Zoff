package packets.server.ingame;

import assets.Card;
import packets.shared.InGamePacket;

import java.util.ArrayList;

public class GameStateUpdatePacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final ArrayList<Card> newHand;
    public final Card playedCard;

    public GameStateUpdatePacket(ArrayList<Card> newHand, Card playedCard) {
        this.newHand = newHand;
        this.playedCard = playedCard;
    }
}
