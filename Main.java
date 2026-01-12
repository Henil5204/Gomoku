
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Gomoku!");
        System.out.println("Select game mode:");
        System.out.println("1. Player vs AI");
        System.out.println("2. Player vs Player");
        System.out.print("Enter your choice (1 or 2): ");

        int mode = scanner.nextInt();
        scanner.nextLine();

        Game game = null;
        int boardSize = 9;

        if (mode == 1) {
            System.out.print("Enter your name: ");
            String playerName = scanner.nextLine();
            char playerSymbol;
            do {
                System.out.print("Choose your symbol ('B' for Black, 'W' for White): ");
                playerSymbol = scanner.nextLine().toUpperCase().charAt(0);
            } while (playerSymbol != 'B' && playerSymbol != 'W');

            char aiSymbol = (playerSymbol == 'B') ? 'W' : 'B';
            System.out.println("AI will play as " + aiSymbol);

            game = new Game(boardSize, playerName, playerSymbol);
            System.out.println("Player vs AI game created.");

        } else if (mode == 2) {
            System.out.print("Enter Player 1's name: ");
            String player1Name = scanner.nextLine();
            char player1Symbol = ' '; // Initialize player1Symbol
            do {
                System.out.print(player1Name + ", choose your symbol ('B' for Black, 'W' for White): ");
                player1Symbol = scanner.nextLine().toUpperCase().charAt(0);
            } while (player1Symbol != 'B' && player1Symbol != 'W');

            System.out.print("Enter Player 2's name: ");
            String player2Name = scanner.nextLine();
            char player2Symbol = (player1Symbol == 'B') ? 'W' : 'B';
            System.out.println(player2Name + " will play as " + player2Symbol);

            game = new Game(boardSize, player1Name, player1Symbol, player2Name, player2Symbol);
        } else {
            System.out.println("Invalid choice. Exiting.");
            scanner.close();
        }

        game.startGame(); // Start the game

        scanner.close();
    }
}
