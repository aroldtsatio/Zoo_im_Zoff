package client.gui.screens;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import client.Client;
import client.gui.NavigationController;
import client.gui.ScreenID;

public class LoginScreen extends GameScreen{
    private final JTextField nameField;

    public LoginScreen(NavigationController controller, Client client) {
        super(controller);

        JPanel inputPanel    = new JPanel();
        JPanel buttonPanel   = new JPanel();
        JLabel nameLabel     = new JLabel("Enter your username:");
        this.nameField = new JTextField();
        JButton doneButton   = new JButton("Done");
        JButton cancelButton = new JButton("Cancel");

        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.PAGE_AXIS));
        buttonPanel.setLayout(new FlowLayout());

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        buttonPanel.add(cancelButton);
        buttonPanel.add(doneButton);

        this.add(inputPanel,  BorderLayout.PAGE_START);
        this.add(buttonPanel, BorderLayout.PAGE_END);

        cancelButton.addActionListener(e -> {
            System.out.println("User cancelled.");
            System.exit(0);
        });

        doneButton.addActionListener(e -> handleLogin(client));
        nameField.addActionListener(e -> handleLogin(client));
    }

    public void handleLogin(Client client) {
        String username = nameField.getText();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty!");
            return;
        }
        if (client.tryConnect(username)){

            this.controller.showScreen(ScreenID.GAMETABLE);

        } else {
            // TODO
            System.out.printf("Failed to connect to the server");
        }

    }


}
