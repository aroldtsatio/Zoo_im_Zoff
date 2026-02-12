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
import packets.server.ingame.*;
import packets.server.pregame.JoinedLobbyPacket;
import packets.server.pregame.ActiveLobbiesPacket;
import packets.server.pregame.InvalidLobbyPacket;
import packets.server.pregame.LobbyClosedPacket;
import packets.server.pregame.LobbyCreatedPacket;
import packets.server.pregame.PlayerJoinedLobbyPacket;
import packets.server.pregame.PlayerLeftLobbyPacket;
import packets.server.pregame.PlayersInLobbyPacket;
import shared.CardsOnTable;

import javax.swing.*;
import java.util.Map;

public class PacketHandler
{
    private LoginScreen login;
    private RegisterScreen register;
    private LobbyScreen lobby;
    private GameTableScreen gameTable;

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

    public void receivePacket(Object packet) {
        SwingUtilities.invokeLater(() -> handlePacket(packet));
    }
    private void handlePacket(Object packet) {
        if(packet instanceof ConnectPlayerPacket conn)
        {
            System.out.println("A new player has joined your lobby:");
            System.out.println("\t" + conn.name + " with id: " + conn.id + " is now connected.");
        }
        else if(packet instanceof ConfirmConnectionPacket)
        {
            System.out.println("connected successfully");
        }
        else if(packet instanceof DisconnectPlayerPacket)
        {
            // TODO: (@Fede) handle player disconnect in lobby
        }
        else if (packet instanceof TeamInfoPacket t) {
            if (gameTable != null) {
                gameTable.updateMyTeam(t.myTeam);
                gameTable.updatePartner(t.partnerName);

                t.playerTeams.forEach((player, team) -> {
                    gameTable.updateOpponentTeam(player, team);
                });
            }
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
        }
        else if (packet instanceof StartExchangePacket p) {
            if (gameTable !=null) {
                gameTable.onStartExchange(p.partnerName, p.amISender);
            }
        }
        else if (packet instanceof UpdateHandPacket p) {
            if (gameTable != null) {
                gameTable.onUpdateHand(p.cards);
            }
        }
        else if (packet instanceof GameMessagePacket msg) {
            if (gameTable != null) {
                gameTable.onGameMessage(msg.message, msg.isError);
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
        else if (packet instanceof TrickPacket trickPacket) {
            System.out.println("CLIENT: Trick finished. Winner = " + trickPacket.winnerName);
            trickPacket.scores.forEach((n, p) -> System.out.println(n + " => " + p));

            if (gameTable != null) {
                gameTable.updateAllPoints(trickPacket.scores);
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
