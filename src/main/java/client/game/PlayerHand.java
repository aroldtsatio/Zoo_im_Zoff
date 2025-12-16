package client.game;

import shared.CardsOnTable;
import shared.Hand;

import java.util.ArrayList;

public class PlayerHand extends Hand{
    
    public PlayerHand(ArrayList<Integer> hand) {
        super(hand);
    }

    public int[] getPlayableCardsList(CardsOnTable cardsOnTable, CardsOnTable selectedCards) {
        // WARNING: number of cards is fixed
        int[] cardsList = new int[13];
        for (int i = 0; i < cardsList.length; i++){

            if (selectedCards.isEmpty() && cardsOnTable.isEmpty()) {
            // all cards are available to play
               
                cardsList[i] = this.getCardNum(i);

            }else {

                if (selectedCards.isEmpty()) {
                // no cards are selected. And there are cards in the center
                    
                    if (cardsOnTable.isAnEnemey(i) && this.getCardNum(i) >= cardsOnTable.getNumCards()){
                    // does the player have the enemy of the card.
                        cardsList[i] = cardsOnTable.getNumCards();
                    }else if (cardsOnTable.getCard().getId() == i && this.getCardNum(i) > cardsOnTable.getNumCards()){
                    // does the player have the same card.
                        cardsList[i] = cardsOnTable.getNumCards() + 1;
                    }

                }else if (cardsOnTable.isEmpty()){
                // there are no cards in the center. A bunch of cards are selected.

                    if (selectedCards.getCard().getId() == i){
                        cardsList[i] = this.getCardNum(i);
                    }
                }else if (selectedCards.getCard().getId() == i) {
                // some cards are chosen. and there are cards in the center.

                    int playableCardsWithoutSelection = this.getCardNum(i) - selectedCards.getNumCards();
                    if (cardsOnTable.isAnEnemey(i) && playableCardsWithoutSelection >= cardsOnTable.getNumCards()){
                    // does the player have the enemy of the card.
                        cardsList[i] = playableCardsWithoutSelection;
                    }else if (cardsOnTable.getCard().getId() == i && playableCardsWithoutSelection > cardsOnTable.getNumCards()){
                    // does the player have the same card.
                        cardsList[i] = playableCardsWithoutSelection + 1;
                    }
                }
            }
        }
        return cardsList;
    }

    private int getCardNum(int goalCardId){
        int sum = 0;
        for (int cardId : hand){
            if (cardId == goalCardId){
                sum++;
            } 
        }
        return sum;
    }
}
