package org.main;

import java.io.File;
import java.util.LinkedList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;



public class Player extends Thread{

    private int index;
    private  AtomicBoolean gameWon;
    private Card[] hand = new Card[4];
    private CardDeck leftDeck;
    private CardDeck rightDeck;




    public Player(int index,CardDeck leftDeck, CardDeck rightDeck, AtomicBoolean gameWon){
        this.index = index;
        this.leftDeck=leftDeck;
        this.rightDeck=rightDeck;
        this.gameWon = gameWon;
    }
    public void setHand(Card[] hand){
        this.hand = hand;
    }
    /**
     * Checks if the players has won (if all the cards in their hand are equal)
     * @return boolean, returns True if player won False otherwise
     */
    private boolean hasWon(){
        boolean win = true;
        int card1 = hand[0].getDenom();
        for(int i = 1; i<=3; i++){
            if(card1 != hand[i].getDenom()){
                win = false;
            }
        }
        return win;
    }

    @Override
    public void run(){
        String fileName = "player" + this.index + "_output.txt";
        File outputDir = new File("game-data");
        File file = new File(outputDir, fileName);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file,false))) {
            writer.write("player " + this.index + " initial hand");
            for (int i = 0; i < this.hand.length; i++) {
                writer.write(" " + this.hand[i].getDenom());
            }
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if( hasWon()){
            gameWon.set(true);
        }
        while(gameWon.get() != true){
            drawAndDiscard();
            if (hasWon()){
                gameWon.set(true);
            }

        }


    }
    /**
     * Chooses a random card for the player to discard (not including the cards where the denomination is equal to the players index)
     * @return index of the card to be discarded in the players hand array
     */
    private int chooseCard() {
        LinkedList<Integer> chooseFrom = new LinkedList<Integer>();
        for(int i =0;i<4;i++){
            if(this.hand[i].getDenom() != this.index){
                chooseFrom.add(i);
            }
        }
        Random r = new Random();
        int randomindex = r.nextInt(chooseFrom.size());
        return chooseFrom.get(randomindex);
    }
    private void WriteHandToFile(int newCard, int oldCard){
    String fileName = "player" + this.index + "_output.txt";
    File outputDir = new File("game-data");

    File file = new File(outputDir, fileName);
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) { // ← added 'true' here
        writer.append("player " + this.index + " draws " + newCard + " from deck " + this.leftDeck.getIndex());
        writer.newLine();
        writer.append("player " + this.index + " discards " + oldCard + " to deck " + this.rightDeck.getIndex());
        writer.newLine();
        writer.append("player " + this.index + " current hand is");
        for (int i = 0; i < this.hand.length; i++) {
            writer.append(" " + this.hand[i].getDenom());
        }
        writer.newLine();

//
    } catch (IOException e) {
        e.printStackTrace();
    }
}

    private void drawAndDiscard() {
    Card newCard;
    Card oldCard;
 
    CardDeck firstLock = this.leftDeck.getIndex() < this.rightDeck.getIndex() ? this.leftDeck : this.rightDeck;
    CardDeck secondLock = (firstLock == this.leftDeck) ? this.rightDeck : this.leftDeck;
 
    synchronized (firstLock) {
        synchronized (secondLock) {
            int cardIndex = chooseCard();
            oldCard = this.hand[cardIndex];
            this.rightDeck.push(oldCard);
            newCard = this.leftDeck.pop();
            this.hand[cardIndex] = newCard;
        }
    }
 
    WriteHandToFile(newCard.getDenom(), oldCard.getDenom());
    }

}

