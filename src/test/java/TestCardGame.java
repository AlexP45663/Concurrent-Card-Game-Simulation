import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.Card;
import org.main.CardDeck;
import org.main.Player;
import org.main.CardGame;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.Random;

public class TestCardGame {

    @Test
    public void testPackAsArray() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        CardGame game = new CardGame();
        String[] packnames = {"four", "five", "six", "seven", "eight", "nine", "ten"};
        int[] packNums = {4,5,6,7,8,9,10};

        Method packAsArray = CardGame.class.getDeclaredMethod("packAsArray", String.class, int.class);
        packAsArray.setAccessible(true);
        boolean wrong = false;

        for (int i = 0; i < packnames.length; i++) {

            Card[] cards = (Card[]) packAsArray.invoke(game, "packs/" + packnames[i] + ".txt", packNums[i]);
            if(cards.length != packNums[i] * 8) {
                wrong = true;
            }

        }
        Assertions.assertFalse(wrong);
    }

    @Test
    public void testDistributeCards() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {

        Method packAsArray = CardGame.class.getDeclaredMethod("packAsArray", String.class, int.class);
        packAsArray.setAccessible(true);

        Method distributeCards = CardGame.class.getDeclaredMethod("distributeCards", int.class, Card[].class, Player[].class, CardDeck[].class);
        distributeCards.setAccessible(true);

        Field handField = Player.class.getDeclaredField("hand");
        handField.setAccessible(true);
        Field DeckCardsField = CardDeck.class.getDeclaredField("deck");
        DeckCardsField.setAccessible(true);


        CardGame game = new CardGame();
        CardDeck[] decks = {
                new CardDeck(1),
                new CardDeck(2),
                new CardDeck(3),
                new CardDeck(4)
        };
        Player[] players = {
                new Player(1, null, null,null, null),
                new Player(2, null, null,null, null),
                new Player(3, null, null,null, null),
                new Player(4, null, null,null, null),
        };
        Card[] allCards = (Card[]) packAsArray.invoke(game, "packs/four.txt", 4);

        distributeCards.invoke(game, 4, allCards, players, decks);
        boolean playersDistributed = true;
        boolean decksDistributed = true;
        for (int i = 0; i < players.length; i++) {
            int n = ((Card[]) handField.get(players[i])).length;
            if (n != 4){
                playersDistributed = false;
            }
        }
        for (int i = 0; i < decks.length; i++) {
            int n = ((LinkedList<Card>) DeckCardsField.get(decks[i])).size();
            if (n != 4){
                decksDistributed = false;
            }
        }
        Assertions.assertTrue(playersDistributed);
        Assertions.assertTrue(decksDistributed);

    }


   
}
