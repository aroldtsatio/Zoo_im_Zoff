
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class Server{

    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;

    public Server(int _port){
        this.port = _port;
    }

    public void start() throws IOException{
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Server started on port " + port);


        while (running) {
            try{
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket)).start();
            }catch(SocketException e){
                if(running){
                    e.printStackTrace();
                }
            }
        }
    }

    public void stop() throws IOException {
        if (!running) {
            System.out.println("Server is already stopped.");
            return;
        }
        running = false;
        if (serverSocket != null) serverSocket.close();
        System.out.println("Server stopped.");
    }

    public Thread getServerThread(){ // for testing purposes
        return new Thread(() -> {
            try {
                start();
            }catch(IOException e){
                e.printStackTrace();
            }
        });
    }

    public static void main(String[] args)
    {
        System.out.println("Server startup placeholder.");
    }
}
