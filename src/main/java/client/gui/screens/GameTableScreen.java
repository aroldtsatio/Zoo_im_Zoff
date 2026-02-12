package client.gui.screens;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import packets.client.ingame.ExchangeCardsPacket;
import packets.client.ingame.PassRoundPacket;
import packets.client.ingame.PlayCardsPacket;
import packets.client.pregame.LeaveGamePacket;
import packets.client.pregame.StartGamePacket;
import shared.Card;
import shared.Deck;
import shared.CardsOnTable;
import shared.GameRules;
import client.Client;
import client.game.PlayerHand;
import client.gui.NavigationController;
import client.gui.ScreenID;
import client.gui.UIConfig;
import client.gui.panels.ButtonsPanel;
import client.gui.panels.NotificationPanel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import client.gui.panels.GameHeaderPanel;

public class GameTableScreen extends GameScreen {
    private Client     client;
    private int        playerCount;
    private PlayerHand playerHand;
    private String     playerName;
    private String     activePlayerName;
    private boolean    isActive = false;
    private final CardsOnTable cardsOnTable = new CardsOnTable();
    private final Map<JButton, Card> playerCardsButtons = new LinkedHashMap<>();
    private final CardsOnTable selectedCards = new CardsOnTable();
    private final ArrayList<JButton> selectedCardsButtons = new ArrayList<>();
    private final ArrayList<ImageIcon> cardImages = new ArrayList<>();
    private int totalPoints = 0;
    private boolean exchangeMode = false;


    private JPanel mainPanel;       //Hauptpanel
    private JPanel playerHandPanel; //Panel der eigenen Hand ("issue: Es können nur die eigenen Karten gesehen werden")
    private GameHeaderPanel gameHeaderPanel;
    private JPanel cardsPanel;
    private final ButtonsPanel buttonsPanel = new ButtonsPanel();

