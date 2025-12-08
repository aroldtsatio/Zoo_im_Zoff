package server.model;

import shared.Card;
import shared.CardsOnTable;
import shared.Deck;

public class ServerGameRules {

    public static boolean canPlayCard(CardsOnTable cardsOnTable, CardsOnTable cardsToPlay){
        return cardsOnTable.isEmpty() || (cardsOnTable.isAnEnemey(cardsToPlay.getCard().getId()) && cardsOnTable.getNumCards() == cardsToPlay.getNumCards()) || (cardsOnTable.getCardId() == cardsToPlay.getCardId() && cardsOnTable.getNumCards() == cardsToPlay.getNumCards() + 1);
    }

    public static boolean canPassTurn(CardsOnTable cards){
        return !cards.isEmpty();
    }

    public static Card getCard(int cardId){
        return Deck.getCard(cardId);
    }
}
