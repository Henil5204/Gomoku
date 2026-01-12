
import java.util.ArrayList;
import java.util.List;

public class AIPlayer extends Player {

    private static final int MAX_DEPTH = 3; // Search depth - adjust for performance/strength balance
    private char opponentStone;

    // --- Score Constants --- (Add these constants)
    private static final int WIN_SCORE = 1000000; // Score for winning (5 in a row)
    private static final int LOSE_SCORE = -1000000; // Score for losing
    private static final int FOUR_SCORE = 10000; // Score for OXXXX_ or _XXXXO
    private static final int THREE_SCORE = 100; // Score for OXXX_ _ or _ _XXXO etc.
    private static final int TWO_SCORE = 5; // Score for OXX_ __ etc.
    private static final int ONE_SCORE = 1; // Score for single stones (less important)

    public AIPlayer(String name, char stone) {
        super(name, stone);
        this.opponentStone = (stone == 'B') ? 'W' : 'B';
    }

    public int[] determineMove(Board board) {
        System.out.println(getName() + " (" + getStone() + ") is thinking...");
        int[] bestMove = findBestMove(board);
        if (bestMove != null) {
            System.out.println(getName() + " plays at (" + bestMove[0] + ", " + bestMove[1] + ")");
        } else {
            System.err.println(getName() + " could not find a valid move (possibly board full or error).");
            return new int[] { -1, -1 }; // Indicate error/no move
        }
        return bestMove;
    }

    private int[] findBestMove(Board board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;
        List<int[]> possibleMoves = getRelevantMoves(board);

        if (possibleMoves.isEmpty()) {
            if (board.isFull()) {
                System.err.println("Error: AI asked to find move on a full board.");
            } else {
                // This might happen if getRelevantMoves returns empty incorrectly
                System.err.println("Warning: No relevant moves found, checking all empty cells.");
                possibleMoves = board.getEmptyCells();
                if (possibleMoves.isEmpty()) {
                    System.err.println("Error: No possible moves found even after checking all empty cells.");
                    return null;
                }
            }
        }

        // If board is empty, place in the center (common strategy)
        if (possibleMoves.size() == board.getSize() * board.getSize() && possibleMoves.size() > 0) {
            int center = board.getSize() / 2;
            for (int[] move : possibleMoves) {
                if (move[0] == center && move[1] == center) {
                    return new int[] { center, center };
                }
            }
            // Fallback if center calculation weirdly isn't possible (e.g., size 0 board?)
            return possibleMoves.get(0);
        }

        char aiStone = getStone();

        for (int[] move : possibleMoves) {
            Board nextBoard = board.copy();
            nextBoard.placeStone(move[0], move[1], aiStone);
            int score = minimax(nextBoard, MAX_DEPTH, Integer.MIN_VALUE, Integer.MAX_VALUE, false);

            // Debug print
            // System.out.println("Move: (" + move[0] + "," + move[1] + ") Score: " +
            // score);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            if (bestScore > 100000) { // Adjust threshold based on evaluateBoard scoring
                break;
            }
        }

        if (bestMove == null && !possibleMoves.isEmpty()) {
            System.err.println("Warning: No advantageous move found by minimax, picking first possible move.");
            bestMove = possibleMoves.get(0);
        }

