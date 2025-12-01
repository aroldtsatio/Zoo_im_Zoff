package server.model;

import javax.smartcardio.CardNotPresentException;

import assets.Card;

public class ServerGameRules {

    public static boolean canPlayCard(Card cardOnTable, Integer selectedCardToPlayId){
        return cardOnTable == null || cardOnTable.getEnemies().contains(selectedCardToPlayId);
    }
}
