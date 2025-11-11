package client;

import java.util.ArrayList;
import assets.*;


public class PlayerHand {
    private ArrayList<Card> cards;

    public PlayerHand (ArrayList<Card> cards) {
        this.cards = cards;
    }

    public ArrayList<Card> getCards() {
        return cards;
    }
}
