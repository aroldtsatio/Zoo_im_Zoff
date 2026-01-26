package client.gui.screens;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.ui.FlatLineBorder;
import com.formdev.flatlaf.ui.FlatRoundBorder;
import com.formdev.flatlaf.ui.FlatScrollPaneBorder;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import client.Client;
import client.gui.NavigationController;
import client.gui.ScreenID;
import client.gui.UIConfig;
import client.gui.panels.NotificationPanel;
import packets.client.pregame.CreateLobbyPacket;
import packets.client.pregame.GetLobbiesPacket;
import packets.client.pregame.JoinLobbyPacket;
import shared.LobbyData;

public class LobbyScreen extends GameScreen{
    private boolean isScreenActive = false;
    private Thread refreshThread;
    
    private RoundedPanel card;
    private JPanel lobbyListContainer;
    private Client client;
    private LobbyData[] lobbies;

    public LobbyScreen(NavigationController controller, Client client) {
        super(controller);
        this.client = client;

        this.setLayout(new BorderLayout());

        GradientPanel background = new GradientPanel(UIConfig.PRIMARY_BLUE, UIConfig.ACCENT_BLUE);
        background.setLayout(new GridBagLayout());

        this.createCard();

        this.createTitle("Available Lobbies");

        this.createSpace(20);

        this.createBrowser();

        this.createSpace(20);

        this.createLineSeparator();

        this.createSpace(20);

        this.createTitle("Create New Lobby");

        this.createSpace(20);

        this.createCreateLobby();

        background.add(card, new GridBagConstraints());
        this.add(background, BorderLayout.CENTER);

        // Debug (delete)
        this.updateLobbies(new LobbyData[]{new LobbyData("NAME1", 3, 8, "ADMIN_NAME1"), new LobbyData("NAME2", 3, 8, "ADMIN_NAME2")});
    }

    private void createSpace(int n) {
        this.card.add(Box.createVerticalStrut(n));
    }
    private void createCard() {
        this.card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        card.setPreferredSize(new Dimension(900, 700));
    }

    private void createTitle(String title) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConfig.TITLE_FONT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.card.add(titleLabel);
    }

    private void createBrowser() {
        this.lobbyListContainer = new JPanel();
        this.lobbyListContainer.setLayout(new BoxLayout(lobbyListContainer, BoxLayout.Y_AXIS));
        this.lobbyListContainer.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(lobbyListContainer);
        scrollPane.setPreferredSize(new Dimension(500, 200));
        scrollPane.setBorder(new FlatScrollPaneBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(new Color(245, 245, 245)); 

        Color scrollPaneBG = new Color(242, 242, 242);
        scrollPane.setBackground(scrollPaneBG);
        scrollPane.getViewport().setBackground(scrollPaneBG);
        this.lobbyListContainer.setBackground(scrollPaneBG);
        this.lobbyListContainer.setOpaque(true);

        this.createSpace(10);
        this.card.add(scrollPane);
    }

    private void createCreateLobby() {
        JLabel nameLabel = new JLabel("Lobby Name:");
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextField lobbyNameField = createAndGetField();


        JLabel sizeLabel = new JLabel("Number of Players:");
        sizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        Integer[] playerOptions = {2, 3, 4, 5, 6, 7};
        JComboBox<Integer> lobbySizeDropdown = new JComboBox<>(playerOptions);
        lobbySizeDropdown.setMaximumSize(new Dimension(200, 40));

        JButton createButton = primaryButton("Create");
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(nameLabel);
        card.add(lobbyNameField);

        card.add(Box.createVerticalStrut(10));

        card.add(sizeLabel);
        card.add(lobbySizeDropdown);

        card.add(Box.createVerticalStrut(15));

        card.add(createButton);

        createButton.addActionListener(e -> {
            System.out.println("Creating Lobby...");
            String lobbyName = lobbyNameField.getText();
            int lobbySize = (int) lobbySizeDropdown.getSelectedItem();

            if (!lobbyName.isEmpty()) {
                this.client.sendObject(new CreateLobbyPacket(lobbyName, lobbySize));
            } else {
                NotificationPanel.showMessage(this, "please enter a valid number");
            }
        });
    }

    private JTextField createAndGetField(){
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(200, 40));
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    private void createLineSeparator() {
        this.card.add(this.newSeparator());
    }

    private JSeparator newSeparator() {
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(500, 1));
        separator.setForeground(new Color(200, 200, 200));
        return separator;
    }

    private boolean isInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }// Wake it up from sleep to stop immediately
    }

    public void startRefreshing() {
        if (isScreenActive) return;

        this.isScreenActive = true;

        refreshThread = new Thread(() -> {
            try {
                while (isScreenActive) {
                    client.sendObject(new GetLobbiesPacket());
                    Thread.sleep(3000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        refreshThread.setDaemon(true); // Ensures thread closes if app exits
        refreshThread.start();
    }

    public void stopRefreshing() {
        this.isScreenActive = false;
        if (refreshThread != null) {
            refreshThread.interrupt(); 
        }
    }
    public void updateLobbies(LobbyData[] lobbies){
        lobbyListContainer.removeAll();
        for (LobbyData lobby : lobbies) {
            JPanel entry = new JPanel(new BorderLayout());
            entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            entry.setBackground(Color.WHITE);

            entry.setBorder(BorderFactory.createCompoundBorder(
                new FlatLineBorder(new Insets(0, 0, 0, 0), new Color(220, 220, 220), 1, 15),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));

            JLabel info = new JLabel(
                "<html><b>" + lobby.lobbyName + " (" + lobby.playerCount + "/" + lobby.size + ")</b>" +
                "<font color='gray'>&nbsp;&nbsp;By: " + lobby.adminName + "</font></html>"
            );

            JButton joinBtn = secondaryButton("Join");
            joinBtn.setBackground(UIConfig.ACCENT_BLUE);
            joinBtn.setForeground(Color.WHITE);
            joinBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            joinBtn.addActionListener(e -> client.sendObject(new JoinLobbyPacket(lobby.lobbyName)));

            entry.add(info, BorderLayout.WEST);
            entry.add(joinBtn, BorderLayout.EAST);

            lobbyListContainer.add(entry);
            lobbyListContainer.add(Box.createVerticalStrut(10));
        }
        lobbyListContainer.revalidate();
        lobbyListContainer.repaint();
    }
    
    public void onLobbyPacket() {
        controller.showScreen(ScreenID.GAMETABLE);
    }

    public void onInvalidLobbyPacket() {
        NotificationPanel.showMessage(this, "Lobby doesn't exist or is deleted");
    }
}
