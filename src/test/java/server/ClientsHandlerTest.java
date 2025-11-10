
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
        serverThread = server.getServerThread();
        serverThread.start();   
        clientsHanlder = server.getClientsHandler();
    }

    @AfterEach
    public void stopServer(){
        System.out.println("stopping server");
        server.stop();
        serverThread.interrupt();

    }

    @Test
    public void sendMessageToOneClientTest(){
        Client client1 = new Client("localhost", port);

        assertTrue(client1.connect());

        String msg = "MESSAGE_TO_SEND";
        clientsHanlder.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
    }

    @Test
    public void sendMessageToManyClientsTest(){
        Client client1 = new Client("localhost", port);
        Client client2 = new Client("localhost", port);
        Client client3 = new Client("localhost", port);

        assertTrue(client1.connect());
        assertTrue(client2.connect());
        assertTrue(client3.connect());

        String msg = "MESSAGE_TO_BROADCAST";
        clientsHanlder.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    }

    @Test
    public void disconnectClientFromServerTest() {
        Client client1 = new Client("localhost", port);
        assertTrue(client1.connect());
        sleepOneSecond();
        client1.close();
    }
}
