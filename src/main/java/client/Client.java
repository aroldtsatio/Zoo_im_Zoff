package client;

import packets.*;
import packets.client.connection.RequestConnectionPacket;
import packets.server.connection.DisconnectPlayerPacket;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.net.SocketException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Client implements Runnable
{
    private String host;
    private int    port;
    private Socket socket;
    private ObjectInputStream  inStream;
    private ObjectOutputStream outStream;
    private PacketHandler packetHandler;
    private Object  lastReceivedMessage;
    private boolean running = false;
    private int     playerId;

    public Client(String _host, int _port)
    {
        this.host = _host;
        this.port = _port;
    }

    public boolean connect()
    {
        try
        {
            socket = new Socket(host, port);
            outStream = new ObjectOutputStream(socket.getOutputStream());
            inStream  = new ObjectInputStream(socket.getInputStream());
            packetHandler = new PacketHandler();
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

    public static void main(String[] args)
    {
        final JFrame frame   = new JFrame();
        JPanel inputPanel    = new JPanel();
        JPanel buttonPanel   = new JPanel();
        JLabel nameLabel     = new JLabel("Enter your username:");
        JTextField nameField = new JTextField();
        JButton doneButton   = new JButton("Done");
        JButton cancelButton = new JButton("Cancel");

        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.PAGE_AXIS));
        buttonPanel.setLayout(new FlowLayout());

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        buttonPanel.add(cancelButton);
        buttonPanel.add(doneButton);

        frame.add(inputPanel,  BorderLayout.PAGE_START);
        frame.add(buttonPanel, BorderLayout.PAGE_END);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);

        cancelButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event)
            {
                System.out.println("User cancelled.");
                System.exit(0);
            }
        });

        doneButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event){
                try {
                    String username = nameField.getText();
                    String hostname = "scilab-0047.informatik.uni-kl.de";

                    final int port = 1234;

                    if(args.length > 0 && (args[0].equals("-l") || args[0].equals("--localhost"))){
                        System.out.println("connecting to server on localhost...");
                        hostname = "localhost";
                    }
                    else{
                        System.out.println("connecting to server on scilab...");
                    }

                    Client client = new Client(hostname, port);
                    if (client.connect()) {
                        client.sendObject(new RequestConnectionPacket(username));

                        // Backlog: (@Daniel || @Kumai) actually await ConfirmConnectionPacket.
                        // Login / Auth client-side. Refuse to go to the gametable until player has successfully logged in.
                        // Reject:
                        //     names in use or null name (empty string, only spaces, etc).
                        //     passwords that are too short

                        // TODO: (@Fede) handle lobby selection and game logic. The server breaks after game end, currently.

                        frame.dispose();

                        // TODO: (@Fede) move playerCount (4 here) to being managed by the lobby

                        Gametable gametable = new Gametable(client, username, 4);

                        gametable.setVisible(true);
                        client.getPacketHandler().gametable = gametable;
                    }
                    else {
                        System.out.printf("Failed to connect to the server: %s:%i\n", hostname, port);
                    }
                } catch (NumberFormatException e) {
                    System.out.println(e.getMessage());
                }
            }
        });

    }
}
