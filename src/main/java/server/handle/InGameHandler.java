package server.handle;

import java.util.Map;

import packets.Packet;
import packets.client.ingame.ExchangeCardsPacket;
import packets.client.ingame.PassRoundPacket;
import packets.client.ingame.PlayCardsPacket;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import shared.CardsOnTable;

public class InGameHandler {
    private final ServerGameSession gameSession;

    public InGameHandler(ServerGameSession gameSession){
        this.gameSession = gameSession;
    }

    public void handlePacketFromPlayer(Packet packet, ServerPlayer player){
        int playerId = player.getClientId();

        if (packet instanceof PlayCardsPacket playCardsPacket){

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
        }
        else if(packet instanceof PassRoundPacket) {
            if (gameSession.getCurrentPlayerId() != playerId) {
                System.out.println("Player " + player.getName() + " tried to play not on his turn");
            } else if (!gameSession.canPassTurn(playerId)) {
                System.out.println("Invalid move from player " + player.getName());
                player.invalidMove();
            } else {
                System.out.println("Player " + player.getName() + " passed his turn");

                this.gameSession.playerPassedTurn();
                this.broadcastPassTurnPacket();

                if (this.gameSession.startedNewStack()) {
                    this.gameSession.finishTrickAndGetPoints();

                    String winnerName = this.gameSession.getLastPlayedPlayerName();
                    Map<String, Integer> scores = this.gameSession.getAllPoints();

                    this.gameSession.getPlayersInSession().forEach(p -> {
                        p.notifyTrickPoints(winnerName, scores);
                    });

                    this.broadcastNewStackPacket(this.gameSession.getCurrentPlayerId());
                }

                this.broadcastCurrentTurn();
            }
        }
        else if (packet instanceof ExchangeCardsPacket exchangeCardsPacket){
            System.out.println("Player " + player.getName() + " wants to exchange cards.");
            int partnerId = gameSession.getPartnerOf(playerId); //PartnerID vor Tausch
            boolean success = gameSession.performCardExchange(playerId, exchangeCardsPacket.cardIds);

            if(!success){
                System.out.println("Player " + player.getName() + " tried to exchange cards failed");
                player.invalidMove(); //kann man hier invalidMove() nutzen? vergleiche mit instanceof PassRoundPacket
            }
            else {
                System.out.println("Player " + player.getName() + " exchanged ");
                player.notifyHandUpdate(gameSession.getPlayerHands().get(playerId)); //1. Dem Sender neue Hand schicken

                ServerPlayer partner = gameSession.getPlayersInSession() //Partner neue Hand schicken (Karten erhalten)
                        .filter(p -> p.getClientId() == partnerId)
                        .findFirst().orElse(null);
                if (partner != null) {
                    partner.notifyHandUpdate(gameSession.getPlayerHands().get(partnerId));
                }

                if (!gameSession.isExchangePhase() && gameSession.getRoundNumber() > 1) { //geht Spiel weiter? prüfen
                    this.broadcastGameContinue();
                }
            }
        }
    }

    public void broadcastGameContinue() {
        String startingPlayerName = this.gameSession.getCurrentPlayerName();
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyCurrentTurn(startingPlayerName); //notifyCurrentTurn wird auch bei PreGameHandler genutzt, bei broadcastGameStart
        });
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
