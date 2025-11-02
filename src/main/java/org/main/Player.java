package org.main;

import java.util.LinkedList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.io.File;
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


    //function to create a new player instance
    public Player(int index,CardDeck leftDeck, CardDeck rightDeck, AtomicBoolean gameWon, AtomicInteger whoWon){
        this.index = index;
        this.leftDeck=leftDeck;
        this.rightDeck=rightDeck;
        this.gameWon = gameWon;
        this.whoWon = whoWon;
    }

    /**
     * function to set a player's hand
     * @param hand array of type card, to be set as the player's hand
     */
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
        for(int i = 1; i<=3; i++){ //looping through the last 3 cards in the hand
            if(card1 != hand[i].getDenom()){
                win = false;//comparing each card to the first card, if any of them are different the player hasn't won
            }
        }
        return win;
    }

    /**
     * main method for player thread
     */
    @Override
    public void run(){

        writeInitialHand(); //writing player's initial hand to their ouptut file

        if( hasWon()){  //checking if the player won off of their initial hand
            //checking the atomic boolean gameWon (to see if someone won already) and setting it to true otherwise to alrt
            //other threads
            if(gameWon.compareAndSet(false,true)){
                whoWon.set(this.index); //setting whoWon to the winning player's index
                System.out.println("Player " + this.index + " won!"); //printing out a message to the terminal
            }
        }
        while(gameWon.get() != true){
            drawAndDiscard(); //player move
            if (hasWon()){ //checking if the player has won and setting gameWon and whoWon for it
                if (gameWon.compareAndSet(false, true)){
                    whoWon.set(this.index);
                    System.out.println("Player " + this.index + " won!");
                }
            }
        }
        writeWinnerAnnouncement(); //writing the winning announcement to the player's output file



    }

    /**
     * function to write the player's initial hand to file
     */
    private void writeInitialHand(){
        //creating the player's output file (and game-data directory if needed)
        String fileName = "player" + this.index + "_output.txt";
        File outputDir = new File(System.getProperty("user.dir"), "game-data");
        if (!outputDir.exists()) {
            outputDir.mkdirs(); // ensure the folder exists before writing
        }

        File file = new File(outputDir, fileName);

        //writing the player's initial hand to their output file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file,false))) {
            writer.write("player " + this.index + " initial hand:");
            for (int i = 0; i < this.hand.length; i++) {
                writer.write(" " + this.hand[i].getDenom());
            }
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * function to write the winning announcement to player's output file
     */
    private void writeWinnerAnnouncement() {
        //getting the player's output file
        String fileName = "player" + this.index + "_output.txt";
        File file = new File("game-data", fileName);

        //appending the output file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            //message in the case where this instance of player won
            if (whoWon.get() == this.index) {
                writer.write("player " + this.index + " wins");
            }
            //message in the case where another player won
            else {
                writer.write("player " + whoWon.get() + " has informed player " + this.index + " that player " + whoWon.get() + " has won");
            }

            //exit message
            writer.newLine();
            writer.write("player " + this.index + " exits");
            writer.newLine();
            //writing final hand to the file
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
        //creating a link list for cards in the hand that are eligible to be discarded (arent the same denomination as player's index)
        LinkedList<Integer> chooseFrom = new LinkedList<Integer>();
        //looping through the hand and adding all cards that arent the player's index to chooseFrom linked list
        for(int i =0;i<4;i++){
            if(this.hand[i].getDenom() != this.index){
                chooseFrom.add(i);
            }
        }
        //selecting a random card from chooseFrom linked list to discard
        Random r = new Random();
        int randomindex = r.nextInt(chooseFrom.size());
        return chooseFrom.get(randomindex);
    }

    /**
     * function to write the actions taken by the player during their last move, and their hand after the move
     * @param newCard the new card that the player picks up
     * @param oldCard the old card the player discarded
     */
    private void WriteHandToFile(int newCard, int oldCard){
        //getting the output file name
        String fileName = "player" + this.index + "_output.txt";
        File outputDir = new File("game-data");
        File file = new File(outputDir, fileName);

        //appending the file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            //writing the card the player drew
            writer.append("player " + this.index + " draws " + newCard + " from deck " + this.leftDeck.getIndex());
            writer.newLine();
            //writing the card the player discarded
            writer.append("player " + this.index + " discards " + oldCard + " to deck " + this.rightDeck.getIndex());
            writer.newLine();
            //writing the current hand
            writer.append("player " + this.index +  " current hand is");
            for (int i = 0; i < this.hand.length; i++) {
                writer.append(" " + this.hand[i].getDenom());
            }
            writer.newLine();

//
    } catch (IOException e) {
        e.printStackTrace();
    }
}

    /**
     * Player's move function, atomically picking up the first card in their left deck and discarding a card to their left deck
     */
    private void drawAndDiscard() {
    Card newCard;
    Card oldCard;

    //choosing which deck to lock first to prevent deadlock issues (smaller index deck aleways gets locked first)
    CardDeck firstLock = this.rightDeck;
    CardDeck secondLock = this.leftDeck;
    if(this.leftDeck.getIndex() < this.rightDeck.getIndex()){
        firstLock = this.leftDeck;
        secondLock = this.rightDeck;
    }

    //locking across both decks to ensure the action is atomic
    synchronized (firstLock) {
        synchronized (secondLock) {
            int cardIndex = chooseCard(); //choosing the index of the card to discard
            oldCard = this.hand[cardIndex]; //setting oldCard as the card at that index
            this.rightDeck.push(oldCard); // adding the oldCard to the end of the right deck
            newCard = this.leftDeck.pop(); //setting the new card to the first card drawn from the left deck
            this.hand[cardIndex] = newCard; //setting the card at the index to the new card
        }
    }
 
    WriteHandToFile(newCard.getDenom(), oldCard.getDenom()); //writing the move to file
    }

}

