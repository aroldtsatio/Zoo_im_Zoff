package client;

import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

public final class ButtonsPanel extends JPanel{
    private final JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    private final JButton startButton = new JButton("Start");
    private final JButton passButton = new JButton("Pass");
    private final JButton playButton = new JButton("Play Card(s)");

    public void createStartButton(ActionListener listener){
        startButton.addActionListener(listener);
        buttonsPanel.add(startButton);
    }

    public void createPassButton(ActionListener listener){
        startButton.addActionListener(listener);
        buttonsPanel.add(passButton);
    }

    public void createPlayButton(ActionListener listener){
        startButton.addActionListener(listener);
        buttonsPanel.add(playButton);
    }
}
