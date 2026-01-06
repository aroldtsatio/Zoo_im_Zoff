package client;

import packets.client.connection.DisconnectPlayerPacket;
import packets.client.connection.RequestConnectionPacket;
import packets.client.connection.LoginRequestPacket;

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

import javax.swing.*;

public class Client implements Runnable {
    private String host;
    private int port;
    private Socket socket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;
    private PacketHandler packetHandler;
    private Object lastReceivedMessage;
    private boolean running = false;
    private int playerId;

    public Client(String _host, int _port) {
        this.host = _host;
        this.port = _port;
    }

    public boolean connect() {
        try {
            socket = new Socket(host, port);
            outStream = new ObjectOutputStream(socket.getOutputStream());
            inStream = new ObjectInputStream(socket.getInputStream());
            packetHandler = new PacketHandler();
            new Thread(this).start();
            return true;
        } catch (ConnectException e) {
            System.out.println("Failed to establish server connection.");
            e.printStackTrace();
            return false;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

    }

    public PacketHandler getPacketHandler() {
        return packetHandler;
    }

    public void close() {
        running = false;
        DisconnectPlayerPacket packet = new DisconnectPlayerPacket(playerId);
        if (this.socket != null && !socket.isClosed()) {
            sendObject(packet);
        }

        try {
            if (inStream != null) inStream.close();
        } catch (IOException ignored) {
        }

        try {
            if (outStream != null) outStream.close();
        } catch (IOException ignored) {
        }

        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }
        ;
    }

    public Object getLastReceivedMessage() {
        return lastReceivedMessage;
    }

