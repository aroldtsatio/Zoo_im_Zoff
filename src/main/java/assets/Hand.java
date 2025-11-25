package assets;

import java.util.ArrayList;

public class Hand {
    private ArrayList<Card> hand = new ArrayList<>();

    public Hand(ArrayList<Integer> hand){
        for(int cardId : hand){
            this.hand.add(Deck.getCard(cardId));
        }
    }

    public ArrayList<String> getCardsName(){
        ArrayList<String> names = new ArrayList<>();
        for(Card card : hand){
            names.add(card.getName());
        }
        return names;
    }

    public void removeCard(int cardId){
        hand.remove(Deck.getCard(cardId));
    }

    public boolean containsCard(int cardId){
        return hand.contains(Deck.getCard(cardId));
    }

    public ArrayList<Card> getCards(){
        return  hand;
    }
}
