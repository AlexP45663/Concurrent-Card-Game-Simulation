

import org.junit.jupiter.api.Assertions;
import org.main.Card;
import org.junit.jupiter.api.Test;
import java.util.Random;


public class TestCard {
    @Test
    public void TestGetDenom(){
        Random rand = new Random();
        int randint = rand.nextInt(10);
        Card card = new Card(randint);
        Assertions.assertEquals(randint, card.getDenom(), 0.0004);

    }
}
