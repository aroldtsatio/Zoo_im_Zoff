package server.networking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import client.Client;
import client.ClientConfig;
import server.ServerManager;

public class MultipleClientsTest {

    private static String host;
    private static int    port;
    private static Server server;

    private static void sleepOneSecond(){
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeAll
    public static void startServer(){
        host = "localhost";
        port = 1234;
        server = new Server(port);
        server.startServer();
    }

    @AfterAll
    public static void stopServer(){
        System.out.println("stopping server");
        server.stopServer();
        ServerManager.reset();
    }

    @Test
    public void connectAndSendMessageToManyClientsTest(){
        Client client1 = new Client(new ClientConfig(new String[] {"-l"}));
        Client client2 = new Client(new ClientConfig(new String[] {"-l"}));
        Client client3 = new Client(new ClientConfig(new String[] {"-l"}));

        client1.connect();
        client2.connect();
        client3.connect();
        sleepOneSecond();

        String msg = "MESSAGE_TO_BROADCAST";
        ServerManager.broadcast(msg);
        sleepOneSecond();

        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    
        client1.close();
        client2.close();
        client3.close();
    }
}
