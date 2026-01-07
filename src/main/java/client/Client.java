package client;

import packets.client.connection.DisconnectPlayerPacket;
import packets.client.connection.LoginRequestPacket;
import packets.client.connection.RegisterRequestPacket;
import packets.client.connection.RequestConnectionPacket;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.net.SocketException;

public class Client implements Runnable {

    private final String host;
    private final int port;
    private String username;

    private Socket socket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;

    private PacketHandler packetHandler;
    private Object lastReceivedMessage;

    private volatile boolean running = false;
    private int playerId;

    public Client(ClientConfig config)
    {
        this.host = config.hostname;
        this.port = config.port;
        this.packetHandler = new PacketHandler();
    }

    public boolean connect()
    {
        try
        {
            socket = new Socket(host, port);
            outStream = new ObjectOutputStream(socket.getOutputStream());
            inStream  = new ObjectInputStream(socket.getInputStream());
            new Thread(this).start();
            return true;
        }
        catch(ConnectException e)
        {
            System.out.println("Failed to establish server connection.");
            e.printStackTrace();
            return false;
        }
        catch(IOException e)
        {
            e.printStackTrace();
            return false;
        }

    }
    public PacketHandler getPacketHandler() {
        return packetHandler;
    }

    public void close()
    {
        running = false;
        DisconnectPlayerPacket packet = new DisconnectPlayerPacket(playerId);
        if(this.socket != null && !socket.isClosed()) {
            sendObject(packet);
        }

        try{
            if(inStream != null) inStream.close();
        } catch(IOException ignored) {}

        try{
            if(outStream != null) outStream.close();
        } catch(IOException ignored) {}

        try{
            if(socket != null && !socket.isClosed()) socket.close();
        } catch(IOException ignored){};
    }

    public Object getLastReceivedMessage() {
        return lastReceivedMessage;
    }

    public void sendObject(Object packet)
    {
        try
        {
            outStream.writeObject(packet);
            outStream.flush();
        }
        catch(SocketException e)
        {
            System.out.println("could not send packet:");
            System.out.println(packet);
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void run()
    {
        try
        {
            running = true;

            while(running)
            {
                try
                {
                    Object packet = inStream.readObject();
                    lastReceivedMessage = packet;
                    packetHandler.receivePacket(packet);
                }
                catch(ClassNotFoundException e)
                {
                    e.printStackTrace();
                }
                catch(SocketException e)
                {
                    close();
                }
                catch(EOFException e)
                {
                    close();
                }
            }
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public boolean tryConnect(String username) {
        try {
            if (this.connect()) {
                this.sendObject(new RequestConnectionPacket(username));
                this.username = username;
                return true;
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public String getUsername(){
        return username;
    }

    public boolean login(String username, String password) {
        if (socket == null || socket.isClosed() || outStream == null) {
            return false;
        }

        try {
            LoginRequestPacket loginPacket = new LoginRequestPacket(username, password);
            outStream.writeObject(loginPacket);
            outStream.flush();
            System.out.println("Login packet sent successfully.");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean register(String username, String password) {
        if (socket == null || socket.isClosed() || outStream == null) {
            return false;
        }

        try {
            RegisterRequestPacket registerPacket = new RegisterRequestPacket(username, password);
            outStream.writeObject(registerPacket);
            outStream.flush();
            System.out.println("Registration packet sent successfully.");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
