package server;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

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

    private static final AtomicInteger idGenerator = new AtomicInteger(0);
    private static final Map<Integer, ServerGameSession> gameSessions = new ConcurrentHashMap<>();
    // public static ServerGameSession gameSession;

    public static int addClient(Client client){
        int clientId = clientCounter++;
        System.out.println("client (" + client.getIP() + ") with id " + clientId + " connected");
        clients.put(clientId, client);
        return clientId;
    }

    public static void reset(){
        clients.clear();
        players.clear();
        clientPlayer.clear();
        clientCounter = 0;
    }

    public static void removeClient(int clientId){
        Client client = clients.get(clientId);
        if(client == null){
            return;
        }
        System.out.println("Client (" + client.getIP() + ") with id " + clientId + " disconnected");
        clients.remove(clientId);
    }

    public static int getClientCount(){
        return clients.size();
    }
    public static Set<Integer> getClients(){
        return clients.keySet();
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

    public static ServerGameSession createGameSession(ServerPlayer player) {
        // incrementAndGet() is atomic: no two threads will never get the same number
        int gameSessionId = idGenerator.incrementAndGet();
        ServerGameSession gameSession = new ServerGameSession(gameSessionId, player);
        gameSessions.put(gameSessionId, gameSession);
        System.out.println("lobby " + gameSessionId + " with the admin " + player.getName() + "is created");
        return gameSession;
    }

    public static void deleteGameSession(ServerGameSession gameSession) {
        // don't need to manually delete gameSession because java has garbage collector
        gameSessions.remove(gameSession.getId());
        System.out.println("lobby " + gameSession.getId() + " is deleted");
    }

    public static boolean isValidSession(int gameSessionId){
        return gameSessions.containsKey(gameSessionId) && !gameSessions.get(gameSessionId).isGameStarted();
    }

    public static ServerGameSession getSession(int gameSessionId) {
        return gameSessions.get(gameSessionId);
    }

    public static void main(String[] args)
    {
        server.database.DatabaseManager.initialize(); //Datenbankk starten
        Server server = new Server(1234);
        server.startServer();
    }
}
