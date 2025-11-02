package org.main;

public class Card {
    private int denomination;

    /**
     * function to create a new card object
     * @param denomination the integer denomination of the new card
     */
    public Card(int denomination) {
        this.denomination = denomination;
    }

    /**
     * function to get the card's integer denomination
     * @return the card's integer denomination
     */
    public int getDenom() {
        return this.denomination;
    }
}