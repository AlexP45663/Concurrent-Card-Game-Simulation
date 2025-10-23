import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.CardDeck;
import org.main.Card;
import org.main.Player;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Random;

public class TestPlayer {
    
    @Test 
    public void testHasWon() {
        Player player = new Player(1, null, null, null);
        Card[] winningHand = {
            new Card(5),
            new Card(5),
            new Card(5),
            new Card(5)
        };
        player.setHand(winningHand);
        Assertions.assertTrue(player.hasWon());
        Card[] nonWinningHand = {
            new Card(3),
            new Card(5),
            new Card(5),
            new Card(5)
        };
        player.setHand(nonWinningHand);
        Assertions.assertFalse(player.hasWon());

        
    }
    @Test
    public void testDoesntChooseIndexDenomInChooseCard(){
        Player player = new Player(2, null, null, null);
        Card[] hand = {
            new Card(2),
            new Card(2),
            new Card(2),
            new Card(4)
        };
        player.setHand(hand);
        for(int i = 0; i < 20; i++){
            int chosenDenom = hand[player.chooseCard()].getDenom();
            Assertions.assertNotEquals(2, chosenDenom);
        }


    }
    public void testChooseCardRandomness(){
        Player player = new Player(3, null, null, null);
        Card[] hand = {
            new Card(1),
            new Card(2),
            new Card(3),
            new Card(4)
        };
        player.setHand(hand);
        boolean[] chosen = {false, false, false, false};
        for(int i = 0; i < 100; i++){
            int chosenIndex = player.chooseCard();
            chosen[chosenIndex] = true;
        }
        for(int i =0; i<4; i++){
            if(i != 2){ //index 2 has denom equal to player index so should never be chosen
                Assertions.assertTrue(chosen[i]);
            }
        }
    }
    
   
}
