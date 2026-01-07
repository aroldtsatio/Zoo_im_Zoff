package server.handle;

import packets.client.connection.LoginRequestPacket;
import server.ServerManager;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;
import packets.client.connection.RegisterRequestPacket;
import server.database.DatabaseManager;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectionErrorPacket;

import packets.client.connection.RequestConnectionPacket;


public class UserConnectionHandler {

    private ServerPlayer player;

    public UserConnectionHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if (connectionPacket instanceof LoginRequestPacket loginPacket) {
            String username = loginPacket.username;
            String password = loginPacket.password;

            System.out.println("Login attempt for user:"+username);

            //Passwort checken in Datenbank
            boolean authorized = DatabaseManager.checkLogin(username, password);

            if(authorized){
                System.out.println("Login successful for user:"+username);
                player.loginWithName(username);
                ServerManager.addPlayer(username, player);

                ServerManager.gameSession.addPlayer(player);
                player.joinGame(ServerManager.gameSession);

                ServerManager.send(player.getClientId(), new ConfirmConnectionPacket(player.getClientId()));
            } else {
                System.out.println("Login failed for user:"+username);
                ServerManager.send(player.getClientId(), new ConnectionErrorPacket("Invalid username orpassword."));
            }
        }
        else if(connectionPacket instanceof RequestConnectionPacket requestConnectionPacket){
            String playerName = requestConnectionPacket.name;

            System.out.println("Client " +  playerName + " with id " + player.getClientId() + " joined the game."); 

            player.loginWithName(playerName);
            ServerManager.addPlayer(playerName, player);

            // temp
            ServerManager.gameSession.addPlayer(player);
            player.joinGame(ServerManager.gameSession);

            ServerManager.send(player.getClientId(), new ConfirmConnectionPacket(player.getClientId())); //hinzugefügt damit bestätigung an Cleint geschickt wird
        }
        else if(connectionPacket instanceof RegisterRequestPacket registerPacket){
            String username = registerPacket.username;
            String password = registerPacket.password;

            System.out.println("Processing registration for: " + username); //mehr oder weniger nur debug

            boolean success = DatabaseManager.registerUser(username, password);

            if(success) {
                System.out.println("Registration successful for: " + username);
                player.loginWithName(username);
                ServerManager.addPlayer(username, player);
                ServerManager.gameSession.addPlayer(player);
                player.joinGame(ServerManager.gameSession);

                ServerManager.send(player.getClientId(), new ConfirmConnectionPacket(player.getClientId()));
            } else {
                System.out.println("Registration failed for: " + username + " (Username might exist)");
                //Fehler an Client senden
                ServerManager.send(player.getClientId(), new ConnectionErrorPacket("Username already taken or database error."));
            }
        }


    }
}
