package client;

public class EnemyHand {
    private int cardsCount;

    public EnemyHand(int cardsCount){
        this.cardsCount = cardsCount;
    }

    public int getCardsCount() {
        return cardsCount;
    }

    public void removeCard() {
       cardsCount--;
    }
}
