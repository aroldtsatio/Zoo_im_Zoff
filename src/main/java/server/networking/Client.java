package server.networking;

import assets.Deck;
import assets.Hand;
import server.handle.PacketHandler;
import server.model.ServerPlayer;
import packets.*;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectPlayerPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.connection.DisconnectPlayerPacket;
import server.ServerManager;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class Client implements Runnable{
    private Socket clientSocket;
    private ObjectInputStream  inStream;
    private ObjectOutputStream outStream;
    private int clientId;
    private final ServerPlayer player;
    private final PacketHandler packetHandler;

    public Client(Socket socket){
        this.clientSocket = socket;
        this.clientId = ServerManager.addClient(this);
        this.player = new ServerPlayer(this, this.clientId);
        this.packetHandler = new PacketHandler(this.player);
    }

    @Override
    public void run(){
        try {
            outStream = new ObjectOutputStream(this.clientSocket.getOutputStream());
            inStream  = new ObjectInputStream(this.clientSocket.getInputStream());

            Object objReceived;
            while((objReceived = inStream.readObject()) != null){
                if(objReceived instanceof Packet packetReceived){
                    packetHandler.handlePacket(packetReceived);
                }
            }
        } catch (EOFException e) {
            ServerManager.removeClient(this.clientId);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { this.clientSocket.close(); } catch (IOException ignored) {}
        }
    }

    public void send(Object obj){
        try{
            outStream.writeObject(obj);
            outStream.flush();
        }catch(IOException e){
            System.out.println("could not send message to Client " + clientId);
            e.printStackTrace();
        }
    }

    public String getIP(){
        return this.clientSocket.getInetAddress().getHostAddress();
    }
}
