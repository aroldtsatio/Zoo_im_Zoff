package shared;

public class GameRules {

    public static boolean canPlayCard(CardsOnTable cardsOnTable, CardsOnTable cardsToPlay){
        if (cardsToPlay.isEmpty()) return false;
        if (cardsOnTable.isEmpty()) 
            return cardsToPlay.getCardId() != Deck.CHAMAELEON; // card is not chameleon

        boolean canBeatWithStrongerCards = cardsOnTable.isAnEnemey(cardsToPlay.getCard().getId())
                && cardsOnTable.getTotalCards() == cardsToPlay.getTotalCards();

        boolean canBeatWithSameCards = cardsOnTable.getCardId() == cardsToPlay.getCardId()
                && cardsOnTable.getTotalCards() + 1 == cardsToPlay.getTotalCards();

        return canBeatWithStrongerCards  || canBeatWithSameCards;
    }

    public static boolean canPassTurn(CardsOnTable cards){
        return !cards.isEmpty();
    }
}
