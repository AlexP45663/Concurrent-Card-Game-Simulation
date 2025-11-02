import org.main.CardDeck;
import org.main.Card;
import org.main.Player;

import java.util.LinkedList;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;


public class TestPlayer {


    @Test
    public void testHasWon() throws Exception {

        //testing if a player with a winning hand will return true
        Player player = new Player(1, null, null, null, null);
        Card[] winningHand = {
                new Card(5),
                new Card(5),
                new Card(5),
                new Card(5)
        };
        player.setHand(winningHand);

        //reflection to use the private hasWon method
        Method hasWonMethod = Player.class.getDeclaredMethod("hasWon");
        hasWonMethod.setAccessible(true);

        Assertions.assertTrue((boolean) hasWonMethod.invoke(player));

        //testing if the method returns false if the hand is not a winning hand
        Card[] nonWinningHand = {
                new Card(3),
                new Card(5),
                new Card(5),
                new Card(5)
        };
        player.setHand(nonWinningHand);

        Assertions.assertFalse((boolean) hasWonMethod.invoke(player));
    }

    @Test
    public void testDoesntChooseIndexDenomInChooseCard() throws Exception {
        Player player = new Player(2, null, null, null, null);

        //setting the player's hand to only have one card with a different denomination from player's index
        Card[] hand = {
                new Card(2),
                new Card(2),
                new Card(2),
                new Card(4)
        };
        player.setHand(hand);

        //reflectively getting rhe chooseCard method
        Method chooseCardMethod = Player.class.getDeclaredMethod("chooseCard");
        chooseCardMethod.setAccessible(true);

        //running the method 20 times and checking that it never picks a card with the player's index as its denomination
        for (int i = 0; i < 20; i++) {
            int chosenIndex = (int) chooseCardMethod.invoke(player);
            int chosenDenom = hand[chosenIndex].getDenom();
            Assertions.assertNotEquals(2, chosenDenom);
        }
    }


    @Test
    public void testDrawAndDiscard() throws Exception {
        //creating empty left and right decks for our player
        CardDeck lDeck = new CardDeck(2);
        CardDeck rDeck = new CardDeck(3);

        //adding a single card with the denomination 4 to the left deck
        lDeck.populate(new Card(4));

        Player player = new Player(2, lDeck, rDeck, null, null);
        //setting the player's hand so that only one card is eligible to be discarded
        Card[] hand = {
                new Card(2),
                new Card(2),
                new Card(2),
                new Card(3),
        };
        player.setHand(hand);

        //getting the draw and discard method using reflection
        Method drawAndDiscardMethod = Player.class.getDeclaredMethod("drawAndDiscard");
        drawAndDiscardMethod.setAccessible(true);
        //running the method on our player instance
        drawAndDiscardMethod.invoke(player);

        //getting access to the player private hand field, which holds the player's cards as an array
        Field handField = Player.class.getDeclaredField("hand");
        handField.setAccessible(true);
        //getting access to the Card deck private deck field, which holds a linked list containing the cards
        Field DeckCardsField = CardDeck.class.getDeclaredField("deck");
        DeckCardsField.setAccessible(true);


        Card[] playerHand = (Card[]) handField.get(player);//getting the player instance's card array
        LinkedList<Card> lDeckCards = (LinkedList<Card>) DeckCardsField.get(lDeck); //getting the left decks card linked list
        LinkedList<Card> rDeckCards = (LinkedList<Card>) DeckCardsField.get(rDeck); //getting the right deck's card linked list

        boolean hasNewCard = false;
        boolean doesntHaveOldCard = true;
        boolean lDeckEmpty = false;
        boolean rDeckHasDiscardedCard = true;

        //looping through the player's hand array
        for(int i = 0; i < 4; i++){
            //checking that the single card that used to be in the left deck is in the array
            if (playerHand[i].getDenom() == 4){
                hasNewCard = true;
            };
            //checking that the card that should have been discarded is no longer in the array
            if (playerHand[i].getDenom() == 3){
                doesntHaveOldCard = false;
            }
        }
        //checks that the left deck is now empty (as we should have removed the single card that was in it before)
        if (lDeckCards.size() == 0){
            lDeckEmpty = true;
        }
        //checks that the right deck is no longer empty, and contains the card that we should have discarded
        if ((rDeckCards.get(0).getDenom() != 3) && (rDeckCards.size() != 0)){
            rDeckHasDiscardedCard = false;
        }

        Assertions.assertTrue(hasNewCard);
        Assertions.assertTrue(lDeckEmpty);
        Assertions.assertTrue(rDeckHasDiscardedCard);
        Assertions.assertTrue(doesntHaveOldCard);




    }

}
