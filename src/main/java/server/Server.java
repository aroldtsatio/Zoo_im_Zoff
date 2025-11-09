
package server;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;

public class Server{

    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    private final List<ObjectOutputStream> clientStreams = Collections.synchronizedList(new ArrayList<>());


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
                System.out.println("Client " + clientSocket.getInetAddress().getHostAddress()+ " joined chat");
                ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
                clientStreams.add(out);
                new Thread(new ClientHandler(clientSocket, out)).start();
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

    // from chatgpt
    public void broadcast(Object message) {
        synchronized (clientStreams) {
            Iterator<ObjectOutputStream> it = clientStreams.iterator();
            while (it.hasNext()) {
                ObjectOutputStream out = it.next();
                try {
                    out.writeObject(message);
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                    it.remove(); // remove disconnected client
                }
            }
        }
    }

    public static void main(String[] args)
    {
        System.out.println("Server startup placeholder.");
    }
}
