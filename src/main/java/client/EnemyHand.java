package client;

public class EnemyHand {
    private String name;
    private int cardsCount;

    public EnemyHand(String name){
        this.name = name;
    }

    public void setCardsCount(int cardsCount) {
        this.cardsCount = cardsCount;
    }

    public int getCardsCount() {
        return cardsCount;
    }

    public void removeCard() {
       cardsCount--;
    }
}
