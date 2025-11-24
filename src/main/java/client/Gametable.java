package client;

import assets.Card;
import packets.PlayCardPacket;
import packets.StartGamePacket;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class Gametable extends JFrame {
    private Client client;
    private String username;
    private int playerCount;

    private JPanel mainPanel; //Hauptpanel
    private JPanel playerHandPanel;//Panel der eigenen Hand ("issue: Es können nur die eigenen Karten gesehen werden")
    private JPanel opponentPanels; //andere Spieler
    private JPanel cardsTextPanel;

    public Gametable(Client client, String username, int playerCount) {
        this.client = client;
        this.username = username;
        this.playerCount = playerCount;




        openUI();


        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.close();
                //system.exit(0); von intellij vorgeschlagen

            }
        });

        client.getPacketHandler().setGametable(this);



    }
    public void openUI() {
        setTitle("Gametable von " + username);
        setSize(1200,800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        createMainArea();
        createPlayerHandPanel();
        createOpponentPanels();

        getContentPane().setBackground(Color.GREEN);

    }

    private void createMainArea() {
        mainPanel = new JPanel();
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setPreferredSize(new Dimension(1200,300));
        add(mainPanel, BorderLayout.CENTER);
    }

    private void createPlayerHandPanel() {
        playerHandPanel = new JPanel();
        playerHandPanel.setBackground(Color.WHITE);
        playerHandPanel.setPreferredSize(new Dimension(1200, 300));
        playerHandPanel.setLayout(new BorderLayout());

        // FIX: (@Daniel) this needs to be moved to a "READY" button
        // that all players have to press (maybe add PlayerReadyPacket).
        // Don't give a single client the power to start the game.
        JButton startButton = new JButton("Start");
        startButton.addActionListener(e -> {
            System.out.println("Starting Game");
            client.sendObject(new StartGamePacket(playerCount));
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(startButton);


        cardsTextPanel = new JPanel();
        cardsTextPanel.setBackground(Color.WHITE);
        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));


        playerHandPanel.add(buttonPanel, BorderLayout.NORTH);
        playerHandPanel.add(cardsTextPanel, BorderLayout.CENTER);

        add(playerHandPanel, BorderLayout.SOUTH);
    }



    private void createOpponentPanels() {
        opponentPanels = new JPanel();
        opponentPanels.setBackground(Color.WHITE);
        opponentPanels.setPreferredSize(new Dimension (1200, 200));
        opponentPanels.setLayout(new GridLayout(1,7, 10, 0));
        opponentPanels.add(new JLabel("Deine Gegner:"));

        add(opponentPanels, BorderLayout.NORTH);

    }

    private void playCard(String cardName) {
        //Packet erstellen und senden
        System.out.println("Playing card: " + cardName);
        client.sendObject(new PlayCardPacket(cardName));
        //PlayCardPacket packet = new PlayCardPacket(username, card);
        //client.sendObject(packet);

    }

    public void updateCards(ArrayList<Card> cards) {
        System.out.println("Cards received: " + cards);

        cardsTextPanel.removeAll();
        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));


        for (Card card : cards) {
            JButton cardButton = new JButton(card.getName());
            cardButton.setPreferredSize(new Dimension(100, 150));
            cardButton.setFont(new Font("Arial", Font.BOLD, 12));
            cardButton.setBackground(Color.YELLOW);
            cardButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));


            cardButton.addActionListener(e -> playCard(card.getName()));

            cardsTextPanel.add(cardButton);
        }

        cardsTextPanel.revalidate();
        cardsTextPanel.repaint();
    }
    public void cardWasPlayed(String cardName) {
        mainPanel.removeAll();
        JLabel lbl = new JLabel("Playing card: " + cardName);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lbl);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

}

