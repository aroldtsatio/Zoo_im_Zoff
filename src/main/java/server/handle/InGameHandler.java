package server.handle;

import assets.Deck;
import packets.Packet;
import packets.client.ingame.PlayCardPacket;
import packets.server.ingame.InvalidCardPacket;
import server.model.ServerGameSession;

public class InGameHandler {
    private final ServerGameSession gameSession;

    public InGameHandler(ServerGameSession gameSession){
        this.gameSession = gameSession;
    }

    public void handlePacket(Packet packet){
        if (packet instanceof PlayCardPacket playCardPacket){
            int cardId = playCardPacket.cardId;
            String cardName = Deck.getCard(cardId).getName();
            System.out.println("Player " + playerId + " played: " + cardName);

            if(clientsHandler.getCurrentPlayerId() != playerId){
                System.out.println("Player " + playerId + " tried to play not on his turn");
            }
            else if(!clientsHandler.canPlayCard(playerId, cardId)){
                System.out.println("Invalid move from player " + playerId);
                send(new InvalidCardPacket());
            }
            else{
                clientsHandler.setCurrentCenterCard(cardId);
                System.out.println("Card accepted: " + cardName);
                hand.removeCard(cardId);
                clientsHandler.broadcast(playPacket);
                clientsHandler.setLastPlayedPlayer(playerId);
                clientsHandler.nextPlayer();
            } 
        }
    }

}
