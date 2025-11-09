package server;

import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// TODO should be able to connect and disconnect clients.
public class ClientsHandler {
    private int id = 1;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();

    public void addClient(Socket clientSocket){
        System.out.println("Client " + clientSocket.getInetAddress().getHostAddress() + " with id (" + id + ") joined chat");
        ClientHandler client = new ClientHandler(clientSocket, id);
        new Thread(client).start();
        clients.put(id++, client);
    }

    public void removeClient(int id){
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
