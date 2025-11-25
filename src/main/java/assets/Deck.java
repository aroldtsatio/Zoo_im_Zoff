package assets;

import java.util.*;

public final class Deck {
    static final private Map<Integer, Card> definitions = new HashMap<>();
    static final private ArrayList<Card> cards = new ArrayList<>();

    static {
        definitions.put(0, new Card(0, "Maus", new ArrayList<>(List.of(1, 2, 3, 5, 6, 7))));
        definitions.put(1, new Card(0, "Igel", new ArrayList<>(List.of(3))));
        definitions.put(2, new Card(0, "Löwe", new ArrayList<>(List.of(4))));
        definitions.put(3, new Card(0, "Fuchs", new ArrayList<>(List.of(2, 4, 6, 7))));
        definitions.put(4, new Card(0, "Elefant", new ArrayList<>(List.of(0))));
        definitions.put(5, new Card(0, "Robbe", new ArrayList<>(List.of(7, 10))));
        definitions.put(6, new Card(0, "Krokodil", new ArrayList<>(List.of(4))));
        definitions.put(7, new Card(0, "Eisbär", new ArrayList<>(List.of(4, 10))));
        definitions.put(8, new Card(0, "Krill", new ArrayList<>(List.of(5, 6, 9, 10))));
        definitions.put(9, new Card(0, "Fisch", new ArrayList<>(List.of(5, 6, 7, 10))));
        definitions.put(10, new Card(0, "Wal", new ArrayList<>(List.of())));
        definitions.put(11, new Card(0, "Mücke", new ArrayList<>(List.of(0, 1, 8))));
        definitions.put(12, new Card(0, "Chamäleon", new ArrayList<>(List.of())));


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
        return splits;
    }
    public static Card getCard(int id){
        return definitions.get(id);
    }

    public static ArrayList<String> getCardsName(ArrayList<Integer> cardsId){
        ArrayList<String> names = new ArrayList<>();
        for(Integer i : cardsId){
            names.add(Deck.getCard(i).getName());
        }
        return names;
    }
}
