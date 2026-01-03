package client.gui;

public abstract class GameScreen {
    protected NavigationController controller;

    public GameScreen(NavigationController controller) {
        this.controller = controller;
    }
}
