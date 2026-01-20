package server.handle;

import packets.client.connection.LoginRequestPacket;
import server.ServerManager;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;
import packets.client.connection.RegisterRequestPacket;
import server.database.DatabaseManager;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConfirmLoggingPacket;
import packets.server.connection.ConnectionErrorPacket;

import packets.client.connection.RequestConnectionPacket;


public class UserConnectionHandler {

    private ServerPlayer player;

    public UserConnectionHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if (connectionPacket instanceof RequestConnectionPacket) {
            System.out.println("Client with id " + player.getClientId() + " connected.");

            ServerManager.send(player.getClientId(), new ConfirmConnectionPacket()); //hinzugefügt damit bestätigung an Cleint geschickt wird
        } 
        else if (connectionPacket instanceof LoginRequestPacket loginPacket) {
            String username = loginPacket.username;
            String password = loginPacket.password;

            System.out.println("Login attempt for user:"+username);

            //Passwort checken in Datenbank
            boolean authorized = DatabaseManager.checkLogin(username, password);

            if(authorized){
                System.out.println("Login successful for user:"+username);
                player.loginWithName(username);
                ServerManager.addPlayer(username, player);
            } else {
                System.out.println("Login failed for user: " + username);
                ServerManager.send(player.getClientId(), new ConnectionErrorPacket("Wrong username or password."));
            }
        }
        else if(connectionPacket instanceof RegisterRequestPacket registerPacket){
            String username = registerPacket.username;
            String password = registerPacket.password;

            if (username.length() < 3 || username.length() > 16 || password.length()  < 4) {
                ServerManager.send(player.getClientId(), new ConnectionErrorPacket("Wrong username or password."));
                return;
            }

            System.out.println("Processing registration for: " + username); //mehr oder weniger nur debug

            boolean success = DatabaseManager.registerUser(username, password);

            if(success) {
                System.out.println("Registration successful for: " + username);
                player.loginWithName(username);
                ServerManager.addPlayer(username, player);
            } else {
                System.out.println("Registration failed for: " + username + " (Username might exist)");
                //Fehler an Client senden
                ServerManager.send(player.getClientId(), new ConnectionErrorPacket("An error occurred during registration. Please check your details and try again."));
            }
        }


    }
}
