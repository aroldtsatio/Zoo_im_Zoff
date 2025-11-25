package server;

import assets.Card;
import java.util.ArrayList;
import java.util.List;

public class Player {

    private final int id;
    private final String name;
    private final List<Card> hand = new ArrayList<>();

    public Player(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return hand;
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public boolean removeCard(Card card) {
        return hand.remove(card);
    }
}
