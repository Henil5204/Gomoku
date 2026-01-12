
class Board {

    private char[][] Board;
    private int Size;
    public static final char Empty = '.';

    public Board(int Size) {
        this.Size = Size;
        Board = new char[Size][Size];
        initializeBoard();
    }

    public void initializeBoard() {
        for (int i = 0; i < Size; i++) {
            for (int j = 0; j < Size; j++) {
                Board[i][j] = Empty;
            }
        }
    }

    public void printBoard() {
        System.out.print("   ");

        for (int i = 0; i < Size; i++) {
            System.out.printf("%2d ", i);
        }

        System.out.println();

        for (int i = 0; i < Size; i++) {
            System.out.printf("%2d ", i);

            for (int j = 0; j < Size; j++) {
                System.out.print(" " + Board[i][j] + " ");
            }

            System.out.println();
        }
    }

    public void placeStone(int row, int col, char stone) {
        Board[row][col] = stone;
    }

    public boolean isValidMove(int row, int col) {
        if (row < 0 || row >= Size || col < 0 || col >= Size) {
            return false;
        }

        if (Board[row][col] != Empty) {
            return false;
        }

        return true;
    }

    // Helper method to count consecutive stones in one direction
    private int countDirection(int row, int col, char player, int dRow, int dCol) {
        int count = 0;
        int currentRow = row + dRow;
        int currentCol = col + dCol;

        while (currentRow >= 0 && currentRow < Size && currentCol >= 0 && currentCol < Size
                && Board[currentRow][currentCol] == player) {
            count++;
            currentRow += dRow;
            currentCol += dCol;
        }
        return count;
    }

    // Updated check for winner to count in both directions
    public boolean checkForWinner(int row, int col, char player) {
        // Check Horizontal (left + right)
        int horizontalCount = 1 + countDirection(row, col, player, 0, 1) + countDirection(row, col, player, 0, -1);
        if (horizontalCount >= 5) {
            return true;
        }

        // Check Vertical (up + down)
        int verticalCount = 1 + countDirection(row, col, player, 1, 0) + countDirection(row, col, player, -1, 0);
        if (verticalCount >= 5) {
            return true;
        }

        // Check Diagonal (top-left to bottom-right)
        int diag1Count = 1 + countDirection(row, col, player, 1, 1) + countDirection(row, col, player, -1, -1);
        if (diag1Count >= 5) {
            return true;
        }

        // Check Anti-Diagonal (top-right to bottom-left)
        int diag2Count = 1 + countDirection(row, col, player, 1, -1) + countDirection(row, col, player, -1, 1);
        if (diag2Count >= 5) {
            return true;
        }

        return false; // No 5 in a row found
    }

    // Checks if the board is full (no empty cells left)
    public boolean isFull() {
        for (int i = 0; i < Size; i++) {
            for (int j = 0; j < Size; j++) {
                if (Board[i][j] == Empty) {
                    return false; // Found an empty cell, board is not full
                }
            }
        }
        return true; // No empty cells found, board is full
    }

    // Getter for board size
    public int getSize() {
        return Size;
    }

    // Get stone at a specific cell
    public char getStoneAt(int row, int col) {
        if (row >= 0 && row < Size && col >= 0 && col < Size) {
            return Board[row][col];
        }
        return '\0'; // Indicate invalid coordinates
    }

    // Get a list of all empty cells (potential moves)
    public java.util.List<int[]> getEmptyCells() {
        java.util.List<int[]> emptyCells = new java.util.ArrayList<>();
        for (int i = 0; i < Size; i++) {
            for (int j = 0; j < Size; j++) {
                if (Board[i][j] == Empty) {
                    emptyCells.add(new int[]{i, j});
                }
            }
        }
        return emptyCells;
    }

    // Create a copy of the board state
    public Board copy() {
        Board newBoard = new Board(this.Size);
        for (int i = 0; i < Size; i++) {
            for (int j = 0; j < Size; j++) {
                newBoard.Board[i][j] = this.Board[i][j];
            }
        }
        return newBoard;
    }
}
