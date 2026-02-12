package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

public final class ButtonsPanel extends JPanel{
    private final JButton startButton = new JButton("Start");
    private final JButton passButton = new JButton("Pass");
    private final JButton playCardsButton = new JButton("Play Card(s)");
    private final JButton leaveButton = new JButton("Leave Game");
    private final JButton exchangeButton = new JButton("Exchange");


    private final JPanel eastContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    public ButtonsPanel() {
        super(new BorderLayout());
        this.add(this.eastContainer, BorderLayout.EAST);
    }

    public void createStartButton(ActionListener listener){
        startButton.addActionListener(listener);
        eastContainer.add(startButton);
    }

    public void createPassButton(ActionListener listener){
        passButton.addActionListener(listener);
        eastContainer.add(passButton);

        passButton.setVisible(false);
    }

    public void createPlayCardsButton(ActionListener listener){
        playCardsButton.addActionListener(listener);
        eastContainer.add(playCardsButton);

        playCardsButton.setVisible(false);
    }

    public void createLeaveButton(ActionListener listener) {
        leaveButton.addActionListener(listener);
        this.add(leaveButton, BorderLayout.WEST);
    }

    public void createExchangeButton(ActionListener listener) {
        exchangeButton.addActionListener(listener);
        eastContainer.add(exchangeButton);
        exchangeButton.setVisible(false);
        updateButtonPanel();
    }
    public void showExchangeButton() {
        exchangeButton.setVisible(true);
        updateButtonPanel();
    }

    public void hideExchangeButton() {
        exchangeButton.setVisible(false);
        updateButtonPanel();
    }



    // should be done after adding or removing the button
    private void updateButtonPanel() {
        this.eastContainer.revalidate();
        this.eastContainer.repaint();
        this.revalidate();
        this.repaint();
    }

    public void hideButtons(){
        this.startButton.setVisible(false);
        this.passButton.setVisible(false);
        this.playCardsButton.setVisible(false);
        this.leaveButton.setVisible(true);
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
