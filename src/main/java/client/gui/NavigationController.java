package client.gui;

import client.gui.screens.GameTableScreen;
import client.gui.screens.LobbyScreen;
import client.gui.screens.LoginScreen;
import client.gui.screens.RegisterScreen;

public interface NavigationController {
    void showScreen(ScreenID id);
    LoginScreen getLoginScreen();
    RegisterScreen getRegisterScreen();
    LobbyScreen getLobbyScreen();
    GameTableScreen getGameTableScreen();
}
