package client;

import assets.Card;
import assets.Hand;
import packets.PlayCardPacket;
import packets.StartGamePacket;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

public class Gametable extends JFrame {
    private Client  client;
    private int     playerCount;
    private Hand    playerHand;
    private Card    currentCard = null;
    private int     activePlayerId;
    private String  activePlayerName;
    private boolean isActive = false;
    private int     playerId;
    private String  playerName;

    private JPanel mainPanel;       //Hauptpanel
    private JPanel playerHandPanel; //Panel der eigenen Hand ("issue: Es können nur die eigenen Karten gesehen werden")
    private JPanel opponentPanels;  //andere Spieler
    private JPanel cardsTextPanel;
    private JPanel buttonPanel;

    public Gametable(Client client, String name, int playerCount) {
        this.client      = client;
        this.playerName  = name;
        this.playerCount = playerCount;

        openUI();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.close();
                System.exit(0);
            }
        });

        client.getPacketHandler().gametable = this;
    }

    public void openUI() {
        setTitle("Gametable von " + playerName);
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

        createStartButton();

        cardsTextPanel = new JPanel();
        cardsTextPanel.setBackground(Color.WHITE);
        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        playerHandPanel.add(buttonPanel, BorderLayout.NORTH);
        playerHandPanel.add(cardsTextPanel, BorderLayout.CENTER);

        add(playerHandPanel, BorderLayout.SOUTH);
    }

    public void createStartButton(){
        JButton startButton = new JButton("Start");
        startButton.addActionListener(e -> {
            System.out.println("Starting Game");
            client.sendObject(new StartGamePacket(playerCount));
        });

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(startButton);
    }

    public void removeStartButton(){
        playerHandPanel.remove(buttonPanel);
    }

    // TODO: actually show enemies with amount of cards in hand
    // colour each enemy differently
    private void createOpponentPanels() {
        opponentPanels = new JPanel();
        opponentPanels.setBackground(Color.WHITE);
        opponentPanels.setPreferredSize(new Dimension (1200, 200));
        opponentPanels.setLayout(new GridLayout(1,7, 10, 0));

        if(activePlayerName == null){
            opponentPanels.add(new JLabel("The game has not started."));
        }
        else{
            opponentPanels.add(new JLabel(activePlayerName + "'s turn."));
        }

        add(opponentPanels, BorderLayout.NORTH);
    }

    private void playCard(Card card) {
        System.out.println("Playing card: " + card.getName());
        client.sendObject(new PlayCardPacket(card.getId()));
        playerHand.removeCard(card.getId());
        setIsActive(false);

        // TODO: update active player name here, too!
    }

    public void initCards(ArrayList<Integer> cardsId) {
        removeStartButton();
        playerHand = new Hand(cardsId);
        System.out.println("Cards received: " + playerHand.getCardsName());

        cardsTextPanel.removeAll();
        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        updateCards();
    }

    // TODO: (@Fede): integrate painted card assets.

    public void updateCards() {
        createOpponentPanels();
        cardsTextPanel.removeAll();
        for (Card card : playerHand.getCards()) {
            JButton cardButton = new JButton(card.getName());
            cardButton.setPreferredSize(new Dimension(100, 150));
            cardButton.setFont(new Font("Arial", Font.BOLD, 12));
            if(isActive && (currentCard == null || currentCard.getEnemies().contains(card.getId()))){
                cardButton.setBackground(Color.CYAN);
                cardButton.addActionListener(e -> playCard(card));
            }else{
                cardButton.setBackground(Color.YELLOW);
            }
            cardButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

            cardsTextPanel.add(cardButton);
        }

        cardsTextPanel.revalidate();
        cardsTextPanel.repaint();
    }

    // TODO: (@Daniel || @Arold): we need to show the last played card(s) on the table. (1 elephant, 2 shrimp, etc)
    // TODO: (@Kumai): implement "passing" a turn, "leer" is not needed anymore as stalemate.
    // When a player can't play anything, only highlight "pass" button.
    public void cardWasPlayed(Card card) {
        mainPanel.removeAll();
        JLabel lbl;
        if(card != null){
            lbl = new JLabel("Playing card: " + card.getName());
        }else{
            lbl = new JLabel("leer");
        }
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lbl);
        mainPanel.revalidate();
        mainPanel.repaint();

        currentCard = card;

        // TODO:
        // create enemyCards of EnemyHand
        // packet PlayCardPacket should send the player that played the card to update `enemyCards`
    }

    public void setActivePlayer(int activePlayerId, String activePlayerName) {
        this.activePlayerId   = activePlayerId;
        this.activePlayerName = activePlayerName;
        setIsActive(this.playerId == activePlayerId);
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
        updateCards();
    }

    public void printInvalidMove() {
        JOptionPane.showMessageDialog(
                mainPanel,
                "Invalid move!",
                "Warning",
                JOptionPane.WARNING_MESSAGE
        );
    }

    public void removePlayedCards() {
        currentCard = null;
        cardWasPlayed(null);
        updateCards();
    }

    public void setPlayer(int id, String name){
        this.playerId   = id;
        this.playerName = name;
    }
}
