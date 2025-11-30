package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import packets.Packet;
import server.networking.Client;
import server.networking.Server;

public final class ServerManager {
    // Concurrent is for managing concurrent modification.
    private static final Map<Integer, Client> clients = new ConcurrentHashMap<>();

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


    public static void send(int clientId, Packet packet){
        clients.get(clientId).send(packet);
    }

    public static void main(String[] args)
    {
        Server server = new Server(1234);
        server.startServer();
    }
}
