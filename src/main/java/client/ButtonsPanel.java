package client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

public final class ButtonsPanel extends JPanel{
    private final JButton startButton = new JButton("Start");
    private final JButton passButton = new JButton("Pass");
    private final JButton playCardsButton = new JButton("Play Card(s)");

    public ButtonsPanel(FlowLayout fl) {
        super(fl);
    }

    public void createStartButton(ActionListener listener){
        startButton.addActionListener(listener);
        this.add(startButton);
    }

    public void createPassButton(ActionListener listener){
        passButton.addActionListener(listener);
        this.add(passButton);

        passButton.setVisible(false);
    }

    public void createPlayCardsButton(ActionListener listener){
        playCardsButton.addActionListener(listener);
        this.add(playCardsButton);

        playCardsButton.setVisible(false);
    }
    
    // should be done after adding or removing the button
    private void updateButtonPanel() {
        this.revalidate();
        this.repaint();
    }

    public void hideButtons(){
        this.startButton.setVisible(false);
        this.passButton.setVisible(false);
        this.playCardsButton.setVisible(false);
        this.updateButtonPanel();
    }

    public void showPassButton(){
        this.passButton.setVisible(true);
        this.passButton.setEnabled(false);
        this.updateButtonPanel();
    }

    public void enablePassButton() {
        this.passButton.setEnabled(true);
    }

    public void disablePassButton() {
        this.passButton.setEnabled(false);
    }

    public void showPlayCardsButton() {
        this.playCardsButton.setVisible(true);
        this.playCardsButton.setEnabled(false);
        this.updateButtonPanel();
    }

    public void enablePlayCardsButton() {
        this.playCardsButton.setEnabled(true);
    }

    public void disablePlayCardsButton() {
        this.playCardsButton.setEnabled(false);
    }
}
