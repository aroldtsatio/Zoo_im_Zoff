package shared;

import java.util.ArrayList;
import java.util.Collections;

public class Hand {
    protected ArrayList<Integer> hand = new ArrayList<>();

    public Hand(ArrayList<Integer> hand){
        for(int cardId : hand){
            this.hand.add(cardId);
        }
        Collections.sort(hand);
    }

    public ArrayList<String> getCardsName(){
        ArrayList<String> names = new ArrayList<>();
        for(int cardId : hand){
            names.add(Deck.getCard(cardId).getName());
        }
        return names;
    }

    public void addCards(ArrayList<Integer> newCards){
        this.hand.addAll(newCards);
        Collections.sort(hand);
    }

    public void removeCard(int cardId){
        hand.remove(Integer.valueOf(cardId));
    } //Integer.valueOf hinzugefügt anstatt nur cardId für vllt. temporary bugfix auf unserem Branch (?)

    public void removeCards(CardsOnTable cards){
        for(int i = 0; i < cards.getNumCards(); i++){
            this.hand.remove(Integer.valueOf(cards.getCard().getId()));
        }
        for(int i = 0; i < cards.getNumMosquitos(); i++){
            this.hand.remove(Integer.valueOf(Deck.MUECKE)); // Integer.valueOf to delete the value and not the index
        }
        if (cards.getNumChameleons() == 1){ // because there is one Chameleon
            this.hand.remove(Integer.valueOf(Deck.CHAMAELEON));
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
        return cards.getNumCards() <= freq;
    }

    public ArrayList<Integer> getCards(){
        return hand;
    }

    public boolean isEmpty() {
        return hand.isEmpty();
    }

}
