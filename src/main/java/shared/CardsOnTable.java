package shared;

import java.util.ArrayList;

public class CardsOnTable {
    private final Card Chameleon = Deck.getCard(12);
    private final Card Mosquito = Deck.getCard(11);

    private Card card;
    private int numCards;
    private int numChameleons;
    private int numMosquitos;

    public CardsOnTable(){
        this.numCards = 0;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public void set(CardsOnTable cardsOnTable){
        this.card = cardsOnTable.getCard();
        this.numCards = cardsOnTable.getNumCards();
        this.numChameleons = cardsOnTable.getNumChameleons();
        this.numMosquitos = cardsOnTable.getNumMosquitos();
    } 

    // WARNING: deprecated
    public void set(Card card, int numCards){
        this.card = card;
        this.numCards = numCards;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public void set(Card card, int numCards, int numChameleons, int numMosquitos){
        this.card = card;
        this.numCards = numCards;
        this.numChameleons = numChameleons;
        this.numMosquitos = numMosquitos;
    }

    public Card getCard(){
        return this.card;
    }

    public ArrayList<Card> getCards(){
        ArrayList<Card> cards = new ArrayList<>();
        for (int i = 0; i < numCards; i++) {
            cards.add(this.card);
        }

        for (int i = 0; i < numChameleons; i++) {
            cards.add(this.Chameleon);
        }

        for (int i = 0; i < numMosquitos; i++) {
            cards.add(this.Mosquito);
        }

        return cards;
    }

    // WARNING: deprecated 
    public void setCard(Card card){
        this.card = card;
        this.numCards = 1;
    }

    public int getCardId(){
        return this.card.getId();
    }

    public int getTotalCards(){
        return this.numCards + this.numChameleons + this.numMosquitos;
    }

    public int getNumCards(){
        return this.numCards;
    }

    public int getNumChameleons(){
        return this.numChameleons;
    }

    public void addChameleon(){
        this.numChameleons = 1;
    }

    public void removeChameleon(){
        this.numChameleons = 0;
    }

    public int getNumMosquitos(){
        return this.numMosquitos;
    }

    public void addMosquito(){
        this.numMosquitos += 1;
    }

    public void removeMosquito(){
        this.numMosquitos -= 1;
    }

    public void increment(){
        this.numCards++;
    }

    public void decrement(){
        this.numCards--;
    }

    public boolean isEmpty(){
        return this.numCards == 0;
    }

    public void clear(){
        this.numCards = 0;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public boolean isAnEnemey(int cardId){
        return card.getEnemies().contains(cardId);
    }

    @Override
    public String toString(){
        if (isEmpty())
            return "leer";
        return "CardsOnTable{card: " + card.getName() +
                ", number of cards: " + this.numCards +
                ", with: " + this.numChameleons + "  Chameleons and " +
                this.numMosquitos + " Mosquitos.}";
    }
}
