package client;

import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

public final class ButtonsPanel extends JPanel{
    private final JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    private final JButton startButton = new JButton("Start");
    private final JButton passButton = new JButton("Pass");
    private final JButton playCardsButton = new JButton("Play Card(s)");

    public void createStartButton(ActionListener listener){
        startButton.addActionListener(listener);
        buttonsPanel.add(startButton);
    }

    public void createPassButton(ActionListener listener){
        passButton.addActionListener(listener);
        buttonsPanel.add(passButton);

        passButton.setVisible(false);
    }

    public void createPlayCardsButton(ActionListener listener){
        playCardsButton.addActionListener(listener);
        buttonsPanel.add(playCardsButton);

        playCardsButton.setVisible(false);
    }
    
    // should be done after adding or removing the button
    private void updateButtonPanel() {
        this.buttonsPanel.revalidate();
        this.buttonsPanel.repaint();
    }

    public void hideButtons(){
        this.startButton.setVisible(false);
        this.passButton.setVisible(false);
        this.playCardsButton.setVisible(false);
    }

    public void showPassButton(){
        this.passButton.setVisible(true);
    }

    public void showPlayCardsButton() {
        this.playCardsButton.setVisible(true);
    }

    public void hidePlayCardsButton(){
        this.playCardsButton.setVisible(false);
    }
}