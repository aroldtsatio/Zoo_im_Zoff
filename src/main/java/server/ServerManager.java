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
import shared.LobbyData;

public final class ServerManager {
    // Concurrent is for managing concurrent modification.
    private static final Map<Integer, Client> clients = new ConcurrentHashMap<>();

    private static final Map<String, ServerPlayer> players = new ConcurrentHashMap<>();
    private static final Map<Integer, String> clientPlayer = new ConcurrentHashMap<>();

    private static int clientCounter = 0;

    private static final Map<String, ServerGameSession> gameSessions = new ConcurrentHashMap<>();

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

    public static ServerGameSession createGameSession(ServerPlayer admin, String lobbyName, int lobbySize) {
        ServerGameSession gameSession = new ServerGameSession(admin, lobbyName, lobbySize);
        gameSessions.put(lobbyName, gameSession);
        System.out.println("lobby " + lobbyName + " with the admin " + admin.getName() + "is created");
        return gameSession;
    }

    public static LobbyData[] getActiveLobbies() {
        LobbyData[] activeLobbies = new LobbyData[gameSessions.size()];
        int i = 0;
        for (ServerGameSession lobby : gameSessions.values()) {
            activeLobbies[i] = new LobbyData(lobby.getName(), lobby.getPlayersCount(), lobby.getSize(), lobby.getAdmin().getName());
            i++;
        }
        return activeLobbies;
    }

    public static void deleteGameSession(ServerGameSession gameSession) {
        // don't need to manually delete gameSession because java has garbage collector
        gameSessions.remove(gameSession.getName());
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