    public String myTeam;
    public String partnerName;
    public Map<String, String> playerTeams;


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
        gameHeaderPanel = new GameHeaderPanel(this);
    }

    private void createMainArea()
    {
        String path = "";
        try
        {
            path = new java.io.File(".").getCanonicalPath();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        for(int cardId = 0; cardId < 13; ++cardId)
        {
            String cardPath = path + "/assets/" + cardId + "_downscaled.png";
            try
            {
                cardImages.add(new ImageIcon(ImageIO.read(new File(cardPath))));
            }
            catch(Exception e)
            {
                System.out.println("could not load file from path: " + cardPath);
                e.printStackTrace();
            }
        }

        String cardPath = path + "/assets/missing_card_downscaled.png";
        try
        {
            cardImages.add(new ImageIcon(ImageIO.read(new File(cardPath))));
        }
        catch(Exception e)
        {
            System.out.println("could not load file from path: " + cardPath);
            e.printStackTrace();
        }

        mainPanel = new JPanel();
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setPreferredSize(new Dimension(1200, 500));
        mainPanel.add(new JLabel(cardImages.get(13)));
        mainPanel.setBorder(new EmptyBorder(25, 0, 0, 0));
        //TESTING:
        add(mainPanel, BorderLayout.CENTER);
    }

    private void createPlayerHandPanel() {
        playerHandPanel = new JPanel(new BorderLayout());

        playerHandPanel.setBackground(new Color(0, 0, 0, 60));
        playerHandPanel.setPreferredSize(new Dimension(1200, 600));
        playerHandPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        this.initButtons();

        cardsPanel = new JPanel();
        cardsPanel.setBackground(Color.WHITE);
        // TODO: (@Fede): implement custom Layout that does the good bits of FlowLayout, while being scrollable
        // cardsPanel.setLayout(new CustomWrapLayout());

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setViewportView(cardsPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        cardsPanel.setAutoscrolls(true);

        //TESTING:

        playerHandPanel.add(this.buttonsPanel, BorderLayout.NORTH);
        playerHandPanel.add(cardsPanel, BorderLayout.CENTER);
        // playerHandPanel.add(scrollPane, BorderLayout.CENTER);

        add(playerHandPanel, BorderLayout.SOUTH);
    }

    private void initButtons(){
        buttonsPanel.createStartButton(e -> this.startGame());
        buttonsPanel.createPassButton(e -> this.passTurn());
        buttonsPanel.createPlayCardsButton(e -> this.playCards());
        buttonsPanel.createLeaveButton(e -> this.leaveGame());
        buttonsPanel.createExchangeButton(e -> sendExchangeCards());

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

    private void leaveGame() {
        System.out.println("leaving game ...");
        client.sendObject(new LeaveGamePacket());
        this.reset();
        this.controller.showScreen(ScreenID.LOBBY);
    }

    private void reset() {
        this.removeAll();
        openUI();
    }

    public void onPlayerJoinedLobby(String playerName) {
        this.gameHeaderPanel.addPlayer(playerName, false);
    }

    public void onPlayerLeftLobby(String playerName) {
        this.gameHeaderPanel.replacePlayerWithBot(playerName);
    }

    public void setPlayersInLobby(String[] playerNames, String adminName) {
        if (!adminName.equals(this.playerName)) {
            this.buttonsPanel.hideButtons();
        }
        for (String enemyName : playerNames) {
            this.gameHeaderPanel.addPlayer(enemyName, enemyName.equals(adminName));
        }
    }

    public void initCards(ArrayList<Integer> cardsId) {
        this.gameHeaderPanel.onGameStart();

        this.buttonsPanel.hideButtons();
        this.buttonsPanel.showPlayCardsButton();
        this.buttonsPanel.showPassButton();
        playerHand = new PlayerHand(cardsId);
        System.out.println("Cards received: " + playerHand.getCardsName());

        cardsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        createCards();
    }

    public void createCards() {
        cardsPanel.removeAll();
        this.playerCardsButtons.clear();

        for(int cardId : playerHand.getCards())
        {
            Card card = Deck.getCard(cardId);
            JButton cardButton = new JButton();

            try
            {
                cardButton.setIcon(cardImages.get(cardId));
            }
            catch(Exception e)
            {
                cardButton.setText(card.getName());
                e.printStackTrace();
            }

            cardsPanel.add(cardButton);
            this.playerCardsButtons.put(cardButton, card);

            cardButton.setPreferredSize(new Dimension(175, 275));
            cardButton.setFocusPainted(false);

            cardButton.setBackground(new Color(240, 200, 100));
            cardButton.addActionListener(e -> shake(cardButton));
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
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
        if (exchangeMode && selectedCardsButtons.size() >= 2) {
            NotificationPanel.showMessage(this, "You can only exchange 2 cards.");
            return;
        }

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
        for(int i = 0; i < cardsOnTable.getNumCards(); ++i)
        {
            JLabel lbl = new JLabel(cardImages.get(cardsOnTable.getCard().getId()));
            lbl.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

            mainPanel.add(lbl);
        }

        for(int i = 0; i < cardsOnTable.getNumMosquitos(); ++i)
        {
            JLabel lbl = new JLabel(cardImages.get(11));
            lbl.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

            mainPanel.add(lbl);
        }

        for(int i = 0; i < cardsOnTable.getNumChameleons(); ++i)
        {
            JLabel lbl = new JLabel(cardImages.get(12));
            lbl.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

            mainPanel.add(lbl);
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void turnWasPassed() {
        System.out.println("Turn was passed");
    }

    public void setActivePlayer(String activePlayerName) {
        this.activePlayerName = activePlayerName;
        this.gameHeaderPanel.updateActivePlayer(activePlayerName);
        this.exchangeMode = false;
        this.buttonsPanel.hideExchangeButton();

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
        NotificationPanel.showMessage(this, "Invalid move!");
    }

    public void setPlayer(String name){
        this.playerName = name;
    }

    public void onLobbyPacket(String lobbyName) {
        this.gameHeaderPanel.updateLobbyId(lobbyName);
    }

    public void onLobbyClosedPacket() {
        this.controller.showScreen(ScreenID.LOBBY);
        NotificationPanel.showMessage(
            this.controller.getLobbyScreen(),
            "Lobby is closed because admin left"
        );
        this.reset();
    }

    public void updatePointsInHeader(int points) {

        totalPoints += points;
        gameHeaderPanel.updateScore(totalPoints);
    }

    public void updateMyTeam(String team) {
        gameHeaderPanel.updateMyTeam(team);
    }

    public void updatePartner(String partnerName) {
        gameHeaderPanel.updatePartner(partnerName);
    }

    public void updateTeamScores(Map<String, Integer> teamScores) {
        gameHeaderPanel.updateTeamScores(teamScores);
    }


    public void updateOpponentTeam(String playerName, String team) {
        Color c = UIConfig.getTeamColor(team);
        boolean partner = playerName.equals(this.partnerName);
        gameHeaderPanel.updateOpponentTeam(playerName, c, partner);
    }

    public void setScores(Map<String, Integer> scores) {
        this.gameHeaderPanel.updateTeamScores(scores);
    }

    public void onStartExchange(String partnerName, boolean amISender) {
        this.partnerName = partnerName;
        this.gameHeaderPanel.updatePartner(partnerName);

        if (amISender) {
            NotificationPanel.showMessage(
                    this,
                    "Exchange phase started. Choose cards to send to " + partnerName
            );
            exchangeMode = true;
            buttonsPanel.showExchangeButton();
            buttonsPanel.disablePlayCardsButton();
            buttonsPanel.disablePassButton();
        } else {
            NotificationPanel.showMessage(
                    this,
                    "Waiting for partner " + partnerName + " to exchange cards..."
            );
            setIsActive(false);
        }
    }

    public void onUpdateHand(ArrayList<Integer> cards) {
        exchangeMode = false;
        buttonsPanel.hideExchangeButton();

        this.playerHand = new PlayerHand(cards);

        createCards();

        updateCards();

        NotificationPanel.showMessage(this, "Hand updated.");
    }

    public void onGameMessage(String message, boolean isError) {
        NotificationPanel.showMessage(this, message);
    }


    private void sendExchangeCards() {
        if (selectedCardsButtons.size() != 2) {
            NotificationPanel.showMessage(this, "Please select exactly 2 cards to exchange.");
            return;
        }

        ArrayList<Integer> cardIds = new ArrayList<>();
        for (JButton btn : selectedCardsButtons) {
            Card card = playerCardsButtons.get(btn);
            if (card != null) {
                cardIds.add(card.getId());
            }
        }

        client.sendObject(new ExchangeCardsPacket(cardIds));

        setIsActive(false);
        buttonsPanel.hideExchangeButton();

        selectedCards.clear();
        selectedCardsButtons.clear();

        NotificationPanel.showMessage(this, "Cards have been sent to your partner.");
    }







}
