
package server.networking;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import client.Client;
import server.networking.Server;

public class ClientsHandlerTest {

    private String host;
    private int    port;
    private Server server;
    private ClientsHandler clientsHandler;

    private void sleepOneSecond(){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    public void startServerAndClientsHandler(){
        host = "localhost";
        port = 1234;
        server = new Server(port);
        clientsHandler = server.getClientsHandler();

        server.startServer();
        sleepOneSecond();
    }

    @AfterEach
    public void stopServer(){
        System.out.println("stopping server");
        server.stopServer();
    }

    @Test
    public void connectOneClientTest(){
        new Client("localhost", port).connect();

        sleepOneSecond();
        assertEquals(1, clientsHandler.getClientCount());
    }

    @Test
    public void connectManyClientsTest(){
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();

        sleepOneSecond();
        assertEquals(3, clientsHandler.getClientCount());
    }

    @Test
    public void disconnectOneClientFromServerTest() {
        Client client1 = new Client("localhost", port);
        client1.connect();
        sleepOneSecond();
        client1.close();
        sleepOneSecond();
        assertEquals(0, clientsHandler.getClientCount());
    }

    @Test
    public void disconnectManyClientsFromServerTest() {
        Client client1 = new Client("localhost", port);
        Client client2 = new Client("localhost", port);
        Client client3 = new Client("localhost", port);
        client1.connect();
        client2.connect();
        client3.connect();
        sleepOneSecond();
        client1.close();
        client2.close();
        client3.close();
        sleepOneSecond();
        assertEquals(0, clientsHandler.getClientCount());
    }

    @Test
    public void sendMessageToOneClientTest(){
        Client client1 = new Client("localhost", port);
        client1.connect();

        String msg = "MESSAGE_TO_SEND";
        clientsHandler.sendMessage(msg, 1);

        assertTrue(client1.connect());

        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
    }

    @Test
    public void sendMessageToManyClientsTest(){
        Client client1 = new Client("localhost", port);
        Client client2 = new Client("localhost", port);
        Client client3 = new Client("localhost", port);

        client1.connect();
        client2.connect();
        client3.connect();

        String msg = "MESSAGE_TO_BROADCAST";
        clientsHandler.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    }
}
