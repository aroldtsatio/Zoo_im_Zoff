
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server{

    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    private int clientId = 1;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();

    public Server(int _port){
        this.port = _port;
    }

    public void start(){
        try{
            serverSocket = new ServerSocket(port);
        }catch(IOException e){
            e.printStackTrace();
        }
        running = true;
        System.out.println("Server started on port " + port);


        while (running) {
            try{
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client " + clientSocket.getInetAddress().getHostAddress() + " with id (" + clientId + ") joined chat");
                ClientHandler client = new ClientHandler(clientSocket, clientId);
                new Thread(client).start();
                clients.put(clientId++, client);
            }catch(SocketException e){
                if(running){ // die in piece
                    e.printStackTrace();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public void stop(){
        if (!running) {
            System.out.println("Server is already stopped.");
            return;
        }
        running = false;
        if (serverSocket != null){
            try{
                serverSocket.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        } 
        System.out.println("Server stopped.");
    }

    public Thread getServerThread(){ // for testing purposes
        return new Thread(() -> {
            start();
        });
    }

    public void broadcast(Object message) {
        for(ClientHandler client : clients.values()){
            client.send(message);
        }
    }

    public static void main(String[] args)
    {
        System.out.println("Server startup placeholder.");
    }
}
