package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// TODO should be able to connect and disconnect clients.
public class ClientsHandler {
    private int id = 1;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();

    public int addClient(ClientHandler clientHandler){
        System.out.println("Client " + clientHandler.getIP() + " with id (" + id + ") joined chat");
        int assignedId = id;
        clients.put(id++, clientHandler);
        return assignedId;

    }

    public void removeClient(int id){
        System.out.println("Client " + clients.get(id).getIP() + " left chat");
        clients.remove(id);
    }

    public ClientHandler getLastClientHandler(){
        return clients.get(id-1);
    }

    public void broadcast(Object message) {
        for(ClientHandler client : clients.values()){
            client.send(message);
        }
    }
}
