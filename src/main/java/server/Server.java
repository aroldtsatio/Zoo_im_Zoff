
package server;

import assets.Card;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

public class Server{

    private final ClientsHandler clientsHandler = new ClientsHandler();
    private int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    Thread thread;
    private ArrayList<Card> cardsToDraw = new ArrayList<>();

    public Server(int _port){
        this.port = _port;
    }

    public ClientsHandler getClientsHandler(){
        return clientsHandler;
    }

    public void start(){
        try{
            serverSocket = new ServerSocket(port);
        }catch(IOException e){
            e.printStackTrace();
        }
        running = true;
        System.out.println("Server started on port " + port);

        while (running) {
            try{
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket, clientsHandler)).start();
            }catch(SocketException e){
                if(running){ // die in piece
                    e.printStackTrace();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public void startServer(){
        this.thread = new Thread(() -> {
            start();
        });
        thread.start();
    }

    public void stopServer(){
        if (!running) {
            System.out.println("Server is already stopped.");
            return;
        }
        running = false;
        if (serverSocket != null){
            try{
                serverSocket.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        }
        System.out.println("Server stopped.");
    }

    public Thread getServerThread(){ // for testing purposes
        return new Thread(() -> {
            start();
        });
    }

    public void cardsToDrawInit() {
        ArrayList<Card> cards = new ArrayList<>();
        ArrayList<Integer> enemies = new ArrayList<>();

        //Maus(0)
        enemies.add(1);
        enemies.add(2);
        enemies.add(3);
        enemies.add(5);
        enemies.add(6);
        enemies.add(7);

        for(int i=0;i<5;i++) {
            cards.add(new Card(0,"Maus",enemies));
        }

        //Igel(1)
        enemies.clear();
        enemies.add(3);

        for(int i=0;i<5;i++) {
            cards.add(new Card(1,"Igel",enemies));
        }

        //Löwe (2)
        enemies.clear();
        enemies.add(4);

        for(int i=0;i<5;i++) {
            cards.add(new Card(2,"Löwe",enemies));
        }

        // Fuchs(3)
        enemies.clear();
        enemies.add(2);
        enemies.add(4);
        enemies.add(6);
        enemies.add(7);

        for(int i=0;i<5;i++) {
            cards.add(new Card(3,"Fuchs",enemies));
        }

        //Elefant (4)
        enemies.clear();
        enemies.add(0);

        for(int i=0;i<5;i++) {
            cards.add(new Card(4,"Elefant",enemies));
        }

        //Robbe (5)
        enemies.clear();
        enemies.add(7);
        enemies.add(10);

        for(int i=0;i<5;i++) {
            cards.add(new Card(5,"Robbe",enemies));
        }

        //Krokodil(6)
        enemies.clear();
        enemies.add(4);

        for(int i=0;i<5;i++) {
            cards.add(new Card(6,"Krokodil",enemies));
        }

        //Eisbär(7)
        enemies.clear();
        enemies.add(4);
        enemies.add(10);

        for(int i=0;i<5;i++) {
            cards.add(new Card(7,"Eisbär",enemies));
        }

        //Krill(8)
        enemies.clear();
        enemies.add(5);
        enemies.add(6);
        enemies.add(9);
        enemies.add(10);

        for(int i=0;i<5;i++) {
            cards.add(new Card(8,"Krill",enemies));
        }

        //Fisch (9)
        enemies.clear();
        enemies.add(6);
        enemies.add(10);
        enemies.add(7);
        enemies.add(10);

        for(int i=0;i<5;i++) {
            cards.add(new Card(9,"Fisch",enemies));
        }

        //Wal (10)
        enemies.clear();

        for(int i=0;i<5;i++) {
            cards.add(new Card(10,"Wal",enemies));
        }

        //Mücke (11)
        enemies.clear();
        enemies.add(0);
        enemies.add(1);
        enemies.add(8);

        for(int i=0;i<4;i++) {
            cards.add(new Card(11,"Mücke",enemies));
        }

        //Chamäleon(12)
        enemies.clear();

        for(int i=0;i<1;i++) {
            cards.add(new Card(12,"Chamäleon",enemies));
        }

        for(Card card:cards) {
            System.out.println("ID: " + card.getId() + ", Name: " +  card.getName());
        }

        this.cardsToDraw = cards;
    }

    public static void main(String[] args)
    {
        Server server = new Server(1234);
        server.startServer();
    }
}
