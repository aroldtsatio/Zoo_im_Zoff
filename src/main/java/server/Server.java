
package zoff_im_zoo.src.main.java.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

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
            Socket clientSocket = serverSocket.accept();
            new Thread(new ClientHandler(clientSocket)).start();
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

    public static void main(String[] args)
    {
        System.out.println("Server startup placeholder.");
    }
}
