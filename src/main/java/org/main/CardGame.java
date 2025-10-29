package org.main;
import java.io.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class CardGame extends Thread{
    final private AtomicBoolean won = new AtomicBoolean(false);
    private int numberOfPlayers;
    private String packLocation;

    public CardGame(int numberOfPlayers, String packLocation){
        this.numberOfPlayers = numberOfPlayers;
        this.packLocation = packLocation;

    }
    public CardGame(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter location of pack to load: ");
        String packString = scanner.nextLine();
        System.out.println("Please enter the number of players: ");
        int n = scanner.nextInt();
        scanner.close();
        
        this.numberOfPlayers = n;
        this.packLocation = packString;
    }
    /**
     * Distributes the cards at the start of the game
     * @param n number of players
     * @param cards array of all the cards in the cards set
     * @param players array of players
     * @param decks array of decks
     */
    public void distributeCards(int n, Card[] cards ,Player[] players, CardDeck[] decks){
        Card[][] hands = new Card[n][4];
        int cardIndex = 0;

        for(int i =0; i< 4;i++){
            for (int j = 9; j < n; j++){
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

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("packs/" + fileName)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: packs/" + fileName);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                for (int i = 0; i < cardsCount; i++) {
                    cards[i] = new Card(Integer.parseInt(br.readLine().trim()));
                }
            }
        }

        return cards;
    }



    public String getFile(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter location of pack to load: ");
        String packString = scanner.nextLine();
        scanner.close();
        return packString;
    }
    public int getNumberOfPlayers(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter the number of players: ");
        int n = scanner.nextInt();
        scanner.close();
        return n;
    }
     
    public void gameBegin(){
        
        int n = this.numberOfPlayers;
        Card[] allCards = new Card[n*8];

        try {
            //checkPack here
            allCards = packAsArray(this.packLocation, n);

        } catch (Exception e) {
            System.out.println(e.getMessage() + e.getStackTrace());
        }
        CardDeck[] decks = new CardDeck[n];
        Player[] players = new Player[n];
        for(int i = 0; i < n; i++){
            decks[i] = new CardDeck(i+1);
        }
        for (int i = 0; i < n; i++){
            players[i] = new Player(i+1, decks[i], (i+1 == n) ? decks[0] : decks[i+1], won);
        }
        distributeCards(n, allCards, players, decks);
        for(int i = 0; i<n ; i++){
            players[i].run();
        }
            
        







    }
        
    public static void main(String[] args) {
        CardGame currGame = new CardGame();

    }


    //public void checkPack(String fileName, int n){
    //try(FileReader input = new FileReader(fileName)){}
    //}

}
