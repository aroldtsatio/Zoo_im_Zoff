package shared;

public class GameRules {

    public static boolean canPlayCard(CardsOnTable cardsOnTable, CardsOnTable cardsToPlay){
        boolean canBeatWithStrongerCards = cardsOnTable.isAnEnemey(cardsToPlay.getCard().getId())
                && cardsOnTable.getNumCards() == cardsToPlay.getNumCards();

        boolean canBeatWithSameCards = cardsOnTable.getCardId() == cardsToPlay.getCardId()
                && cardsOnTable.getNumCards() == cardsToPlay.getNumCards() + 1;

        return cardsOnTable.isEmpty() || canBeatWithStrongerCards  || canBeatWithSameCards;
    }

    public static boolean canPassTurn(CardsOnTable cards){
        return !cards.isEmpty();
    }
}
