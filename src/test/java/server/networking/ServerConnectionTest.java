package server.networking;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import client.Client;
import client.ClientConfig;
import server.ServerManager;

public class ServerConnectionTest {

    private int port;
    private Server server;

    private void sleepOneSecond(){
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    public void startServer(){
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
        sleepOneSecond();
    }

    @Test
    public void connectOneClientToServerTest(){
        Client client1 = new Client(new ClientConfig(new String[] {"-l"}));
        boolean isConnected = client1.connect();
        assertTrue(isConnected);
        client1.close();
    }

    @Test
    public void connectManyClientsToServerTest(){
        Client client1 = new Client(new ClientConfig(new String[] {"-l"}));
        Client client2 = new Client(new ClientConfig(new String[] {"-l"}));
        Client client3 = new Client(new ClientConfig(new String[] {"-l"}));

        assertTrue(client1.connect());
        assertTrue(client2.connect());
        assertTrue(client3.connect());

        client1.close();
        client2.close();
        client3.close();
    }
}
