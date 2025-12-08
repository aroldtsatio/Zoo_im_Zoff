package shared;

public class CardsOnTable {
    private Card card;
    private int numCards;

    public CardsOnTable(){
        this.numCards = 0;
    }

    public void set(CardsOnTable cardsOnTable){
        this.card = cardsOnTable.getCard();
        this.numCards = cardsOnTable.getNumCards();
    } 

    public void set(Card card, int numCards){
        this.card = card;
        this.numCards = numCards;
    }

    public Card getCard(){
        return this.card;
    }

    public int getNumCards(){
        return this.numCards;
    }

    public boolean isEmpty(){
        return this.numCards == 0;
    }

    public void clear(){
        this.numCards = 0;
    }

    public boolean isAnEnemey(int cardId){
        return card.getEnemies().contains(cardId);
    }

    @Override
    public String toString(){
        return "CardsOnTable{card: " + card.getName() + ", number of cards: " + numCards + "}";
    }
}