        return bestMove;
    }

    // Basic heuristic: consider only moves adjacent to existing stones to reduce
    // branching factor
    private List<int[]> getRelevantMoves(Board board) {
        List<int[]> emptyCells = board.getEmptyCells();
        List<int[]> relevantMoves = new ArrayList<>();
        int size = board.getSize();
        boolean[][] hasNeighbor = new boolean[size][size];

        if (emptyCells.isEmpty() || emptyCells.size() == size * size) {
            return emptyCells;
        }

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board.getStoneAt(r, c) != Board.Empty) {
                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            if (i == 0 && j == 0) {
                                continue;
                            }
                            int nr = r + i;
                            int nc = c + j;
                            if (nr >= 0 && nr < size && nc >= 0 && nc < size
                                    && board.getStoneAt(nr, nc) == Board.Empty) {
                                hasNeighbor[nr][nc] = true;
                            }
                        }
                    }
                }
            }
        }

        for (int[] cell : emptyCells) {
            if (hasNeighbor[cell[0]][cell[1]]) {
                relevantMoves.add(cell);
            }
        }

        // Fallback: If no empty cells have neighbors (e.g., only one stone played),
        // return all empty cells. This prevents the AI from getting stuck.
        if (relevantMoves.isEmpty() && !emptyCells.isEmpty()) {
            // System.out.println("GetRelevantMoves: No neighbors found, returning all empty
            // cells.");
            return emptyCells;
        }

        return relevantMoves;
    }

    private int minimax(Board board, int depth, int alpha, int beta, boolean isMaximizingPlayer) {
        // Base cases: depth limit reached or game over (win/loss/draw)
        int boardScore = evaluateBoard(board, getStone());

        // Check for terminal state (win/loss) or depth limit
        // Use large scores from evaluateBoard to signify terminal win/loss
        boolean terminalState = (Math.abs(boardScore) > 100000); // Assuming evaluateBoard returns large scores for
        // wins/losses

        if (depth == 0 || board.isFull() || terminalState) {
            return boardScore; // Return evaluation for terminal or depth-limited state
        }

        List<int[]> possibleMoves = getRelevantMoves(board);
        // If no relevant moves, it implies a draw or an issue with getRelevantMoves
        if (possibleMoves.isEmpty()) {
            return evaluateBoard(board, getStone()); // Re-evaluate the current state
        }

        if (isMaximizingPlayer) { // AI's turn (Maximize score)
            int maxEval = Integer.MIN_VALUE;
            for (int[] move : possibleMoves) {
                Board nextBoard = board.copy();
                nextBoard.placeStone(move[0], move[1], getStone());
                int eval = minimax(nextBoard, depth - 1, alpha, beta, false); // Opponent's turn next
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break; // Beta cut-off
                }
            }
            return maxEval;
        } else { // Opponent's turn (Minimize score)
            int minEval = Integer.MAX_VALUE;
            for (int[] move : possibleMoves) {
                Board nextBoard = board.copy();
                nextBoard.placeStone(move[0], move[1], opponentStone);
                int eval = minimax(nextBoard, depth - 1, alpha, beta, true); // AI's turn next
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break; // Alpha cut-off
                }
            }
            return minEval;
        }
    }

    // Placeholder evaluation function - NEEDS IMPLEMENTATION
    // Scores the board from the perspective of 'player'
    private int evaluateBoard(Board board, char aiPlayer) {
        int score = 0;
        char humanPlayer = opponentStone; // opponentStone is already set in constructor

        // Evaluate horizontal, vertical, and diagonal lines
        score += evaluateLines(board, aiPlayer, humanPlayer, 0, 1); // Horizontal
        score += evaluateLines(board, aiPlayer, humanPlayer, 1, 0); // Vertical
        score += evaluateLines(board, aiPlayer, humanPlayer, 1, 1); // Diagonal (top-left to bottom-right)
        score += evaluateLines(board, aiPlayer, humanPlayer, 1, -1); // Anti-Diagonal (top-right to bottom-left)

        return score;
    }

    // Helper to evaluate all lines in a given direction (dRow, dCol)
    private int evaluateLines(Board board, char aiPlayer, char humanPlayer, int dRow, int dCol) {
        int score = 0;
        int size = board.getSize();

        // Iterate through all possible starting points for a line of 5
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int endRow = r + 4 * dRow;
                int endCol = c + 4 * dCol;

                // Check if the line stays within bounds
                if (endRow >= 0 && endRow < size && endCol >= 0 && endCol < size) {
                    char[] window = new char[5];
                    for (int i = 0; i < 5; i++) {
                        window[i] = board.getStoneAt(r + i * dRow, c + i * dCol);
                    }
                    score += evaluateWindow(window, aiPlayer, humanPlayer);
                }
            }
        }
        return score;
    }

    // Evaluate a single 5-cell window
    private int evaluateWindow(char[] window, char aiPlayer, char humanPlayer) {
        int aiCount = 0;
        int humanCount = 0;
        int emptyCount = 0;

        for (char cell : window) {
            if (cell == aiPlayer) {
                aiCount++;
            } else if (cell == humanPlayer) {
                humanCount++;
            } else {
                emptyCount++;
            }
        }

        // --- Scoring Logic ---
        if (aiCount == 5) {
            return WIN_SCORE; // AI wins
        }
        if (humanCount == 5) {
            return LOSE_SCORE; // Human wins
        }

        if (humanCount == 4 && emptyCount == 1) {
            return LOSE_SCORE / 2; // Urgent block needed
        }
        if (aiCount == 4 && emptyCount == 1) {
            return FOUR_SCORE; // Strong position for AI
        }

        if (humanCount == 3 && emptyCount == 2) {
            return -THREE_SCORE * 2; // Block opponent's three (priority)
        }
        if (aiCount == 3 && emptyCount == 2) {
            return THREE_SCORE; // Good position for AI
        }

        if (aiCount == 2 && emptyCount == 3) {
            return TWO_SCORE; // Potential for AI
        }
        if (humanCount == 2 && emptyCount == 3) {
            return -TWO_SCORE; // Slight disadvantage
        }

        if (aiCount == 1 && emptyCount == 4) {
            return ONE_SCORE; // Minimal advantage
        }
        if (humanCount == 1 && emptyCount == 4) {
            return -ONE_SCORE; // Minimal disadvantage
        }

        return 0; // No significant pattern
    }

    // Override attemptMove to prevent asking AI for input
    @Override
    public int[] attemptMove() {
        // This method shouldn't be called directly for AI.
        System.err.println("Error: attemptMove() called on AIPlayer.");
        return new int[] { -1, -1 }; // Indicate error
    }
}
