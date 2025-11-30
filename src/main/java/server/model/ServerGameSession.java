package server.model;

import java.util.ArrayList;

public class ServerGameSession {
    // private final int playerHostId;
    private ArrayList<ServerPlayer> playersInSession = new ArrayList<>(); 

    // TODO should be handled with lobbys
    // public ServerGameSession(int playerHostId){
    //     this.playerHostId = playerHostId;
    // }

    public void addPlayer(ServerPlayer player){
        playersInSession.add(player);
    }

    public void startGame(int playersCount){

    }

    public void setCurrentPlayerName(String playerName){

    }

    public void sendToAllPlayersInSession(Packet packet){
        
    }
}
