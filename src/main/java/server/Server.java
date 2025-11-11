
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

import assets.Card;

public class Server{

    private final ClientsHandler clientsHandler = new ClientsHandler();
    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    Thread thread;
    private ArrayList<Card> cardsToDraw = new ArrayList<>();

    public Server(int _port){
        this.port = _port;
    }

    public ClientsHandler getClientsHandler(){
        return clientsHandler;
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
                new Thread(new ClientHandler(clientSocket, clientsHandler)).start();
            }catch(SocketException e){
                if(running){ // die in piece
                    e.printStackTrace();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public void startServer(){
        this.thread = new Thread(() -> {
            start();
        });
        thread.start();
    }

    public void stopServer(){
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

    public static void main(String[] args)
    {
        Server server = new Server(1234);
        server.startServer();
    }
}
