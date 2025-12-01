package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import packets.Packet;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import server.networking.Client;
import server.networking.Server;

public final class ServerManager {
    // Concurrent is for managing concurrent modification.
    private static final Map<Integer, Client> clients = new ConcurrentHashMap<>();
    
    private static final Map<String, ServerPlayer> players = new ConcurrentHashMap<>();
    private static final Map<Integer, String> clientPlayer = new ConcurrentHashMap<>();

    private static int clientCounter = 0;

    // temp, should be edited with lobbys
    public static ServerGameSession gameSession;

    public static int addClient(Client client){
        int clientId = clientCounter++;
        clients.put(clientId, client);
        return clientId;
    }

    public static void reset(){
        clients.clear();
        players.clear();
        clientPlayer.clear();
        clientCounter = 0;
    }

    public static void removeClient(int id){
        Client client = clients.get(id);
        if(client == null){
            return;
        }
        System.out.println("Client with IP " + client.getIP() + " left the game.");
        clients.remove(id);
    }

    public static int getClientCount(){
        return clients.size();
    }

    public static void broadcast(String msg){
        clients.values().stream().forEach(client -> client.send(msg));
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

    public static void main(String[] args)
    {
        Server server = new Server(1234);
        server.startServer();

        // TODO should be edited with lobbys
        // maybe create a map of gamesessions
        gameSession = new ServerGameSession();
    }
}
