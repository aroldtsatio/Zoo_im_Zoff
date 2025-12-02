
package server.networking;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class Server{

    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    Thread thread;

    public Server(int _port){
        this.port = _port;
    }

    private void start(){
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
                new Thread(new Client(clientSocket)).start();
            }catch(SocketException e){
                if(running){
                    e.printStackTrace();
                    throw new RuntimeException("server stopped unexpectedly");
                }
            }catch(IOException e){
                e.printStackTrace();
                throw new RuntimeException("server stopped unexpectedly");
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
}
