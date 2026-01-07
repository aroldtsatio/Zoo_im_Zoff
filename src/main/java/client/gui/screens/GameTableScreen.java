package client.gui.screens;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import packets.client.ingame.PassRoundPacket;
import packets.client.ingame.PlayCardsPacket;
import packets.client.pregame.StartGamePacket;
import shared.Card;
import shared.Deck;
import shared.Hand;
import shared.CardsOnTable;
import shared.GameRules;
import client.Client;
import client.game.PlayerHand;
import client.gui.NavigationController;
import client.gui.UIConfig;
import client.gui.panels.ButtonsPanel;

import javax.management.loading.ClassLoaderRepository;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;


public class GameTableScreen extends GameScreen {
    private Client  client;
    private int     playerCount;
    private PlayerHand    playerHand;
    private final CardsOnTable cardsOnTable = new CardsOnTable();
    private final Map<JButton, Card> playerCardsButtons = new LinkedHashMap<>();
    private final CardsOnTable selectedCards = new CardsOnTable();
    private final ArrayList<JButton> selectedCardsButtons = new ArrayList<>();
    private String  activePlayerName;
    private boolean isActive = false;
    private String  playerName;

    private JPanel mainPanel;       //Hauptpanel
    private JPanel playerHandPanel; //Panel der eigenen Hand ("issue: Es können nur die eigenen Karten gesehen werden")
    private JPanel opponentPanels;  //andere Spieler
    private JPanel cardsTextPanel;
    private final ButtonsPanel buttonsPanel = new ButtonsPanel(new FlowLayout(FlowLayout.RIGHT));
    private int lobbyId;
    private JLabel lobbyIdLabel;

    public GameTableScreen(NavigationController controller, Client client, int playerCount) {
        super(controller);
        this.client      = client;
        this.playerCount = playerCount;

        openUI();
    }

    public void openUI() {
        this.setLayout(new BorderLayout());

        GradientPanel background = new GradientPanel(UIConfig.PRIMARY_BLUE, UIConfig.ACCENT_BLUE);
        background.setLayout(new BorderLayout());
        this.add(background, BorderLayout.CENTER);

        createMainArea();
        createPlayerHandPanel();
        createOpponentPanels();
    }

    private void createMainArea() {
        mainPanel = new JPanel();
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setPreferredSize(new Dimension(1200,100));
        mainPanel.add(new JLabel("leer"));
        add(mainPanel, BorderLayout.CENTER);
    }

    private void createPlayerHandPanel() {
        playerHandPanel = new JPanel(new BorderLayout());
        playerHandPanel.setBackground(new Color(0, 0, 0, 60));
        playerHandPanel.setPreferredSize(new Dimension(1200, 600));
        playerHandPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        this.initButtons();

        cardsTextPanel = new JPanel();
        cardsTextPanel.setBackground(Color.WHITE);
        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        playerHandPanel.add(this.buttonsPanel, BorderLayout.NORTH);
        playerHandPanel.add(cardsTextPanel, BorderLayout.CENTER);

        add(playerHandPanel, BorderLayout.SOUTH);
    }

    private void initButtons(){
        buttonsPanel.createStartButton(e -> this.startGame());
        buttonsPanel.createPassButton(e -> this.passTurn());
        buttonsPanel.createPlayCardsButton(e -> this.playCards());
    }

    private void startGame(){
        System.out.println("Starting Game");
        client.sendObject(new StartGamePacket(playerCount));
    }
 
    private void passTurn(){
        System.out.println("Passing turn");
        client.sendObject(new PassRoundPacket());
        this.selectedCards.clear();
        this.buttonsPanel.disablePassButton();
        this.buttonsPanel.disablePlayCardsButton();
        setIsActive(false);
        this.updateCards();
    }

