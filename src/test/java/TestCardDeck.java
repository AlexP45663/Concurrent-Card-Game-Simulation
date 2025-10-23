import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.CardDeck;
import org.main.Card;

import java.util.Random;

public class TestCardDeck {

    @Test 
    public void testPopulatewithPop() {
        CardDeck deck = new CardDeck(1);
        // test populate 
            // test card 
            Card card1 = new Card(1);
            Card card2 = new Card(2);
        deck.populate(card1);

        Assertions.assertEquals(card1, deck.pop());
        
    }
    @Test 
    public void testPushwithPop() {
        CardDeck deck = new CardDeck(1);
        // test populate 
            // test card 
            Card card1 = new Card(1);
            Card card2 = new Card(2);
        deck.push(card1);

        Assertions.assertEquals(card1, deck.pop());
        
    }
   
}
