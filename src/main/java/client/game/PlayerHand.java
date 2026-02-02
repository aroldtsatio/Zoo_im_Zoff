package client.game;

import shared.CardsOnTable;
import shared.Deck;
import shared.Hand;

import java.util.ArrayList;

import shared.GameRules;

public class PlayerHand extends Hand{
    // WARNING: number of cards is fixed
    private int[] playableCardsList = new int[13];
    private int[] counts;
    
    public PlayerHand(ArrayList<Integer> hand) {
        super(hand);
    }

    private void reset() {
        this.playableCardsList = new int[13];
        this.count();
    }

    public void calculatePlayableCards(CardsOnTable cardsOnTable){
        this.reset();

        boolean empty = cardsOnTable.isEmpty();

        for (int i = 0; i < this.playableCardsList.length - 1; i++) {
            if (empty) {
                // all cards are available to play except the chameleon (we iterate till 11)

                this.playableCardsList[i] = this.getCardNum(i);

            }else{
            // no cards are selected. And there are cards in the center
                int numOfCardiWithChameleonAndMosquito = this.getCardNum(i);    
                if (i == Deck.ELEFANT){
                    numOfCardiWithChameleonAndMosquito += this.getCardNum(Deck.MUECKE);
                }
                numOfCardiWithChameleonAndMosquito += this.getCardNum(Deck.CHAMAELEON);

                if (cardsOnTable.isAnEnemey(i) && numOfCardiWithChameleonAndMosquito >= cardsOnTable.getTotalCards()) {
                    // does the player have the enemy of the card.
                    this.playableCardsList[i] = cardsOnTable.getTotalCards();
                } else if (cardsOnTable.getCard().getId() == i && numOfCardiWithChameleonAndMosquito > cardsOnTable.getTotalCards()) {
                    // does the player have the same card.
                    this.playableCardsList[i] = cardsOnTable.getTotalCards() + 1;
                }

            }
        }
    }

    public int[] getPlayableCardsList(CardsOnTable cardsOnTable, CardsOnTable selectedCards) {
        if (selectedCards.isEmpty()){
            return this.playableCardsList.clone();
        }

        if (GameRules.canPlayCard(cardsOnTable, selectedCards) && !cardsOnTable.isEmpty()){
            return new int[13];
        }

        int selectedCardId = selectedCards.getCardId();

        int[] playableCardsAfterSelection = new int[13];

        // cards with same type
        playableCardsAfterSelection[selectedCardId] = this.playableCardsList[selectedCardId];

        // chameleon
        playableCardsAfterSelection[Deck.CHAMAELEON] = 1;

        // mosquito
        if (selectedCardId == Deck.ELEFANT) {
            int playableMosquitos = selectedCards.getTotalCards() - selectedCards.getNumMosquitos();
            playableCardsAfterSelection[Deck.MUECKE] = playableMosquitos;
        }

        // todo
        // if mosquito is chosen first then elephant, make the selectedCards of type elephant
        
        return playableCardsAfterSelection;
    }

    private void count() {
        this.counts = new int[13];
        for (int cardId : hand) {
            this.counts[cardId]++;
        }
    }
    private int getCardNum(int goalCardId){
        return counts[goalCardId];
    }
}
