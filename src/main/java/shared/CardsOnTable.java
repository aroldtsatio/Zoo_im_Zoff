package shared;

import java.util.ArrayList;

public class CardsOnTable{

    private int cardId = -1;
    private int numCards;
    private int numChameleons;
    private int numMosquitos;

    public CardsOnTable(){
        this.numCards = 0;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public void set(CardsOnTable cardsOnTable){
        this.cardId = cardsOnTable.getCardId();
        this.numCards = cardsOnTable.getNumCards();
        this.numChameleons = cardsOnTable.getNumChameleons();
        this.numMosquitos = cardsOnTable.getNumMosquitos();
    } 

    // WARNING: deprecated
    public void set(Card card, int numCards){
        this.cardId = card.getId();
        this.numCards = numCards;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public void set(int cardId, int numCards, int numChameleons, int numMosquitos){
        this.cardId = cardId;
        this.numCards = numCards;
        this.numChameleons = numChameleons;
        this.numMosquitos = numMosquitos;
    }

    public Card getCard(){
        return Deck.getCard(this.cardId);
    }

    public ArrayList<Card> getCards(){
        ArrayList<Card> cards = new ArrayList<>();
        for (int i = 0; i < numCards; i++) {
            cards.add(Deck.getCard(this.cardId));
        }

        for (int i = 0; i < numChameleons; i++) {
            cards.add(Deck.getCard(Deck.CHAMAELEON));
        }

        for (int i = 0; i < numMosquitos; i++) {
            cards.add(Deck.getCard(Deck.MUECKE));
        }

        return cards;
    }

    // WARNING: deprecated 
    public void setCard(Card card){
        this.cardId = card.getId();
        this.numCards = 1;
    }

    public int getCardId(){
        return this.cardId;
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
        this.cardId = -1;
        this.numCards = 0;
        this.numChameleons = 0;
        this.numMosquitos = 0;
    }

    public boolean isAnEnemey(int cardId){
        return Deck.getCard(this.cardId).getEnemies().contains(cardId);
    }

    @Override
    public String toString(){
        if (isEmpty())
            return "leer";
        return "CardsOnTable{card: " + Deck.getCard(this.cardId).getName() +
                ", number of cards: " + this.numCards +
                ", with: " + this.numChameleons + "  Chameleons and " +
                this.numMosquitos + " Mosquitos.}";
    }
}
