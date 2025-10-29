package org.main;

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



}



