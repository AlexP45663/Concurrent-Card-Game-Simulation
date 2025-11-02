package org.main;

import java.io.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CardGame extends Thread{
    final private AtomicBoolean won = new AtomicBoolean(false); //atomic boolean to keep track of whether the game has been won or not across all threads
    final private AtomicInteger whoWon = new AtomicInteger(0); //atomic integer to store the winning Player's index across all threads


    /**
     * function to create a new CardGame instance
     */
    public CardGame(){
    }

    /**
     * Distributes the cards at the start of the game
     * @param n number of players
     * @param cards array of all the cards in the cards set
     * @param players array of players
     * @param decks array of decks
     */
    private void distributeCards(int n, Card[] cards ,Player[] players, CardDeck[] decks){
        //creating a 2d list of outer lenght n and inner length 4 to store the hands of each player
        Card[][] hands = new Card[n][4];
        //index to keep track of which card we are on when distributing them
        int cardIndex = 0;

        //looping through the first 4n cards and distributing one by one to subsequent hands
        for(int i =0; i< 4;i++){
            for (int j = 0; j < n; j++){
                hands[j][i] = cards[cardIndex++];
            }

        }
        //setting each player's hand
        for(int i = 0; i < n; i ++){
            players[i].setHand(hands[i]);
        }
        //distributing the remaining 4n cards across the decks subsequently
        for(int i =n*4; i<n*8;i++){
            decks[i%n].populate(cards[i]);
        }
    }

    /**
     * function to convert a text document containing card denominations to an array of Card[]
     * @param fileName the path of the text document
     * @param playerCount the number of players
     * @return a deck of type card with all the cards represented in the text document
     * @throws IOException if the file isnt found
     */
    private Card[] packAsArray(String fileName, int playerCount) throws IOException {
        int cardsCount = playerCount * 8; //the number of cards should be 8 times the number of players
        Card[] cards = new Card[cardsCount];

        //getting the text file
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + fileName);
            }
            //reading each line of the text file and creating a new card with the line's integer as the cards denomination
            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                for (int i = 0; i < cardsCount; i++) {
                    cards[i] = new Card(Integer.parseInt(br.readLine().trim()));
                }
            }
        }

        return cards;
    }


    /**
     * function to request the location of a valid pack text file from the user
     * @param n the number of players
     * @return the path to a valid pack.txt file
     */
    private String getPackLocation(int n){
        Scanner scanner = new Scanner(System.in);
        boolean validPack = false;
        String fileName = "";

        System.out.println("Please enter location of pack to load: ");

        //keeps prompting the user for another pack location if the previous one is invalid
        while(!validPack){
            //getting the location of the file from the user
            fileName = scanner.nextLine();
            try {
                //check if the pack is valid for the number of player's in the game
                if (checkPack(fileName, n)) {
                    validPack = true;
                    return fileName;//returns if lines is correct amount
                } else {
                    //in case the file exists but the number of lines is incorrect
                    System.out.println("Invalid pack file. Please ensure it has " + (n * 8) + " lines. please enter another pack location: :  ");
                }
            } catch (IOException e) {
                //in the case where the file cannot be found
                System.out.println("Error reading pack file: " + e.getMessage() + ". Please enter another pack location: ");//file does not exist
            }
        }
        scanner.close();
        return fileName;
    }

    /**
     * a function to check if a txt file is a valid pack (has 8n lines, with one integer per line)
     * @param fileName the path of the file to check
     * @param n the number of players
     * @return true if the pack is valid, false otherwise
     * @throws IOException if the file cannot be accessed
     */
    private boolean checkPack(String fileName, int n) throws IOException {
        int expectedLines = n * 8;

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            // Check if file can be accessed
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + fileName);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                //a counter to count the number of lines in the file
                int lineCount = 0;
                String line;

                while ((line = br.readLine()) != null) {
                    //get the current line trimmed of all white space
                    line = line.trim();

                    // checking if each line only contains integers
                    if (!line.matches("^-?\\d+$")) {
                        return false; // if any of the lines contain anything else
                    }

                    lineCount++;
                }

                //if all lines are formatted proerly, we check if the number of lines is the expected ammount
                //(n*8) and return true if it is
                return lineCount == expectedLines;
            }
        }
    }

    /**
     * a function to get the number of players as an input from the user
     * @return the integer number the user types in
     */
    private int getNumberOfPlayers(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter the number of players: ");
        int n = scanner.nextInt();
        scanner.nextLine();
        return n;
    }

    /**
     * main function for CardGame
     */
    public void gameBegin(){

        //getting the number of players and the pack location from the user
        int n = getNumberOfPlayers();
        String packString = getPackLocation(n);

        //creates the allCard deck of all the cards in play, read from the file given by the user
        Card[] allCards = new Card[n*8];
        try {

            allCards = packAsArray(packString, n);

        } catch (Exception e) {
            System.out.println(e.getMessage() + e.getStackTrace());
        }

        CardDeck[] decks = new CardDeck[n];
        Player[] players = new Player[n];
        //creating n CardDecks
        for(int i = 0; i < n; i++){
            decks[i] = new CardDeck(i+1);
        }
        //creating n players
        for (int i = 0; i < n; i++){
            //the player's left deck is always the deck with the same index as the player
            //the player's right deck is the deck with the player's index + 1, unless the player's index is the last
            //index in which case the player's right deck is the deck with the index 0
            players[i] = new Player(i+1, decks[i], (i+1 == n) ? decks[0] : decks[i+1], won,whoWon);
        }
        //distribute the cards across all the players and decks
        distributeCards(n, allCards, players, decks);
        //starting all the player threads
        for(int i = 0; i<n ; i++){
            players[i].start();
        }
        //checking whether someone has won every 50 milliseconds until someone has
        while(!won.get()){
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        //writing the final contents of each deck to output files after the game has been won
        for(int i = 0; i<n ; i++){
            decks[i].writeDeck();
        }

        
        







    }
        
    public static void main(String[] args) {
        CardGame currGame = new CardGame();
        currGame.gameBegin();
    }




}
