
package server.networking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import client.Client;
import server.ServerManager;

public class MultipleClientsTest {

    private String host;
    private int    port;
    private Server server;

    private void sleepOneSecond(){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    public void startServer(){
        host = "localhost";
        port = 1234;
        server = new Server(port);

        server.startServer();
        sleepOneSecond();
    }

    @AfterEach
    public void stopServer(){
        System.out.println("stopping server");
        server.stopServer();
        ServerManager.reset();
    }

    @Test
    public void connectManyClientsTest(){
        new Client(host, port).connect();
        new Client(host, port).connect();
        new Client(host, port).connect();

        sleepOneSecond();
        assertEquals(3, ServerManager.getClientCount());
    }

    @Test
    public void disconnectManyClientsFromServerTest() {
        Client client1 = new Client(host, port);
        Client client2 = new Client(host, port);
        Client client3 = new Client(host, port);
        client1.connect();
        client2.connect();
        client3.connect();
        sleepOneSecond();
        client1.close();
        client2.close();
        client3.close();
        sleepOneSecond();
        assertEquals(0, ServerManager.getClientCount());
    }

    @Test
    public void sendMessageToManyClientsTest(){
        Client client1 = new Client(host, port);
        Client client2 = new Client(host, port);
        Client client3 = new Client(host, port);

        client1.connect();
        client2.connect();
        client3.connect();

        String msg = "MESSAGE_TO_BROADCAST";
        ServerManager.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    }
}
