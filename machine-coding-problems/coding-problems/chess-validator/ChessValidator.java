import java.util.Scanner;

/**
 * Main driver class for the Chess Validator
 * Handles command-line input and game flow
 */
public class ChessValidator {
    private ChessGame game;
    private Scanner scanner;
    
    public ChessValidator() {
        this.game = new ChessGame();
        this.scanner = new Scanner(System.in);
    }
    
    public void run() {
        // Print initial board
        game.printBoard();
        System.out.println();
        
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            
            if (line.equals("exit")) {
                break;
            }
            
            String[] parts = line.split("\\s+");
            if (parts.length != 2) {
                System.out.println("Invalid Move");
                continue;
            }
            
            String from = parts[0];
            String to = parts[1];
            
            if (game.makeMove(from, to)) {
                game.printBoard();
                System.out.println();
            } else {
                System.out.println("Invalid Move");
            }
        }
        
        scanner.close();
    }
    
    public static void main(String[] args) {
        ChessValidator validator = new ChessValidator();
        validator.run();
    }
}
