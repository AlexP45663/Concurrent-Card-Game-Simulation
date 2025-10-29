package org.main;
import java.io.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CardGame extends Thread{
    final private AtomicBoolean won = new AtomicBoolean(false);
    final private AtomicInteger whoWon = new AtomicInteger(0);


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
        Card[][] hands = new Card[n][4];
        int cardIndex = 0;

        for(int i =0; i< 4;i++){
            for (int j = 0; j < n; j++){
                hands[j][i] = cards[cardIndex++];
            }

        }
        for(int i = 0; i < n; i ++){
            players[i].setHand(hands[i]);
        }
        for(int i =n*4; i<n*8;i++){
            decks[i%n].populate(cards[i]);
        }
    }

    private Card[] packAsArray(String fileName, int playerCount) throws IOException {
        int cardsCount = playerCount * 8;
        Card[] cards = new Card[cardsCount];

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + fileName);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                for (int i = 0; i < cardsCount; i++) {
                    cards[i] = new Card(Integer.parseInt(br.readLine().trim()));
                }
            }
        }

        return cards;
    }





    private String getPackLocation(int n){
        Scanner scanner = new Scanner(System.in);
        boolean validPack = false;
        String fileName = "";
        System.out.println("Please enter location of pack to load: ");
        while(!validPack){
            fileName = scanner.nextLine();
            try {
                if (checkPack(fileName, n)) {
                    validPack = true;
                    return fileName;//returns if lines is correct amount
                } else {
                    System.out.println("Invalid pack file. Please ensure it has " + (n * 8) + " lines. Try again: ");
                }//file exists but wrong amount of line
            } catch (IOException e) {
                System.out.println("Error reading pack file: " + e.getMessage() + ". Please try again: ");//file does not exist
            }
        }
        scanner.close();
        return fileName;
    }

    private boolean checkPack(String fileName, int n) throws IOException {
        int expectedLines = n * 8;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + fileName);//error if file not found
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                int lineCount = 0;// counts lines 
                while (br.readLine() != null) {
                    lineCount++;
                }
                return lineCount == expectedLines;//returns true if correct amount of lines
            }
        }
    }

    private int getNumberOfPlayers(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter the number of players: ");
        int n = scanner.nextInt();
        scanner.nextLine();
        return n;
    }
     
    public void gameBegin(){
        
        int n = getNumberOfPlayers();
        Card[] allCards = new Card[n*8];
        String packString = getPackLocation(n);
        try {
            //checkPack here
            allCards = packAsArray(packString, n);

        } catch (Exception e) {
            System.out.println(e.getMessage() + e.getStackTrace());
        }
        CardDeck[] decks = new CardDeck[n];
        Player[] players = new Player[n];
        for(int i = 0; i < n; i++){
            decks[i] = new CardDeck(i+1);
        }
        for (int i = 0; i < n; i++){
            players[i] = new Player(i+1, decks[i], (i+1 == n) ? decks[0] : decks[i+1], won,whoWon);
        }
        distributeCards(n, allCards, players, decks);
        for(int i = 0; i<n ; i++){
            players[i].start();
        }
        while(!won.get()){
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }       
        for(int i = 0; i<n ; i++){
            decks[i].writeDeck();
        }

        
        







    }
        
    public static void main(String[] args) {
        CardGame currGame = new CardGame();
        currGame.gameBegin();
    }


    //public void checkPack(String fileName, int n){
    //try(FileReader input = new FileReader(fileName)){}
    //}

}
