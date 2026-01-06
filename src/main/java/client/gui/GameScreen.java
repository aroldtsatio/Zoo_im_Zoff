package client.gui;

import javax.swing.JPanel;

public abstract class GameScreen extends JPanel{
    protected NavigationController controller;

    public GameScreen(NavigationController controller) {
        this.controller = controller;
    }
}
