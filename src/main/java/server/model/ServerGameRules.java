package server.model;

import assets.Card;
import assets.Deck;

public class ServerGameRules {

    public static boolean canPlayCard(Card cardOnTable, Integer selectedCardToPlayId){
        return cardOnTable == null || cardOnTable.getEnemies().contains(selectedCardToPlayId);
    }

    public static Card getCard(int cardId){
        return Deck.getCard(cardId);
    }
}
