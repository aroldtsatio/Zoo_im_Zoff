package shared;

public class GameRules {

    public static final String TEAM_RED = "RED";
    public static final String TEAM_YELLOW = "YELLOW";
    public static final String TEAM_BLUE = "PURPLE";
    public static final String SOLO = "SOLO";

    public static boolean canPlayCard(CardsOnTable cardsOnTable, CardsOnTable cardsToPlay){
        if (cardsToPlay.isEmpty()) return false;
        if (cardsToPlay.getCardId() == Deck.ELEFANT && cardsToPlay.getTotalCards() < cardsToPlay.getNumMosquitos() * 2){
             // playing elefant(s) with not enough mosquitos
            return false;
        }
        if (cardsToPlay.getCardId() != Deck.ELEFANT && cardsToPlay.getNumMosquitos() != 0) {
            // playing mosquitos as elephants with no elephants
            return  false;
        }
        if (cardsOnTable.isEmpty()){
            return cardsToPlay.getCardId() != Deck.CHAMAELEON; // starting to play with a chameleon alone
        }

        boolean canBeatWithStrongerCards = cardsOnTable.isAnEnemey(cardsToPlay.getCard().getId())
                && cardsOnTable.getTotalCards() == cardsToPlay.getTotalCards();

        boolean canBeatWithSameCards = cardsOnTable.getCardId() == cardsToPlay.getCardId()
                && cardsOnTable.getTotalCards() + 1 == cardsToPlay.getTotalCards();

        return canBeatWithStrongerCards  || canBeatWithSameCards;
    }

    public static boolean canPassTurn(CardsOnTable cards){
        return !cards.isEmpty();
    }
}
