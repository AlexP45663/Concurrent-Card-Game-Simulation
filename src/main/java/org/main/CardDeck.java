package org.main;

import java.util.LinkedList;
import java.io.File;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;



public class CardDeck {
    private LinkedList<Card> deck = new LinkedList<Card>();
    private int index;

    /**
     * function to create a new card deck
     * @param index the integer index of the card deck instance
     */
    public CardDeck(int index){
        this.index = index;

    }

    /**
     * function to get the card deck's index
     * @return
     */
    public int getIndex(){
        return this.index;
    }
    /**
     * Adds a card to the end of the deck LinkedList (for game initiation only)
     * @param card card to be added to the deck
     */
    public void populate(Card card){
        deck.addLast(card);
    }
    /**
     * Removes and returns a card from the front of the list
     * @return the Card object removed from the front of the deck linked list
     */
    public synchronized Card pop() {
        //checking if the deck linked list is empty
        while (deck.isEmpty()) {
            try {
                wait(); // wait until a card is pushed into the deck which causes an interrupt
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
            }
            //if (or when) the deck isn't empty, remove and return the first card in the deck linked list
            return deck.removeFirst();
        }

    /**
     * adds a card to the end of the deck linked list (for gameplay)
      * @param card the card to be added to the end of the linked list
     */
    public synchronized void push(Card card) {
        deck.addLast(card); //addding card to the end of the linked list
        notifyAll(); // interrupt all waiting threads to alert them that a card has been added
    }

    /**
     * function to write the contents of the deck to an output file at the end of the game
     */
    public void writeDeck(){
        //creating the output file
        String fileName = "deck" + this.index + "_output.txt";
        File outputDir = new File("game-data");
        File file = new File(outputDir, fileName);
        //writing the contents of the deck to the output file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file,false))) {
            writer.write("deck " + this.index + " final contents:");
            for (int i = 0; i < this.deck.size(); i++) {
                writer.write(" " + this.deck.get(i).getDenom());
            }
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}



