package server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import assets.Card;

public class Deck {
    private ArrayList<Card> cards;

    public Deck(){
        cardsInit();
    }

    private void cardsInit() {
        this.cards = new ArrayList<>();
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

        this.cards = cards;
    }

   public ArrayList<ArrayList<Card>> dealCards(int playersCount){
        ArrayList<Card> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled);

        // Create separate hands for each player
        ArrayList<ArrayList<Card>> splits = new ArrayList<>();
        for (int i = 0; i < playersCount; i++) {
            splits.add(new ArrayList<>());
        }

        // Deal cards
        for (int i = 0; i < shuffled.size(); i++) {
            int playerIndex = i % playersCount;
            splits.get(playerIndex).add(shuffled.get(i));
        }
        return splits;
    }
}
