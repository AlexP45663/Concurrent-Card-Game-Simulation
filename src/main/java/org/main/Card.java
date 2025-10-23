package org.main;

public class Card extends Thread {
    private int denomination;

    public Card(int var1) {
        this.denomination = var1;
    }

    public int getDenom() {
        return this.denomination;
    }
}