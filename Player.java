
import java.util.Scanner;

public class Player {

    private String name;
    private char stone;
    private Scanner scanner;

    public Player(String name, char stone) {
        this.name = name;
        this.stone = stone;
        this.scanner = new Scanner(System.in);
    }

    public String getName() {
        return name;
    }

    public char getStone() {
        return stone;
    }

    public String setName(String newName) {
        this.name = newName;
        return this.name;
    }

    public char setStone(char newStone) {
        this.stone = newStone;
        return this.stone;
    }

    public int[] attemptMove() {
        System.out.print(name + "'s (" + stone + ") turn. Please enter a row and column:\n");
        int row = scanner.nextInt();
        int col = scanner.nextInt();
        return new int[]{row, col};
    }
}
