
public class Game {

    private Board board;
    private Player player1; // Can be Human or AI
    private Player player2; // Can be Human or AI
    private Player currentPlayer;
    private boolean isVsAI; // Flag to indicate game mode

    // Constructor for Player vs AI
    public Game(int boardSize, String playerName, char playerStone) {
        this.board = new Board(boardSize);
        this.isVsAI = true;
        char aiStone = (playerStone == 'B') ? 'W' : 'B';
        Player humanPlayer = new Player(playerName, playerStone);
        AIPlayer aiPlayer = new AIPlayer("AI", aiStone);

        // Assign player1/player2 based on who is Black ('B') to ensure Black starts
        // currentPlayer is set based on player1 always being the starting player
        // initially
        if (humanPlayer.getStone() == 'B') {
            this.player1 = humanPlayer; // Human is player1 (Black)
            this.player2 = aiPlayer; // AI is player2 (White)
        } else {
            this.player1 = aiPlayer; // AI is player1 (Black)
            this.player2 = humanPlayer; // Human is player2 (White)
        }
        this.currentPlayer = player1; // Player1 (Black) always starts
    }

    public Game(int boardSize, String player1Name, char player1Stone, String player2Name, char player2Stone) {
        this.board = new Board(boardSize); // board initialization
        this.isVsAI = false; // Explicitly set for 2-player mode
        player1 = new Player(player1Name, player1Stone);
        player2 = new Player(player2Name, player2Stone);

        // Black ('B') goes first
        if (player1.getStone() == 'B') {
            currentPlayer = player1;
        } else if (player2.getStone() == 'B') {
            currentPlayer = player2;
        } else {
            System.err.println("Warning: Neither player has the black stone ('B'). Defaulting to player 1 starting.");
            currentPlayer = player1; // Default start if symbols invalid
        }
    }

    private void switchPlayer() {
        // if (currentPlayer == player1) { // Simplified conditional assignment
        // currentPlayer = player2;
        // } else {
        // currentPlayer = player1;
        // }
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    public void startGame() {
        // Requirements: Display empty board first in 2-player mode
        // In AI mode, if AI is black, AI makes first move before loop
        System.out.println("Starting Game...");

        boolean gameEnded = false;

        // AI Pre-computation/First Move if AI is Black ('B')
        if (isVsAI && currentPlayer instanceof AIPlayer) {
            board.printBoard(); // Show initial board before AI's first move
            System.out.println("AI (" + currentPlayer.getStone() + ") plays first.");
            int[] aiMove = ((AIPlayer) currentPlayer).determineMove(board);
            // Check if AI returned a valid move coordinate
            if (aiMove != null && aiMove.length == 2 && aiMove[0] != -1) {
                if (board.isValidMove(aiMove[0], aiMove[1])) {
                    board.placeStone(aiMove[0], aiMove[1], currentPlayer.getStone());
                    // Don't check win/draw on first move.
                    switchPlayer(); // AI made its move, switch to human.
                } else {
                    System.err.println(
                            "AI generated an invalid first move (" + aiMove[0] + "," + aiMove[1] + "). Exiting.");
                    gameEnded = true; // End game on AI error
                }
            } else {
                System.err.println("AI failed to determine a valid first move. Exiting.");
                gameEnded = true; // End game on AI error
            }
        }

        // Main game loop
        while (!gameEnded) {
            board.printBoard(); // Display board at the start of each turn

            int[] move;
            // Determine whose turn it is
            if (isVsAI && currentPlayer instanceof AIPlayer) {
                // AI's turn
                move = ((AIPlayer) currentPlayer).determineMove(board);
                // Optional delay
                // try { Thread.sleep(500); } catch (InterruptedException e) {
                // Thread.currentThread().interrupt(); }
            } else {
                // Human's turn (either in 2P or AI mode)
                move = currentPlayer.attemptMove();
            }

            // Validate the received move coordinates
            if (move == null || move.length != 2 || move[0] == -1) {
                System.err.println("Received invalid move signal. Turn skipped.");
                // Avoid infinite loops: If it was AI that failed, maybe end the game or switch?
                // If it was human, attemptMove likely already printed an error, loop will
                // prompt again.
                if (currentPlayer instanceof AIPlayer) {
                    System.err.println("AI failed to provide a move. Ending game.");
                    gameEnded = true;
                }
                continue; // Skip rest of loop for this turn
            }

            // int[] move = currentPlayer.attemptMove(); // Get move from human player -
            // replaced above
            int row = move[0];
            int col = move[1];

            // Check if the chosen cell is valid on the board
            if (board.isValidMove(row, col)) {
                board.placeStone(row, col, currentPlayer.getStone());

                // Check for win AFTER placing stone and BEFORE printing the updated board (as
                // per requirement i)
                // Check for win/draw state
                if (board.checkForWinner(row, col, currentPlayer.getStone())) {
                    board.printBoard(); // Display final board state // Show final board
                    System.out.println(currentPlayer.getName() + " (" + currentPlayer.getStone() + ") Wins!");
                    gameEnded = true; // End the game
                } else if (board.isFull()) { // Check for draw
                    board.printBoard(); // Display final board state // Show final board
                    System.out.println("The game is a draw!");
                    gameEnded = true; // End the game
                } else {
                    // Only switch player if the game hasn't ended
                    // If game is not over, switch to the other player
                    switchPlayer();
                }
            } else {
                if (!(currentPlayer instanceof AIPlayer)) { // Only print for human
                    System.out.println("Invalid move at (" + row + ", " + col
                            + "). Cell occupied or out of bounds. Please try again.");
                } else {
                    System.err.println("Error: AI (" + currentPlayer.getName() + ") provided an invalid move (" + row
                            + "," + col + "). Ending game.");
                    gameEnded = true; // Consider ending if AI makes invalid moves repeatedly
                }
            }
        }
        System.out.println("Game Over.");
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }
}
