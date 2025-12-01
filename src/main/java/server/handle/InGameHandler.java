package server.handle;

import java.util.stream.Stream;

import assets.Deck;
import packets.Packet;
import packets.client.ingame.PlayCardPacket;
import packets.server.ingame.InvalidCardPacket;
import server.model.ServerGameSession;
import server.model.ServerPlayer;

public class InGameHandler {
    private final ServerGameSession gameSession;
    private final Stream<ServerPlayer> playersInSessionStream;

    public InGameHandler(ServerGameSession gameSession){
        this.gameSession = gameSession;
        this.playersInSessionStream = this.gameSession.getPlayersInSession();
    }

    public void handlePacketFromPlayer(Packet packet, ServerPlayer player){
        if (packet instanceof PlayCardPacket playCardPacket){

            int cardId = playCardPacket.cardId;
            String cardName = Deck.getCard(cardId).getName();
            
            int playerId = player.getClientId();
            
            System.out.println("Player " + playerId + " played: " + cardName);

            if(gameSession.getCurrentPlayerId() != playerId){
                System.out.println("Player " + playerId + " tried to play not on his turn");
            }
            else if(!gameSession.canPlayCard(playerId, cardId)){
                System.out.println("Invalid move from player " + playerId);
                player.invalidMove();
            }
            else{
                System.out.println("Card accepted: " + cardName);
                gameSession.playerPlayedCard(playerId, cardId);

                this.broadcastPlayCardPacket(cardId);
            } 
        }
    }

    public void broadcastPlayCardPacket(Integer cardId){
        playersInSessionStream.forEach(player -> player.notifyCardPlayed(cardId));
    }


}
