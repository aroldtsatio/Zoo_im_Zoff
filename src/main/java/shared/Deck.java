package shared;

import java.util.*;

public final class Deck {
    static final private Map<Integer, Card> definitions = new HashMap<>();
    static final private ArrayList<Card> cards = new ArrayList<>();

    public static final int MAUS = 0;
    public static final int IGEL = 1;
    public static final int LOEWE = 2;
    public static final int FUCHS = 3;
    public static final int ELEFANT = 4;
    public static final int ROBBE = 5;
    public static final int KROKODIL = 6;
    public static final int EISBAER = 7;
    public static final int KRILL = 8;
    public static final int FISCH = 9;
    public static final int WAL = 10;
    public static final int MUECKE = 11;
    public static final int CHAMAELEON = 12;

    static {
        definitions.put(0, new Card(0, "Maus", new ArrayList<>(List.of(1, 2, 3, 5, 6, 7))));
        definitions.put(1, new Card(1, "Igel", new ArrayList<>(List.of(3))));
        definitions.put(2, new Card(2, "Löwe", new ArrayList<>(List.of(4))));
        definitions.put(3, new Card(3, "Fuchs", new ArrayList<>(List.of(2, 4, 6, 7))));
        definitions.put(4, new Card(4, "Elefant", new ArrayList<>(List.of(0))));
        definitions.put(5, new Card(5, "Robbe", new ArrayList<>(List.of(7, 10))));
        definitions.put(6, new Card(6, "Krokodil", new ArrayList<>(List.of(4))));
        definitions.put(7, new Card(7, "Eisbär", new ArrayList<>(List.of(4, 10))));
        definitions.put(8, new Card(8, "Krill", new ArrayList<>(List.of(5, 6, 9, 10))));
        definitions.put(9, new Card(9, "Fisch", new ArrayList<>(List.of(5, 6, 7, 10))));
        definitions.put(10, new Card(10, "Wal", new ArrayList<>(List.of())));
        // WARNING: Mücke is hard coded in CardsOnTable.java
        definitions.put(11, new Card(11, "Mücke", new ArrayList<>(List.of(0, 1, 8))));
        // WARNING: Chamäleon is hard coded in CardsOnTable.java
        definitions.put(12, new Card(12, "Chamäleon", new ArrayList<>(List.of())));


        for (int i = 0; i <= 10; i++) {
            Card card = definitions.get(i);
            cards.add(card);
            cards.add(card);
            cards.add(card);
            cards.add(card);
            cards.add(card);
        }

        Card Muecke = definitions.get(11);
        cards.add(Muecke);
        cards.add(Muecke);
        cards.add(Muecke);
        cards.add(Muecke);

        cards.add(definitions.get(12));
    }

   public static ArrayList<ArrayList<Integer>> dealCards(int playersCount){
        ArrayList<Card> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled);

        // Create separate hands for each player
        ArrayList<ArrayList<Integer>> splits = new ArrayList<>();
        for (int i = 0; i < playersCount; i++) {
            splits.add(new ArrayList<>());
        }

        // Deal cards
        for (int i = 0; i < shuffled.size(); i++) {
            int playerIndex = i % playersCount;
            splits.get(playerIndex).add(shuffled.get(i).getId());
        }
        // sort them
        for (int i = 0; i < splits.size(); i++) {
            Collections.sort(splits.get(i));
        }
        return splits;
    }
    public static Card getCard(int id){
        return definitions.get(id);
    }

    public static ArrayList<Card> getCards(ArrayList<Integer> cardsId){
        ArrayList<Card> currCards = new ArrayList<>();
        for(int i : cardsId){
            currCards.add(Deck.getCard(i));
        }
        return currCards;
 
    }

    public static ArrayList<String> getCardsName(ArrayList<Integer> cardsId){
        ArrayList<String> names = new ArrayList<>();
        for(int i : cardsId){
            names.add(Deck.getCard(i).getName());
        }
        return names;
    }
}
