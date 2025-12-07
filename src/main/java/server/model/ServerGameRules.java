package server.model;

import shared.Card;
import shared.Deck;

public class ServerGameRules {

    public static boolean canPlayCard(Card cardOnTable, int selectedCardToPlayId){
        return cardOnTable == null || cardOnTable.getEnemies().contains(selectedCardToPlayId);
    }

    public static boolean canPassTurn(Card cardOnTable){
        return cardOnTable == null;
    }

    public static Card getCard(int cardId){
        return Deck.getCard(cardId);
    }
}
