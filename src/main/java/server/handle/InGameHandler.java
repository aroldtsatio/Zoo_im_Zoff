package server.handle;

import packets.Packet;
import packets.client.ingame.PassRoundPacket;
import packets.client.ingame.PlayCardPacket;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import shared.Deck;

public class InGameHandler {
    private final ServerGameSession gameSession;

    public InGameHandler(ServerGameSession gameSession){
        this.gameSession = gameSession;
    }

    public void handlePacketFromPlayer(Packet packet, ServerPlayer player){
        int playerId = player.getClientId();
        if (packet instanceof PlayCardPacket playCardPacket){

            int cardId = playCardPacket.cardId;
            String cardName = Deck.getCard(cardId).getName();
            
            System.out.println("Player " + player.getName() + " played: " + cardName);

            if(gameSession.getCurrentPlayerId() != playerId){
                System.out.println("Player " + player.getName() + " tried to play not on his turn");
            }
            else if(!gameSession.canPlayCard(playerId, cardId)){
                System.out.println("Invalid move from player " + player.getName());
                player.invalidMove();
            }
            else{
                System.out.println("Card was accepted");
                this.gameSession.playerPlayedCard(playerId, cardId);

                this.broadcastPlayCardPacket(cardId);
            } 
        }else if(packet instanceof PassRoundPacket){            
            if(gameSession.getCurrentPlayerId() != playerId){
                System.out.println("Player " + player.getName() + " tried to play not on his turn");
            }else if (!gameSession.canPassTurn(playerId)) {
                System.out.println("Invalid move from player " + player.getName());
                player.invalidMove();
            } else {
                System.out.println("Player " + player.getName() + " passed his turn");

                this.gameSession.playerPassedTurn();

                this.broadcastPassTurnPacket();

                if(this.gameSession.startedNewStack()){
                    this.broadcastNewStackPacket(this.gameSession.getCurrentPlayerId());
                }
            }         
        }

    }

    public void broadcastPlayCardPacket(int cardId){
        String nextPlayer = gameSession.getCurrentPlayerName();

        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyCardPlayed(cardId);
            player.notifyCurrentTurn(nextPlayer);
        });
        System.out.println("it's " + this.gameSession.getCurrentPlayerName() + " turn");
    }

    public void broadcastPassTurnPacket(){
        String nextPlayer = gameSession.getCurrentPlayerName();

        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyTurnPassed();
            player.notifyCurrentTurn(nextPlayer);
        });
        System.out.println("it's " + this.gameSession.getCurrentPlayerName() + " turn");
    }

    public void broadcastNewStackPacket(int currentPlayerId){
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyStartedNewStack();
        });
        System.out.println("started new Stack");
    }
}
