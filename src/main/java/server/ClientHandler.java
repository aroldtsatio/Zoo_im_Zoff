package zoff_im_zoo.src.main.java.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable{
    
    private Socket clientSocket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;


    public ClientHandler(Socket socket){
        this.clientSocket = socket;
    }

    @Override
    public void run(){
        try {
            inStream = new ObjectInputStream(clientSocket.getInputStream()); 
            outStream = new ObjectOutputStream(clientSocket.getOutputStream());

            Object received;
            while((received = inStream.readObject()) != null){
                // TODO
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }
}
