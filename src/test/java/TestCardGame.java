import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.Card;
import org.main.CardDeck;
import org.main.Player;
import org.main.CardGame;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import java.lang.reflect.Method;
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


   
}
