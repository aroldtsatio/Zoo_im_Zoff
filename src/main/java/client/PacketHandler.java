package client;

import client.gui.screens.GameTableScreen;
import client.gui.screens.LobbyScreen;
import client.gui.screens.LoginScreen;
import client.gui.screens.RegisterScreen;
import packets.client.connection.DisconnectPlayerPacket;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConfirmLoggingPacket;
import packets.server.connection.ConnectPlayerPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ingame.CardPlayedPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InitialHandPacket;
import packets.server.ingame.InvalidCardPacket;
import packets.server.ingame.StartedNewStackPacket;
import packets.server.ingame.TrickPacket;
import packets.server.ingame.TurnPassedPacket;
import packets.server.pregame.JoinedLobbyPacket;
import packets.server.pregame.ActiveLobbiesPacket;
import packets.server.pregame.InvalidLobbyPacket;
import packets.server.pregame.LobbyClosedPacket;
import packets.server.pregame.LobbyCreatedPacket;
import packets.server.pregame.PlayerJoinedLobbyPacket;
import packets.server.pregame.PlayerLeftLobbyPacket;
import packets.server.pregame.PlayersInLobbyPacket;
import shared.CardsOnTable;

import java.util.Map;

public class PacketHandler
{
    private LoginScreen login;
    private RegisterScreen register;
    private LobbyScreen lobby;
    private GameTableScreen gameTable;
    public String myTeam;
    public String partnerName;
    public Map<String, String> playerTeams;


    public void setLoginScreen(LoginScreen login){
        this.login = login;
    }

    public void setRegisterScreen(RegisterScreen register){
        this.register = register;
    }

    public void setLobbyScreen(LobbyScreen lobby){
        this.lobby = lobby;
    }

    public void setGameTableScreen(GameTableScreen gameTable){
        this.gameTable = gameTable;
    }

    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket conn)
        {
            System.out.println("A new player has joined your lobby:");
            System.out.println("\t" + conn.name + " with id: " + conn.id + " is now connected.");
        }
        else if(packet instanceof ConfirmConnectionPacket confirm)
        {
            System.out.println("connected successfully");
        }
        else if(packet instanceof DisconnectPlayerPacket disc)
        {
            // TODO: (@Fede) handle player disconnect in lobby
        }
        else if(packet instanceof ConnectionErrorPacket err){
            System.out.println(err.error);
            if (login != null) {
                login.displayError(err.error);
            }
            if (register != null) {
                register.displayError(err.error);
            }
        }
        else if (packet instanceof ConfirmLoggingPacket confirm) {
            gameTable.setPlayer(confirm.name);
            login.onConnect();
            register.onConnect();
            System.out.println("joined game successfully");
        }
        else if(packet instanceof ActiveLobbiesPacket lobbiesPacket){
            this.lobby.updateLobbies(lobbiesPacket.lobbies);
        }
        else if(packet instanceof LobbyCreatedPacket lobbyPacket) {
            this.lobby.onLobbyPacket();
            this.gameTable.onLobbyPacket(lobbyPacket.lobbyName);
        }
        else if(packet instanceof LobbyClosedPacket) {
            this.gameTable.onLobbyClosedPacket();
        }
        else if (packet instanceof JoinedLobbyPacket lobbyPacket) {
            this.lobby.onLobbyPacket();
            this.gameTable.onLobbyPacket(lobbyPacket.lobbyName);
        }
        else if (packet instanceof InvalidLobbyPacket) {
            System.out.println("invalid lobby");
            this.lobby.onInvalidLobbyPacket();
        }
        else if (packet instanceof PlayersInLobbyPacket playersPacket) {
            this.gameTable.setPlayersInLobby(playersPacket.playerNames, playersPacket.adminName);
        }
        else if(packet instanceof PlayerJoinedLobbyPacket playerJoinedLobbyPacket) {
            this.gameTable.onPlayerJoinedLobby(playerJoinedLobbyPacket.playerName);
        }
        else if(packet instanceof PlayerLeftLobbyPacket playerLeftLobbyPacket) {
            this.gameTable.onPlayerLeftLobby(playerLeftLobbyPacket.playerName);
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            gameTable.initCards(initialHandPacket.cards);

            if (initialHandPacket.myTeam != null) {
                gameTable.updateMyTeam(initialHandPacket.myTeam);
            }

            if (initialHandPacket.partnerName != null) {
                gameTable.updatePartner(initialHandPacket.partnerName);
            }

            if (initialHandPacket.playerTeams != null) {
                initialHandPacket.playerTeams.forEach((player, team) -> {
                    gameTable.updateOpponentTeam(player, team);
                });
            }


        }
        else if(packet instanceof CurrentPlayerPacket current){
            System.out.println("It's now " + current.name + "'s turn.");
            gameTable.setActivePlayer(current.name);
        }
        else if(packet instanceof InvalidCardPacket){
            gameTable.printInvalidMove();
            gameTable.setIsActive(true);
        }
        else if(packet instanceof CardPlayedPacket playPacket) {
            CardsOnTable cardsOnTable = new CardsOnTable();
            cardsOnTable.set(
                    playPacket.cardId,
                    playPacket.numCards,
                    playPacket.numChameleons,
                    playPacket.numMosquitos);
            gameTable.cardWasPlayed(cardsOnTable);
        }
        else if(packet instanceof TurnPassedPacket) {
            gameTable.turnWasPassed();
        }
        else if(packet instanceof TrickPacket trickPacket){
            int points = trickPacket.getPoints();
            System.out.println("CLIENT: TrickPacket received, points = " + points);
            if (gameTable != null) {
                gameTable.updatePointsInHeader(points);
                gameTable.updateTeamScores(trickPacket.teamScores);


            }
        }
        else if(packet instanceof StartedNewStackPacket){
            System.out.println("Started new stack");
            gameTable.removePlayedCards();
        }
        else if(packet instanceof String msg)
        {
            System.out.println("received: " + msg);
        }
        else
        {
            System.out.println("[ClientPacketHandler] Unknown packet type: " + packet.getClass());
        }
    }
}
