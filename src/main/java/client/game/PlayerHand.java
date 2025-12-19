package client.game;

import shared.CardsOnTable;
import shared.Hand;

import java.util.ArrayList;

public class PlayerHand extends Hand{
    // WARNING: number of cards is fixed
    private int[] playalbeCardsList = new int[13];
    
    public PlayerHand(ArrayList<Integer> hand) {
        super(hand);
    }

    private void reset() {
        playalbeCardsList = new int[13];
    }

    public void calculatePlayableCards(CardsOnTable cardsOnTable){
        this.reset();
        for (int i = 0; i < playalbeCardsList.length; i++) {
            if (cardsOnTable.isEmpty()) {
                // all cards are available to play

                playalbeCardsList[i] = this.getCardNum(i);

            }else{
            // no cards are selected. And there are cards in the center
                    
                if (cardsOnTable.isAnEnemey(i) && this.getCardNum(i) >= cardsOnTable.getNumCards()) {
                    // does the player have the enemy of the card.
                    playalbeCardsList[i] = cardsOnTable.getNumCards();
                } else if (cardsOnTable.getCard().getId() == i && this.getCardNum(i) > cardsOnTable.getNumCards()) {
                    // does the player have the same card.
                    playalbeCardsList[i] = cardsOnTable.getNumCards() + 1;
                }

            }
        }
    }

    public int[] getPlayableCardsList(CardsOnTable selectedCards) {
        if (selectedCards.isEmpty()){
            return this.playalbeCardsList;
        }

        int selectedCardId = selectedCards.getCardId();

        int[] playableCardsAfterSelection = new int[13];

        // cards with same type
        playableCardsAfterSelection[selectedCardId] = this.playalbeCardsList[selectedCardId];

        // chameleon
        playableCardsAfterSelection[12] = 1;

        // mosquito
        if (selectedCardId == 4) {// 4 is Elephant
            int playalbeMoquitos = selectedCards.getNumCards() - selectedCards.getNumMosquitos();
            playableCardsAfterSelection[11] = playalbeMoquitos;
        }

        // todo
        // if mosquito is chosen first then elephant, make the selectedCards of type elephant
        
        return playableCardsAfterSelection;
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
