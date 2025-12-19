package shared;

public class GameRules {

    public static boolean canPlayCard(CardsOnTable cardsOnTable, CardsOnTable cardsToPlay){
        if (cardsToPlay.isEmpty()) return false;
        if (cardsOnTable.isEmpty()) 
            return cardsToPlay.getCardId() != Deck.CHAMAELEON; // card is not chameleon

        boolean canBeatWithStrongerCards = cardsOnTable.isAnEnemey(cardsToPlay.getCard().getId())
                && cardsOnTable.getNumCards() == cardsToPlay.getNumCards();

        boolean canBeatWithSameCards = cardsOnTable.getCardId() == cardsToPlay.getCardId()
                && cardsOnTable.getNumCards() + 1 == cardsToPlay.getNumCards();

        return canBeatWithStrongerCards  || canBeatWithSameCards;
    }

    public static boolean canPassTurn(CardsOnTable cards){
        return !cards.isEmpty();
    }
}