    private void playCards() {
        System.out.println("Playing cards: " + this.selectedCards);
        client.sendObject(new PlayCardsPacket(
            this.selectedCards.getCardId(),
            this.selectedCards.getNumCards(),
            this.selectedCards.getNumChameleons(),
            this.selectedCards.getNumMosquitos()
        ));
        playerHand.removeCards(this.selectedCards);
        this.selectedCards.clear();
        this.buttonsPanel.disablePassButton();
        this.buttonsPanel.disablePlayCardsButton();
        setIsActive(false);
        this.createCards();
    }

    // TODO: actually show enemies with amount of cards in hand
    // colour each enemy differently
    private void createOpponentPanels() {
        opponentPanels = new JPanel();
        opponentPanels.setBackground(Color.WHITE);
        opponentPanels.setPreferredSize(new Dimension (1200, 100));
        opponentPanels.setLayout(new GridLayout(1,7, 10, 0));

        this.lobbyIdLabel = new JLabel("Lobby ID: " + this.lobbyId);
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        opponentPanels.add(this.lobbyIdLabel);
        opponentPanels.add(new JLabel("The game has not started."));

        add(opponentPanels, BorderLayout.NORTH);
    }
    
    private void updateOpponentPanels(){
        opponentPanels.removeAll();
        opponentPanels.add(new JLabel(activePlayerName + "'s turn."));
        opponentPanels.revalidate();
        opponentPanels.repaint();
    }

    public void initCards(ArrayList<Integer> cardsId) {
        this.buttonsPanel.hideButtons();
        this.buttonsPanel.showPlayCardsButton();
        this.buttonsPanel.showPassButton();
        playerHand = new PlayerHand(cardsId);
        System.out.println("Cards received: " + playerHand.getCardsName());

        cardsTextPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        createCards();
    }

    // TODO: (@Fede): integrate painted card assets.

    public void createCards() {
        cardsTextPanel.removeAll();
        this.playerCardsButtons.clear();
        for (int cardId : playerHand.getCards()) {
            Card card = Deck.getCard(cardId);

            JButton cardButton = new JButton(card.getName());
            this.playerCardsButtons.put(cardButton, card);

            cardButton.setPreferredSize(new Dimension(120, 180));
            cardButton.setFont(new Font("Arial", Font.BOLD, 14));
            cardButton.setFocusPainted(false);

            cardButton.setBackground(new Color(240, 200, 100));
            cardButton.addActionListener(e -> shake(cardButton));

            cardsTextPanel.add(cardButton);
        }

        cardsTextPanel.revalidate();
        cardsTextPanel.repaint();

    }

    public void updateCards() {

        int[] playableCardsList;

        if (this.isActive){
            playableCardsList = playerHand.getPlayableCardsList(this.cardsOnTable, this.selectedCards);
        } else{
            playableCardsList = new int[13];
        }


        if (this.isActive && GameRules.canPassTurn(this.cardsOnTable))
            this.buttonsPanel.enablePassButton();
        else
            this.buttonsPanel.disablePassButton();

        if(GameRules.canPlayCard(this.cardsOnTable, this.selectedCards))
            this.buttonsPanel.enablePlayCardsButton();
        else 
            this.buttonsPanel.disablePlayCardsButton();

        for (Map.Entry<JButton, Card> cardButtonEntry : playerCardsButtons.entrySet()) {
            JButton cardButton = cardButtonEntry.getKey();
            Card card = cardButtonEntry.getValue();
            boolean selected = this.selectedCardsButtons.contains(cardButton);
            boolean playable = false;

            if (playableCardsList[card.getId()] > 0) {
                    playable = true;
                    playableCardsList[card.getId()]--;
            }

            if (selected) {
                cardButton.setBackground(Color.lightGray);
                this.replaceListenersInButton(cardButton, e -> this.unselectCard(cardButton, card));
            }else if (playable) {
                cardButton.setBackground(new Color(140, 200, 255));
                this.replaceListenersInButton(cardButton, e -> this.selectCard(cardButton, card));
            } else {
                cardButton.setBackground(new Color(240, 200, 100));
                this.replaceListenersInButton(cardButton, e -> shake(cardButton));
            }
        }
    }



