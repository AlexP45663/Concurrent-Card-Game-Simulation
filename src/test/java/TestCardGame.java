import org.main.CardDeck;
import org.main.Player;
import org.main.CardGame;
import org.main.Card;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;





import java.util.LinkedList;


public class TestCardGame {

    @Test
    public void testPackAsArray() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        CardGame game = new CardGame();


        String[] packnames = {"four", "five", "six", "seven", "eight", "nine", "ten"};//these are valid packs which we can test the method against
        int[] packNums = {4,5,6,7,8,9,10};

        //getting the private method
        Method packAsArray = CardGame.class.getDeclaredMethod("packAsArray", String.class, int.class);
        packAsArray.setAccessible(true);

        boolean wrong = false;

        //looping for each pack
        for (int i = 0; i < packnames.length; i++) {

            //invoking the packAsArray function for each pack
            Card[] cards = (Card[]) packAsArray.invoke(game, "packs/" + packnames[i] + ".txt", packNums[i]);

            //checking that the list being returned is of correct length
            if(cards.length != packNums[i] * 8) {
                wrong = true;
            }

        }
        Assertions.assertFalse(wrong);
    }

    @Test
    public void testDistributeCards() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {

        //getting access to the private methods and fields we need through reflection
        Method packAsArray = CardGame.class.getDeclaredMethod("packAsArray", String.class, int.class);
        packAsArray.setAccessible(true);

        Method distributeCards = CardGame.class.getDeclaredMethod("distributeCards", int.class, Card[].class, Player[].class, CardDeck[].class);
        distributeCards.setAccessible(true);

        Field handField = Player.class.getDeclaredField("hand");
        handField.setAccessible(true);
        Field DeckCardsField = CardDeck.class.getDeclaredField("deck");
        DeckCardsField.setAccessible(true);

        //setting up a card game, with 4 decks and 4 players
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

        //getting our array of all the cards in play
        Card[] allCards = (Card[]) packAsArray.invoke(game, "packs/four.txt", 4);

        //running the distribute cards method
        distributeCards.invoke(game, 4, allCards, players, decks);


        boolean playersDistributed = true;
        boolean decksDistributed = true;
        //checking that each player's hand has 4 cards
        for (int i = 0; i < players.length; i++) {
            int n = ((Card[]) handField.get(players[i])).length;
            if (n != 4){
                playersDistributed = false;
            }
        }
        //checking that each deck has 4 cards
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
