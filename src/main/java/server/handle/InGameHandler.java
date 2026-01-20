package server.handle;

import packets.Packet;
import packets.client.ingame.LeaveGamePacket;
import packets.client.ingame.PassRoundPacket;
import packets.client.ingame.PlayCardsPacket;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import shared.CardsOnTable;
import shared.Deck;
import packets.server.ingame.TrickPacket;


public class InGameHandler {
    private final ServerGameSession gameSession;

    public InGameHandler(ServerGameSession gameSession){
        this.gameSession = gameSession;
    }

    public void handlePacketFromPlayer(Packet packet, ServerPlayer player){
        int playerId = player.getClientId();
        if (packet instanceof LeaveGamePacket) {
            if (player.equals(this.gameSession.getAdmin())) {
                // TODO
                // handle admin leaving
            }

            this.gameSession.removePlayer(player);
            player.leaveGame();
        } else if (packet instanceof PlayCardsPacket playCardsPacket){

            CardsOnTable cardsOnTable = new CardsOnTable();
            cardsOnTable.set(
                playCardsPacket.cardId,
                playCardsPacket.numCards,
                playCardsPacket.numChameleons,
                playCardsPacket.numMosquitos
            );

            System.out.println("Player " + player.getName() + " played: " + cardsOnTable);

            if(gameSession.getCurrentPlayerId() != playerId){
                System.out.println("Player " + player.getName() + " tried to play not on his turn");
            }
            else if(!gameSession.canPlayCards(playerId, cardsOnTable)){
                System.out.println("Invalid move from player " + player.getName());
                player.invalidMove();
            }
            else{
                System.out.println("Card was accepted");
                this.gameSession.playerPlayedCards(playerId, cardsOnTable);

                this.broadcastPlayCardsPacket(cardsOnTable);
                this.broadcastCurrentTurn();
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

                    int points = this.gameSession.finishTrickAndGetPoints();

                    this.gameSession.getPlayersInSession().forEach(p -> {
                        p.notifyTrickPoints(points);
                    });

                    this.broadcastNewStackPacket(this.gameSession.getCurrentPlayerId());
                }


                this.broadcastCurrentTurn();
            }         
        }

    }

    public void broadcastPlayCardsPacket(CardsOnTable cardsOnTable){
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyCardsPlayed(cardsOnTable);
        });
    }

    public void broadcastPassTurnPacket(){
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyTurnPassed();
        });
    }

    public void broadcastNewStackPacket(int currentPlayerId){
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyStartedNewStack();
        });
        System.out.println("started new Stack");
    }

    public void broadcastCurrentTurn(){
        String nextPlayer = gameSession.getCurrentPlayerName();

        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyCurrentTurn(nextPlayer);
        });
        System.out.println("it's " + this.gameSession.getCurrentPlayerName() + " turn");
    }
}
