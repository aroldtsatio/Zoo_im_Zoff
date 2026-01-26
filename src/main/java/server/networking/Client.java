package server.networking;

import server.handle.PacketHandler;
import server.model.ServerPlayer;
import packets.*;
import packets.client.connection.DisconnectPlayerPacket;
import server.ServerManager;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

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
                    if (packetReceived instanceof DisconnectPlayerPacket) {
                    ServerManager.removeClient(this.clientId);
                    break;
                    }
                    packetHandler.handlePacket(packetReceived);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("Client " + clientId + " disconnected abruptly."); 
        }
        catch (IOException | ClassNotFoundException e) {
            System.err.println("Error handling client " + clientId + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        ServerManager.removeClient(clientId);
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException ignored) {}
    }

    public void send(Object obj){
        try{
            outStream.writeObject(obj);
            outStream.flush();
        }catch(SocketException e){
            System.out.println("Client " + clientId + " disconnected abruptly."); 
            cleanup();
        }catch(IOException e){
            System.out.println("could not send message to Client " + clientId);
            e.printStackTrace();
        }
    }

    public String getIP(){
        return this.clientSocket.getInetAddress().getHostAddress();
    }
}
