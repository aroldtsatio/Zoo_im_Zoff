package assets;

import java.util.ArrayList;

public class Hand {
    private ArrayList<Integer> hand = new ArrayList<>();

    public Hand(ArrayList<Integer> hand){
        for(int cardId : hand){
            this.hand.add(cardId);
        }
    }

    public ArrayList<String> getCardsName(){
        ArrayList<String> names = new ArrayList<>();
        for(Integer cardId : hand){
            names.add(Deck.getCard(cardId).getName());
        }
        return names;
    }

    public void removeCard(int cardId){
        hand.remove(cardId);
    }

    public boolean containsCard(int cardId){
        return hand.contains(cardId);
    }

    public ArrayList<Integer> getCards(){
        return hand;
    }
}
