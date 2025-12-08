package shared;

import java.util.ArrayList;
import java.util.Collections;

public class Hand {
    private ArrayList<Integer> hand = new ArrayList<>();

    public Hand(ArrayList<Integer> hand){
        for(int cardId : hand){
            this.hand.add(cardId);
        }
    }

    public ArrayList<String> getCardsName(){
        ArrayList<String> names = new ArrayList<>();
        for(int cardId : hand){
            names.add(Deck.getCard(cardId).getName());
        }
        Collections.sort(names);
        return names;
    }

    public void removeCard(int cardId){
        hand.remove(cardId);
    }

    public void removeCards(ArrayList<Integer> cardIds){
        for(Integer cardId : cardIds){
            hand.remove(cardId);
        }
    }

    public boolean containsCard(int cardId){
        return hand.contains(cardId);
    }

    public boolean containsCards(CardsOnTable cards){
        return Collections.frequency(hand, cards.getCard().getId()) == cards.getNumCards();
    }

    public ArrayList<Integer> getCards(){
        return hand;
    }
}
