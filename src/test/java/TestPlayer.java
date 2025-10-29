import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.CardDeck;
import org.main.Card;
import org.main.Player;

import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.Random;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

public class TestPlayer {
    Player p1;


    @Test
    public void testHasWon() throws Exception {
        Player player = new Player(1, null, null, null);
        Card[] winningHand = {
                new Card(5),
                new Card(5),
                new Card(5),
                new Card(5)
        };
        player.setHand(winningHand);


        Method hasWonMethod = Player.class.getDeclaredMethod("hasWon");
        hasWonMethod.setAccessible(true);

        Assertions.assertTrue((boolean) hasWonMethod.invoke(player));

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
        Player player = new Player(2, null, null, null);
        Card[] hand = {
                new Card(2),
                new Card(2),
                new Card(2),
                new Card(4)
        };
        player.setHand(hand);


        Method chooseCardMethod = Player.class.getDeclaredMethod("chooseCard");
        chooseCardMethod.setAccessible(true);

        for (int i = 0; i < 20; i++) {
            int chosenIndex = (int) chooseCardMethod.invoke(player);
            int chosenDenom = hand[chosenIndex].getDenom();
            Assertions.assertNotEquals(2, chosenDenom);
        }
    }

    @Test
    public void testChooseCardRandomness() throws Exception {
        Player player = new Player(3, null, null, null);
        Card[] hand = {
                new Card(1),
                new Card(2),
                new Card(3),
                new Card(4)
        };
        player.setHand(hand);

        boolean[] chosen = {false, false, false, false};


        Method chooseCardMethod = Player.class.getDeclaredMethod("chooseCard");
        chooseCardMethod.setAccessible(true);

        for (int i = 0; i < 100; i++) {
            int chosenIndex = (int) chooseCardMethod.invoke(player);
            chosen[chosenIndex] = true;
        }

        for (int i = 0; i < 4; i++) {
            if (i != 2) { // index 2 has denom equal to player index so should never be chosen
                Assertions.assertTrue(chosen[i]);
            }
        }
    }

    @Test
    public void testDrawAndDiscard() throws Exception {
        CardDeck lDeck = new CardDeck(2);
        CardDeck rDeck = new CardDeck(3);
        lDeck.populate(new Card(4));

        Player player = new Player(2, lDeck, rDeck, null);
        Card[] hand = {
                new Card(2),
                new Card(2),
                new Card(2),
                new Card(3),
        };
        player.setHand(hand);

        Method drawAndDiscardMethod = Player.class.getDeclaredMethod("drawAndDiscard");
        drawAndDiscardMethod.setAccessible(true);
        drawAndDiscardMethod.invoke(player);

        Field handField = Player.class.getDeclaredField("hand");
        handField.setAccessible(true);
        Field DeckCardsField = CardDeck.class.getDeclaredField("deck");
        DeckCardsField.setAccessible(true);

        Card[] scoreValue = (Card[]) handField.get(player);
        LinkedList<Card> lDeckCards = (LinkedList<Card>) DeckCardsField.get(lDeck);
        LinkedList<Card> rDeckCards = (LinkedList<Card>) DeckCardsField.get(rDeck);
        boolean hasNewCard = false;
        boolean doesntHaveOldCard = true;
        boolean lDeckEmpty = false;
        boolean rDeckHasDiscardedCard = true;
        for(int i = 0; i < 4; i++){
            if (scoreValue[i].getDenom() == 4){
                hasNewCard = true;
            };
            if (scoreValue[i].getDenom() == 3){
                doesntHaveOldCard = false;
            }
        }
        if (lDeckCards.size() == 0){
            lDeckEmpty = true;
        }
        if ((rDeckCards.get(0).getDenom() != 3) && (rDeckCards.size() != 0)){
            rDeckHasDiscardedCard = false;
        }

        Assertions.assertTrue(hasNewCard);
        Assertions.assertTrue(lDeckEmpty);
        Assertions.assertTrue(rDeckHasDiscardedCard);
        Assertions.assertTrue(doesntHaveOldCard);




    }

}
