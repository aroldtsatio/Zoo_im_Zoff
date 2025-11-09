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
    private int id;


    public ClientHandler(Socket socket, int id){
        this.clientSocket = socket;
        this.id = id;
    }

    @Override
    public void run(){
        try {
            outStream = new ObjectOutputStream(clientSocket.getOutputStream());
            inStream = new ObjectInputStream(clientSocket.getInputStream()); 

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
            // TODO remove client from clientsHandler
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }
    
    public void send(Object obj){
        try{
            outStream.writeObject(obj);
            outStream.flush();
        }catch(IOException e){
            System.out.println("could not send message to Client " + id);
            e.printStackTrace();
        }
    }
}
