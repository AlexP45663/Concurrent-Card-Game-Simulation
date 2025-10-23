import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.main.CardDeck;
import org.main.Card;
import org.main.Player;
import org.main.CardGame;

import java.util.Random;

public class TestCardGame {
    
    @Test 
    public void createGame() {
        CardGame game = new CardGame();
        game.gameBegin();

        //Assertions.assertEquals(car, deck.pop());
        
    }
   
}
