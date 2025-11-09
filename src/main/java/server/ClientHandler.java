package server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable{
    
    private Socket clientSocket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;


    public ClientHandler(Socket socket, ObjectOutputStream outStream){
        this.clientSocket = socket;
        this.outStream = outStream;
    }

    @Override
    public void run(){
        try {
            inStream = new ObjectInputStream(clientSocket.getInputStream()); 
            // outStream = new ObjectOutputStream(clientSocket.getOutputStream());

            Object objReceived;
            while((objReceived = inStream.readObject()) != null){
                if(objReceived instanceof String textReceived){
                    System.out.println("Received text: " + textReceived);
                    send(objReceived);
                }else{
                    // TODO
                }
            }
        } catch (EOFException e) {
            System.out.println("Client " + clientSocket.getInetAddress().getHostAddress()+ " left chat");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }
    
    public void send(Object obj) throws IOException{
        outStream.writeObject(obj);
        outStream.flush();
    }
}
