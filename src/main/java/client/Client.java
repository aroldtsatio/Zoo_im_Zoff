package client;

import packets.client.connection.DisconnectPlayerPacket;
import packets.client.connection.LoginRequestPacket;
import packets.client.connection.RegisterRequestPacket;

import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.net.SocketException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import client.gui.GameWindow;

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

    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();

            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
        } catch (Exception e) {
            System.err.println("ohne Flatlaf ausführen");
        }

        SwingUtilities.invokeLater(() -> {
            JFrame f = createLoginFrame(args);
            f.setVisible(true);
        });
    }

    private static JFrame createLoginFrame(String[] args) {
        JFrame frame = new JFrame("Zoff im Zoo – Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(520, 340));
        frame.setLocationRelativeTo(null);

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font titleFont = new Font("Segoe UI", Font.BOLD, 22);

        // Background gradient panel
        GradientPanel background;
        background = new GradientPanel(
                new Color(18, 42, 120),
                new Color(52, 98, 170)
        );
        background.setLayout(new GridBagLayout());
        background.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Card
        RoundedPanel card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Anmelden");
        title.setFont(titleFont);
        title.setForeground(new Color(20, 28, 35));

        JLabel subtitle = new JLabel("Bitte Benutzername und Passwort eingeben.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(90, 100, 112));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        JTextField usernameField = new JTextField();
        usernameField.setFont(baseFont);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(baseFont);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridx = 0; c.gridy = 0;
        form.add(label("Benutzername", baseFont), c);
        c.gridy = 1;
        form.add(usernameField, c);

        c.gridy = 2;
        form.add(label("Passwort", baseFont), c);
        c.gridy = 3;
        form.add(passwordField, c);

        JLabel statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(170, 0, 0));

        JButton loginButton = primaryButton("Login", baseFont);
        JButton registerButton = secondaryButton("Registrieren", baseFont);
        JButton cancelButton = secondaryButton("Abbrechen", baseFont);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(registerButton);
        buttons.add(loginButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        background.add(card, new GridBagConstraints());
        frame.setContentPane(background);

        frame.getRootPane().setDefaultButton(loginButton);

        cancelButton.addActionListener(e -> System.exit(0));
        registerButton.addActionListener(e -> openRegistrationDialog(frame, args));

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (!validateCredentials(username, password, statusLabel)) return;

            openGame(args, username, password, frame, false);
        });

        usernameField.addActionListener(e -> loginButton.doClick());
        passwordField.addActionListener(e -> loginButton.doClick());

        frame.pack();
        return frame;
    }

    private static JLabel label(String text, Font font) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(new Color(45, 55, 65));
        return l;
    }

    private static boolean validateCredentials(String username, String password, JLabel statusLabel) {
        if (username == null || username.trim().isEmpty()) {
            statusLabel.setText("Bitte Benutzername eingeben.");
            return false;
        }
        if (password == null || password.isEmpty()) {
            statusLabel.setText("Bitte Passwort eingeben.");
            return false;
        }
        if (password.length() < 4) {
            statusLabel.setText("Passwort ist zu kurz (min. 4 Zeichen).");
            return false;
        }
        statusLabel.setText(" ");
        return true;
    }

    public static void openRegistrationDialog(JFrame parent, String[] args) {
        JDialog dialog = new JDialog(parent, "Registrieren", true);
        dialog.setMinimumSize(new Dimension(520, 360));
        dialog.setLocationRelativeTo(parent);

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 14);

        GradientPanel background = new GradientPanel(
                new Color(18, 42, 120),
                new Color(52, 98, 170)
        );
        background.setLayout(new GridBagLayout());
        background.setBorder(new EmptyBorder(18, 18, 18, 18));

        RoundedPanel card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Neues Konto erstellen");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(20, 28, 35));

        JTextField usernameField = new JTextField();
        usernameField.setFont(baseFont);

        JPasswordField pw1 = new JPasswordField();
        pw1.setFont(baseFont);

        JPasswordField pw2 = new JPasswordField();
        pw2.setFont(baseFont);

        JLabel statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(170, 0, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridx = 0; c.gridy = 0;
        form.add(label("Benutzername", baseFont), c);
        c.gridy = 1;
        form.add(usernameField, c);

        c.gridy = 2;
        form.add(label("Passwort", baseFont), c);
        c.gridy = 3;
        form.add(pw1, c);

        c.gridy = 4;
        form.add(label("Passwort bestätigen", baseFont), c);
        c.gridy = 5;
        form.add(pw2, c);

        JButton createBtn = primaryButton("Account erstellen", baseFont);
        JButton cancelBtn = secondaryButton("Abbrechen", baseFont);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancelBtn);
        buttons.add(createBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        background.add(card, new GridBagConstraints());
        dialog.setContentPane(background);

        cancelBtn.addActionListener(e -> dialog.dispose());

        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String p1 = new String(pw1.getPassword());
            String p2 = new String(pw2.getPassword());

            if (username.isEmpty()) {
                statusLabel.setText("Bitte Benutzername eingeben.");
                return;
            }
            if (p1.isEmpty() || p2.isEmpty()) {
                statusLabel.setText("Bitte Passwort eingeben.");
                return;
            }
            if (!p1.equals(p2)) {
                statusLabel.setText("Passwörter stimmen nicht überein.");
                return;
            }
            if (p1.length() < 4) {
                statusLabel.setText("Passwort ist zu kurz (min. 4 Zeichen).");
                return;
            }

            dialog.dispose();
            openGame(args, username, p1, parent, true);
        });

        dialog.getRootPane().setDefaultButton(createBtn);
        dialog.pack();
        dialog.setVisible(true);
    }

    public static void openGame(String[] args, String username, String password, JFrame loginFrame, boolean isRegistering) {
        try {
            String hostname = "scilab-0047.informatik.uni-kl.de";
            final int port = 1234;

            if (args.length > 0 && (args[0].equals("-l") || args[0].equals("--localhost"))) {
                hostname = "localhost";
                System.out.println("connecting to server on localhost...");
            } else {
                System.out.println("connecting to server on scilab...");
            }

            Client client = new Client(hostname, port);
            if (!client.connect()) {
                JOptionPane.showMessageDialog(
                        loginFrame,
                        "Verbindung zum Server fehlgeschlagen: " + hostname + ":" + port,
                        "Fehler",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

                Gametable gametable = new Gametable(client, username, 4);
            gametable.setVisible(false);

                client.getPacketHandler().gametable = gametable;
            client.getPacketHandler().loginFrame = loginFrame;

            if (isRegistering) {
                client.sendObject(new RegisterRequestPacket(username, password));
            } else {
                client.sendObject(new LoginRequestPacket(username, password));
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "Unerwarteter Fehler: " + e.getMessage(),
                    "Fehler",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    //farblich markiert wird der primaryButton (Hier Login und Account erstellen). auch mit Enter ausführbar
    private static JButton primaryButton(String text, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);

        b.putClientProperty("JButton.buttonType", "roundRect");

        b.setBackground(new Color(35, 125, 220));
        b.setForeground(Color.WHITE);

        b.setOpaque(true);

        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    private static JButton secondaryButton(String text, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);

        b.putClientProperty("JButton.buttonType", "roundRect");

        //beim sekundären button standard
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    // Gradient background panel
    static class GradientPanel extends JPanel {
        private final Color top;
        private final Color bottom;

        GradientPanel(Color top, Color bottom) {
            this.top = top;
            this.bottom = bottom;
            setOpaque(true);
            }


        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, top, 0, getHeight(), bottom);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // Rounded card panel
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;

        RoundedPanel(int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(230, 235, 242));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
    public String getUsername(){
        return username;
    }

}
