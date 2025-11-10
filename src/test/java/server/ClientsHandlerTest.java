
package server;

import java.io.IOException;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import client.Client;

public class ClientsHandlerTest {

    private int port;
    private Server server;
    private Thread serverThread;
    private Socket socket;
    private ClientsHandler clientsHanlder;

    private void sleepOneSecond(){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    public void startServerAndClientsHandler(){
        port = 1025;
        server = new Server(port);
        server.startServer();
        clientsHanlder = server.getClientsHandler();
    }

    @AfterEach
    public void stopServer(){
        System.out.println("stopping server");
        server.stopServer();
    }

    @Test
    public void connectOneClientTest(){
        new Client("localhost", port).connect();

        assertEquals(1, clientsHanlder.getClientCount());
    }

    @Test
    public void connectManyClientsTest(){
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();

        assertEquals(3, clientsHanlder.getClientCount());
    }

    @Test
    public void disconnectOneClientFromServerTest() {
        Client client1 = new Client("localhost", port);
        client1.connect();
        sleepOneSecond();
        client1.close();
        sleepOneSecond();
        assertEquals(0, clientsHanlder.getClientCount());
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
        assertEquals(0, clientsHanlder.getClientCount());
    }

    @Test
    public void connectOneClientTest(){
        new Client("localhost", port).connect();

        assertEquals(1, clientsHanlder.getClientCount());
    }

    @Test
    public void connectManyClientsTest(){
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();
        new Client("localhost", port).connect();

        assertEquals(3, clientsHanlder.getClientCount());
    }

    @Test
    public void disconnectOneClientFromServerTest() {
        Client client1 = new Client("localhost", port);
        client1.connect();
        sleepOneSecond();
        client1.close();
        sleepOneSecond();
        assertEquals(0, clientsHanlder.getClientCount());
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
        assertEquals(0, clientsHanlder.getClientCount());
    }

    @Test
    public void sendMessageToOneClientTest(){
        Client client1 = new Client("localhost", port);
        client1.connect();

        String msg = "MESSAGE_TO_SEND";
        clientsHanlder.sendMessage(msg, 1);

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
        clientsHanlder.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    }
}
