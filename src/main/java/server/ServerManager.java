package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import packets.Packet;
import server.handle.InGameHandler;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import server.networking.Client;
import server.networking.Server;

public final class ServerManager {
    // Concurrent is for managing concurrent modification.
    private static final Map<Integer, Client> clients = new ConcurrentHashMap<>();
    
    private static final Map<String, ServerPlayer> players = new ConcurrentHashMap<>();
    private static final Map<Integer, String> clientPlayer = new ConcurrentHashMap<>();

    private static final Map<ServerGameSession, InGameHandler> gameSessionToGameHandler = new ConcurrentHashMap<>();

    public static ServerGameSession gameSession;

    public static int addClient(Client client){
        int clientId = (int)(Math.random() * 9000) + 1000;
        clients.put(clientId, client);
        return clientId;
    }


    public static void removeClient(int id){
        Client client = clients.get(id);
        if(client == null){
            return;
        }
        System.out.println("Client with IP " + client.getIP() + " left the game.");
        clients.remove(id);
    }

    public static void addPlayer(String playerName, ServerPlayer player){
        players.put(playerName, player);
    }

    public static String getPlayerName(int clientId){
        return clientPlayer.get(clientId);
    }

    public static void send(int clientId, Packet packet){
        clients.get(clientId).send(packet);
    }

    public static void addInGameHandler(ServerGameSession gameSession, InGameHandler gameHandler){
        gameSessionToGameHandler.put(gameSession, gameHandler);
    }

    public static InGameHandler getInGameHandler(ServerGameSession gameSession){
        return gameSessionToGameHandler.get(gameSession);
    }

    public static void main(String[] args)
    {
        Server server = new Server(1234);
        server.startServer();

        // TODO should be edited with lobbys
        // maybe create a map of gamesessions
        gameSession = new ServerGameSession();
    }
}
