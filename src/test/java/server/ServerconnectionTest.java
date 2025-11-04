
package server;
import zoff_im_zoo.src.main.java.server.Server;
import java.io.IOException;
import java.net.Socket;


public class ServerconnectionTest {
    public static void main(String[] args) {
        int port = 1025;
        Server server = new Server(port);

        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        serverThread.start();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try {
            Socket socket = new Socket("localhost", port);
            System.out.println("Client connected to server on port" + port);
            socket.close();

        } catch (IOException e) {
            System.out.print("Connection failed:" + e.getMessage());
        }
        try {
            server.stop();
            System.out.println(" Server stopped.");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}

