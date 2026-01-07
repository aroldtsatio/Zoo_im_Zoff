package client.gui.screens;

import javax.swing.JPanel;

import client.gui.NavigationController;

public abstract class GameScreen extends JPanel{
    protected NavigationController controller;

    public GameScreen(NavigationController controller) {
        this.controller = controller;
    }
}
