package client;

import packets.*;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
    private static PacketHandler packetHandler;
    private Object lastReceivedMessage;
    private boolean running = false;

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

    public void close()
    {
            running = false;
            DisconnectPlayerPacket packet = new DisconnectPlayerPacket();
            if(!socket.isClosed()) { sendObject(packet); }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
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
            System.out.println("could not send packet");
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
        JLabel portLabel     = new JLabel("Enter server port number:");
        JLabel nameLabel     = new JLabel("Enter your username:");
        JLabel playerCountLabel = new JLabel("Enter your number of players:");
        JTextField portField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField playerCountField = new JTextField();
        JButton doneButton   = new JButton("Done");
        JButton cancelButton = new JButton("Cancel");

        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.PAGE_AXIS));
        buttonPanel.setLayout(new FlowLayout());

        inputPanel.add(portLabel);
        inputPanel.add(portField);
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(playerCountLabel);
        inputPanel.add(playerCountField);
        buttonPanel.add(cancelButton);
        buttonPanel.add(doneButton);

        frame.add(inputPanel, BorderLayout.PAGE_START);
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
            public void actionPerformed(ActionEvent event)
            {   try {
                    int port = Integer.parseInt(portField.getText());
                    String username = nameField.getText();
                    int playerCount =  Integer.parseInt(playerCountField.getText());

                    Client client = new Client("localhost", port);
                    if (client.connect()) {
                        //packet senden?
                        client.sendObject(new ConnectPlayerPacket());

                        frame.dispose();
                        //Spieletisch anzeigen
                        Gametable gametable = new Gametable(client,username, playerCount);
                        gametable.setVisible(true);
                        packetHandler.setGametable(gametable);
                    }
                    else {
                        System.out.println("Failed to connect to the server.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println(e.getMessage());
                }
            }
        });
    }
}
