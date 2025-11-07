
package server;

import java.io.IOException;
import java.net.Socket;

import static org.junit.Assert.assertTrue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS) // instead of typing `static` before almost everything
public class ServerConnectionTest {

    private int port;
    private Server server;
    private Thread serverThread;
    private Socket socket;
    private boolean serverIsRunning;
    private Client client;

    @BeforeAll
    public void startServer() throws IOException{
        port = 1025;
        server = new Server(port);
        serverThread = new Thread(() -> { try { server.start(); } catch (IOException e) { e.printStackTrace(); } });
        serverThread.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try {
            socket = new Socket("localhost", port);
            serverIsRunning = true;
        } catch (IOException e) {
            System.out.print("Connection failed:" + e.getMessage());
            serverIsRunning = false;
        }
    }

    @Test
    public void serverIsRunningTest(){
        assertTrue(serverIsRunning);
    }

    @AfterAll
    public void stopServer(){
        try{
            server.stop();
            serverThread.interrupt();
            System.out.println(" Server stopped.");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}

