package org.main;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;


public class CardDeck {
    private LinkedList<Card> deck = new LinkedList<Card>();
    private int index;


    public CardDeck(int index){
        this.index = index;

    }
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
     * @return
     */
    public synchronized Card pop() {
    while (deck.isEmpty()) {
        try {
            wait(); // wait until a card is pushed
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        }
        return deck.removeFirst();
    }
 
    public synchronized void push(Card card) {
    deck.addLast(card);
    notifyAll(); // wake up waiting threads
    }
    public void writeDeck(){
        String fileName = "deck" + this.index + "_output.txt";
        File outputDir = new File("game-data");
        File file = new File(outputDir, fileName);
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



