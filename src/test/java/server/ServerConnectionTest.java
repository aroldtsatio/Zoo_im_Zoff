
package server;

import java.io.IOException;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import client.Client;

@TestInstance(TestInstance.Lifecycle.PER_CLASS) // instead of typing `static` before almost everything
public class ServerConnectionTest {

    private int port;
    private Server server;
    private Thread serverThread;
    private Socket socket;
    private boolean serverIsRunning;
    private Client client;

    private void sleepOneSecond(){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeAll
    public void startServer() throws IOException{
        port = 1025;
        server = new Server(port);
        serverThread = server.getServerThread();
        serverThread.start();

        sleepOneSecond();

        try {
            socket = new Socket("localhost", port);
            serverIsRunning = true;
        } catch (IOException e) {
            System.out.print("Connection failed:" + e.getMessage());
            serverIsRunning = false;
        }
    }

    @AfterAll
    public void stopServer(){
        System.out.println("stopping server");
        server.stop();
        serverThread.interrupt();

    }

    @Test
    public void serverIsRunningTest(){
        assertTrue(serverIsRunning);
    }

    @Test
    public void connectOneClientToServerTest(){
        Client client1 = new Client("localhost", port);
        boolean isConnected = client1.connect();
        assertTrue(isConnected);
    }

    @Test
    public void connectManyClientsToServerTest(){
        Client client1 = new Client("localhost", port);
        Client client2 = new Client("localhost", port);
        Client client3 = new Client("localhost", port);

        assertTrue(client1.connect());
        assertTrue(client2.connect());
        assertTrue(client3.connect());

        String msg = "MESSAGE_TO_BROADCAST";
        server.broadcast(msg);
        sleepOneSecond();
        assertEquals(msg, client1.getLastReceivedMessage());
        assertEquals(msg, client2.getLastReceivedMessage());
        assertEquals(msg, client3.getLastReceivedMessage());
    }

    @Test
    public void disconnetClientFromServerTest() {
        Client client1 = new Client("localhost", port);
        assertTrue(client1.connect()); 
        sleepOneSecond();
        client1.close();
    }

}
