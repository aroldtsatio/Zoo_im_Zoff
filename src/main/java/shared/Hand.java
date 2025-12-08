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

    public void removeCards(CardsOnTable cards){
        for(int i = 0; i < cards.getNumCards(); i++){
            this.hand.remove(cards.getCard().getId());
        }
   }

    public boolean containsCard(int cardId){
        return hand.contains(cardId);
    }

    public boolean containsCards(CardsOnTable cards){
        if (!hand.contains(cards.getCardId())){
            System.out.println("HIER");
            return false;
        }
        int freq = 0;
        for (int cardId : hand){
            if (cardId == cards.getCardId()){
                freq++;
            }
        }
        System.out.println("freq " + freq);
        System.out.println("cardsnum" + cards.getNumCards());
        return cards.getNumCards() <= freq;
    }

    public ArrayList<Integer> getCards(){
        return hand;
    }
}