    private void selectCard(JButton cardButton, Card card){
        if (!this.selectedCards.isEmpty()){
            this.selectedCardsButtons.add(cardButton);
            if (this.selectedCards.getCardId() == card.getId()) {
                this.selectedCards.increment();
            } else if (card.getId() == Deck.CHAMAELEON) {
                this.selectedCards.addChameleon();
            } else if (card.getId() == Deck.MUECKE && this.selectedCards.getCardId() == Deck.ELEFANT && this.selectedCards.getNumCards() - 2*this.selectedCards.getNumMosquitos() > 0) {
                // card chosen is Muecke and there is enough elefants
                this.selectedCards.addMosquito();
            } else {
                System.err.println("now allowed to choose card: " + card);
                this.selectedCardsButtons.remove(cardButton);
            }
        }else{
            this.selectedCards.setCard(card);
            this.selectedCardsButtons.clear();
            this.selectedCardsButtons.add(cardButton);
        }
        this.updateCards();
    }

    private void unselectCard(JButton cardButton, Card card){
        if (this.selectedCards.getNumCards() > 1){

            this.selectedCardsButtons.remove(cardButton);

            if (this.selectedCards.getCardId() == card.getId()){
                this.selectedCards.decrement();
            }else if(card.getId() == Deck.CHAMAELEON){
                this.selectedCards.removeChameleon();
            }else if(card.getId() == Deck.MUECKE){
                this.selectedCards.removeMosquito();
            }else{
                System.err.println("now allowed to remove card: " + card);
                this.selectedCardsButtons.add(cardButton);
            }
        }else{
            this.selectedCards.clear();
            this.selectedCardsButtons.clear();
        }
        if(this.selectedCards.isEmpty()){
           this.buttonsPanel.disablePassButton();
        }
        this.updateCards();
    }

    private void replaceListenersInButton(JButton btn, ActionListener newListener) {
    for (ActionListener l : btn.getActionListeners())
        btn.removeActionListener(l);

    btn.addActionListener(newListener);
}

    private void shake(JButton btn) {
        Color originalColor = btn.getBackground();

        final int shakeTimes = 6;

        Timer timer = new Timer(40, null);
        timer.addActionListener(new ActionListener() {
            int count = 0;
            boolean offset = false;

            @Override
            public void actionPerformed(ActionEvent e) {
                btn.setBackground(new Color(255, 120, 120));
                if (offset) {
                    btn.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
                } else {
                    btn.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));
                }
                offset = !offset;

                count++;
                if (count >= shakeTimes) {
                    timer.stop();
                    btn.setBackground(originalColor);
                    btn.setBorder(UIManager.getBorder("Button.border"));
                }
            }
        });

        timer.start();
    }


    // TODO: (@Daniel || @Arold): we need to show the last played card(s) on the table. (1 elephant, 2 shrimp, etc)
    public void cardWasPlayed(CardsOnTable cards) {
        this.cardsOnTable.set(cards);

        this.updateMainPanel();

        // TODO:
        // create enemyCards of EnemyHand
        // packet PlayCardPacket should send the player that played the card to update `enemyCards`
    }

    public void removePlayedCards() {
        this.cardsOnTable.clear();

        this.updateMainPanel();
    }

    private void updateMainPanel(){
        mainPanel.removeAll();
        JLabel lbl = new JLabel(this.cardsOnTable.toString());

        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lbl);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void turnWasPassed() {
        System.out.println("Turn was passed");
    }

    public void setActivePlayer(String activePlayerName) {
        this.activePlayerName = activePlayerName;
        this.updateOpponentPanels();
        setIsActive(this.playerName.equals(this.activePlayerName));
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
        if (this.isActive){
            playerHand.calculatePlayableCards(this.cardsOnTable);
        }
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

    public void setPlayer(String name){
        this.playerName = name;
    }

    public void onLobbyPacket(int lobbyId) {
        this.lobbyId = lobbyId;

        this.lobbyIdLabel.setText("Lobby ID: " + lobbyId);
        this.opponentPanels.revalidate();
        this.opponentPanels.repaint();
    }
}
