package zoff_im_zoo.src.main.java.client;

import zoff_im_zoo.src.main.java.packets.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.net.SocketException;

public class Client implements Runnable
{
    private String host;
    private int    port;
    private Socket socket;
    private ObjectInputStream  inStream;
    private ObjectOutputStream outStream;
    private PacketHandler packetHandler;
    private boolean running = false;

    public Client(String _host, int _port)
    {
        this.host = _host;
        this.port = _port;
    }

    public void connect()
    {
        try
        {
            socket = new Socket(host, port);
            inStream  = new ObjectInputStream(socket.getInputStream());
            outStream = new ObjectOutputStream(socket.getOutputStream());
            packetHandler = new PacketHandler();
            new Thread(this).start();
        }
        catch(ConnectException e)
        {
            System.out.println("Failed to establish server connection.");
            e.printStackTrace();
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public void close()
    {
        try
        {
            running = false;
            DisconnectPlayerPacket packet = new DisconnectPlayerPacket();
            sendObject(packet);
            inStream.close();
            outStream.close();
            socket.close();
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public void sendObject(Object packet)
    {
        try
        {
            outStream.writeObject(packet);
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
            }
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public static void main(String[] args)
    {
        System.out.println("Client startup placeholder.");
    }
}
