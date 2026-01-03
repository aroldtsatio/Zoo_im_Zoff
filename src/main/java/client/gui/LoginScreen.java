package client.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import client.Client;

public class LoginScreen extends GameScreen{

    public LoginScreen(String[] args) {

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

        this.add(inputPanel,  BorderLayout.PAGE_START);
        this.add(buttonPanel, BorderLayout.PAGE_END);

        cancelButton.addActionListener(e -> {
            System.out.println("User cancelled.");
            System.exit(0);
        });

        doneButton.addActionListener(e -> openGame(args, nameField));
        nameField.addActionListener(e -> openGame(args, nameField));
    }

    public void openGame(String[] args, JTextField nameField) {
        if (Client.tryConnect(args, nameField.getText())){

            RootPanel.showGameTable();

        } else {
            // TODO
            System.out.printf("Failed to connect to the server: %s:%i\n", hostname, port);
        }

    }


}