    public void sendObject(Object packet) {
        try {
            outStream.writeObject(packet);
            outStream.flush();
        } catch (SocketException e) {
            System.out.println("could not send packet:");
            System.out.println(packet);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            running = true;

            while (running) {
                try {
                    Object packet = inStream.readObject();
                    lastReceivedMessage = packet;
                    packetHandler.receivePacket(packet);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                } catch (SocketException e) {
                    close();
                } catch (EOFException e) {
                    close();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        final JFrame frame = new JFrame();
        JPanel inputPanel = new JPanel();
        JPanel buttonPanel = new JPanel();

        JLabel nameLabel = new JLabel("Enter your username:");
        JTextField nameField = new JTextField();

        JLabel passLabel = new JLabel("Enter your password:");
        javax.swing.JPasswordField passField = new javax.swing.JPasswordField(20);

        JButton doneButton = new JButton("Done");
        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");

        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.PAGE_AXIS));
        buttonPanel.setLayout(new FlowLayout());

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(passLabel);
        inputPanel.add(passField);

        buttonPanel.add(cancelButton);
        buttonPanel.add(doneButton);
        buttonPanel.add(registerButton);

        frame.add(inputPanel, BorderLayout.PAGE_START);
        frame.add(buttonPanel, BorderLayout.PAGE_END);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                System.out.println("User cancelled.");
                System.exit(0);
            }
        });

        //doneButton.addActionListener(e -> openGame(args, nameField, frame));
        //nameField.addActionListener(e -> openGame(args, nameField, frame));
        doneButton.addActionListener(e -> openGame(args, nameField, passField, frame, false));
        registerButton.addActionListener(e -> openRegistrationDialog(frame, args));
        nameField.addActionListener(e -> openGame(args, nameField, passField, frame, false));

    }

    public static void openRegistrationDialog(JFrame parent, String[] args) {
        javax.swing.JDialog regDialog = new javax.swing.JDialog(parent, "Sign Up", true);
        regDialog.setLayout(new java.awt.GridLayout(0, 1));

        JTextField nameField = new JTextField(20);
        javax.swing.JPasswordField passField1 = new javax.swing.JPasswordField(20);
        javax.swing.JPasswordField passField2 = new javax.swing.JPasswordField(20);
        JButton signUpBtn = new JButton("Create Account");

        regDialog.add(new JLabel("Username:"));
        regDialog.add(nameField);
        regDialog.add(new JLabel("Password:"));
        regDialog.add(passField1);
        regDialog.add(new JLabel("Confirm Password:"));
        regDialog.add(passField2);
        regDialog.add(signUpBtn);

        signUpBtn.addActionListener(e -> {
            String p1 = new String(passField1.getPassword());
            String p2 = new String(passField2.getPassword());

            if (nameField.getText().isEmpty() || p1.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(regDialog, "Please fill all fields.");
                return;
            }
            if (!p1.equals(p2)) {
                javax.swing.JOptionPane.showMessageDialog(regDialog, "Passwords do not match!");
                return;
            }
            regDialog.dispose();
            // verbindung im registrierungs modus starten (true flag)
            openGame(args, nameField, passField1, parent, true);
        });

        regDialog.pack();
        regDialog.setLocationRelativeTo(parent);
        regDialog.setVisible(true);
    }

    public static void openGame(String[] args, JTextField nameField, javax.swing.JPasswordField passField, JFrame frame, boolean isRegistering) {
        try {
            String username = nameField.getText();
            String password = new String(passField.getPassword()); // Passwort auslesen
            String hostname = "scilab-0047.informatik.uni-kl.de";

            final int port = 1234;

            if (args.length > 0 && (args[0].equals("-l") || args[0].equals("--localhost"))) {
                System.out.println("connecting to server on localhost...");
                hostname = "localhost";
            } else {
                System.out.println("connecting to server on scilab...");
            }

            Client client = new Client(hostname, port);
            if (client.connect()) {
                //neu hinzugefügt für das dritte To do hier: Gametable erstellen für packetHandler, wenn ConfirmConnectionPacket kommt
                Gametable gametable = new Gametable(client,username, 4);
                gametable.setVisible(false);

                client.getPacketHandler().gametable = gametable;
                client.getPacketHandler().loginFrame = frame; //das frame in den paramtern von openGame, das gerade vom Benutzer offen ist (Loginframe)

                if (isRegistering) { //nur wenn registrierung ist (flag)
                    client.sendObject(new packets.client.connection.RegisterRequestPacket(username, password)); //neues register packet
                } else {
                    client.sendObject(new packets.client.connection.LoginRequestPacket(username, password));
                }

                // BACKLOG: (@Daniel || @Kumai) actually await ConfirmConnectionPacket.
                // Login / Auth client-side. Refuse to go to the gametable until player has
                // successfully logged in.
                // Reject:
                // names in use or null name (empty string, only spaces, etc).
                // passwords that are too short

                // TODO: (@Fede) handle lobby selection and game logic.

                //frame.dispose(); //ERSTMAL auskommmentiert, damit nicht direkt Fenster weggeht und Gametable kommt bei fehlerhafter Registerirung

                // TODO: (@Fede) move playerCount (4 here) to being managed by the lobby

                // TODO: Gametable fixen, wenn man openGame macht (nach Registrierung bzw. Login), momentan auskommentiert
                //Gametable gametable = new Gametable(client, username, 4); //kommentar von zeile drüber

                //gametable.setVisible(true); //kommentar von zeile drüber
                //client.getPacketHandler().gametable = gametable;
            } else {
                System.out.printf("Failed to connect to the server: %s:%d\n", hostname, port);//habe hier %d anstatt %i erstmal gemacht, da error
            }
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }


    /*
    public static void openGame(String[] args, JTextField nameField, JFrame frame) {
        try {
            String username = nameField.getText();
            String hostname = "scilab-0047.informatik.uni-kl.de";

            final int port = 1234;

            if (args.length > 0 && (args[0].equals("-l") || args[0].equals("--localhost"))) {
                System.out.println("connecting to server on localhost...");
                hostname = "localhost";
            } else {
                System.out.println("connecting to server on scilab...");
            }

            Client client = new Client(hostname, port);
            if (client.connect()) {
                client.sendObject(new RequestConnectionPacket(username));

                // BACKLOG: (@Daniel || @Kumai) actually await ConfirmConnectionPacket.
                // Login / Auth client-side. Refuse to go to the gametable until player has
                // successfully logged in.
                // Reject:
                // names in use or null name (empty string, only spaces, etc).
                // passwords that are too short

                // TODO: (@Fede) handle lobby selection and game logic.

                frame.dispose();

                // TODO: (@Fede) move playerCount (4 here) to being managed by the lobby

                Gametable gametable = new Gametable(client, username, 4);

                gametable.setVisible(true);
                client.getPacketHandler().gametable = gametable;
            } else {
                System.out.printf("Failed to connect to the server: %s:%i\n", hostname, port);
            }
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

     */

}
