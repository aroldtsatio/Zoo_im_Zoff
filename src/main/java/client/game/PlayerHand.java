package client.game;

import shared.CardsOnTable;
import shared.Hand;

import java.util.ArrayList;

public class PlayerHand extends Hand{
    
    public PlayerHand(ArrayList<Integer> hand) {
        super(hand);
    }

    public ArrayList<Integer> getPlayableCards(CardsOnTable cardsOnTable, CardsOnTable selectedCards) {
        ArrayList<Integer> playableCards = new ArrayList<>();
        for(int cardId : this.hand){
            boolean playable =  false;

            if (selectedCards.isEmpty()){
                playable = cardsOnTable.isEmpty() ||
                        cardsOnTable.isAnEnemey(cardId) ||
                        cardsOnTable.getCardId() == cardId;
            }else{
                // if (this.currentCard.isEmpty()) {
                    playable = selectedCards.getCardId() == cardId;
                // } else {
                    // playable = this.selectedCards.getCardId() == card.getId() &&
                            // this.currentCard.getNumCards() > this.selectedCards.getNumCards();
                // }
            }
            if(playable){
                playableCards.add(cardId);
            }
        }
        return playableCards;
    }
}
