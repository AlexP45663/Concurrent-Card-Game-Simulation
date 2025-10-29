package org.main;

import java.io.File;
import java.util.LinkedList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;


public class Player extends Thread{

    private int index;
    private  AtomicBoolean gameWon;
    private Card[] hand = new Card[4];
    private CardDeck leftDeck;
    private CardDeck rightDeck;
    private AtomicInteger whoWon;




    public Player(int index,CardDeck leftDeck, CardDeck rightDeck, AtomicBoolean gameWon, AtomicInteger whoWon){
        this.index = index;
        this.leftDeck=leftDeck;
        this.rightDeck=rightDeck;
        this.gameWon = gameWon;
        this.whoWon = whoWon;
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
            writer.write("player " + this.index + " initial hand:");
            for (int i = 0; i < this.hand.length; i++) {
                writer.write(" " + this.hand[i].getDenom());
            }
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if( hasWon()){
            if(gameWon.compareAndSet(false,true)){
                whoWon.set(this.index);
                System.out.println("Player " + this.index + " won!");
            }
        }
        while(gameWon.get() != true){
            drawAndDiscard();
            if (hasWon()){
                if (gameWon.compareAndSet(false, true)){
                    whoWon.set(this.index);
                    System.out.println("Player " + this.index + " won!");
                }
            }
        }
        writeWinnerAnnouncement();



    }
    private void writeWinnerAnnouncement() {
        String fileName = "player" + this.index + "_output.txt";
        File file = new File("game-data", fileName);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (whoWon.get() == this.index) {
                writer.write("player " + this.index + " wins");
            }
            else {
                writer.write("player " + whoWon.get() + " has informed player " + this.index + " that player " + whoWon.get() + " has won");
            }
            writer.newLine();
            writer.write("player " + this.index + " exits");
            writer.newLine();
            writer.write("player " + this.index + " final hand: ");
            for (int i = 0; i < this.hand.length; i++) {
                writer.write(" " + this.hand[i].getDenom());
            }
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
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

