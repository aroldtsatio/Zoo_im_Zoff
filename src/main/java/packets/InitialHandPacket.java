package packets;

import assets.Card;

import java.io.Serializable;
import java.util.ArrayList;

public class InitialHandPacket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Integer> cards;

    public InitialHandPacket(ArrayList<Integer> cards) {
        this.cards = cards;
    }

    public ArrayList<Integer> getCardsId() {
        return cards;
    }
}
