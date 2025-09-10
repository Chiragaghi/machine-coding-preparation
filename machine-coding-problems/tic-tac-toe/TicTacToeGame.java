import java.util.*;

// Player types
enum PlayerType {
    X, O, EMPTY
}

// Game states
enum GameState {
    PLAYING, WON, DRAW, GAME_OVER
}

// AI difficulty levels
enum DifficultyLevel {
    EASY, MEDIUM, HARD
}

// Move class
class Move {
    private int row;
    private int col;
    private PlayerType player;
    
    public Move(int row, int col, PlayerType player) {
        this.row = row;
        this.col = col;
        this.player = player;
    }
    
    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public PlayerType getPlayer() { return player; }
    
    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}

// Board class
class Board {
    private static final int SIZE = 3;
    private PlayerType[][] grid;
    
    public Board() {
        this.grid = new PlayerType[SIZE][SIZE];
        initializeBoard();
    }
    
    private void initializeBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                grid[i][j] = PlayerType.EMPTY;
            }
        }
    }
    
    public boolean makeMove(int row, int col, PlayerType player) {
        if (isValidMove(row, col)) {
            grid[row][col] = player;
            return true;
        }
        return false;
    }
    
    public boolean isValidMove(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE && grid[row][col] == PlayerType.EMPTY;
    }
    
    public boolean isBoardFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == PlayerType.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public PlayerType checkWinner() {
        // Check rows
        for (int i = 0; i < SIZE; i++) {
            if (grid[i][0] != PlayerType.EMPTY && 
                grid[i][0] == grid[i][1] && 
                grid[i][1] == grid[i][2]) {
                return grid[i][0];
            }
        }
        
        // Check columns
        for (int j = 0; j < SIZE; j++) {
            if (grid[0][j] != PlayerType.EMPTY && 
                grid[0][j] == grid[1][j] && 
                grid[1][j] == grid[2][j]) {
                return grid[0][j];
            }
        }
        
        // Check diagonals
        if (grid[0][0] != PlayerType.EMPTY && 
            grid[0][0] == grid[1][1] && 
            grid[1][1] == grid[2][2]) {
            return grid[0][0];
        }
        
        if (grid[0][2] != PlayerType.EMPTY && 
            grid[0][2] == grid[1][1] && 
            grid[1][1] == grid[2][0]) {
            return grid[0][2];
        }
        
        return PlayerType.EMPTY;
    }
    
    public List<Move> getAvailableMoves() {
        List<Move> moves = new ArrayList<>();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == PlayerType.EMPTY) {
                    moves.add(new Move(i, j, PlayerType.EMPTY));
                }
            }
        }
        return moves;
    }
    
    public PlayerType getCell(int row, int col) {
        return grid[row][col];
    }
    
    public void display() {
        System.out.println("\n  0 1 2");
        for (int i = 0; i < SIZE; i++) {
            System.out.print(i + " ");
            for (int j = 0; j < SIZE; j++) {
                char symbol = grid[i][j] == PlayerType.EMPTY ? '-' : 
                             grid[i][j] == PlayerType.X ? 'X' : 'O';
                System.out.print(symbol + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
    
    public Board copy() {
        Board newBoard = new Board();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                newBoard.grid[i][j] = this.grid[i][j];
            }
        }
        return newBoard;
    }
}

// Abstract Player class
abstract class Player {
    protected String name;
    protected PlayerType symbol;
    
    public Player(String name, PlayerType symbol) {
        this.name = name;
        this.symbol = symbol;
    }
    
    public abstract Move makeMove(Board board);
    
    // Getters
    public String getName() { return name; }
    public PlayerType getSymbol() { return symbol; }
}

// Human Player
class HumanPlayer extends Player {
    private Scanner scanner;
    
    public HumanPlayer(String name, PlayerType symbol) {
        super(name, symbol);
        this.scanner = new Scanner(System.in);
    }
    
    @Override
    public Move makeMove(Board board) {
        System.out.println(name + "'s turn (" + symbol + "). Enter row and column (0-2):");
        
        while (true) {
            try {
                System.out.print("Row: ");
                int row = scanner.nextInt();
                System.out.print("Column: ");
                int col = scanner.nextInt();
                
                if (board.isValidMove(row, col)) {
                    return new Move(row, col, symbol);
                } else {
                    System.out.println("Invalid move! Try again.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter numbers 0-2.");
                scanner.nextLine(); // Clear input buffer
            }
        }
    }
}

// AI Player
class AIPlayer extends Player {
    private DifficultyLevel difficulty;
    private AIDifficultyStrategy strategy;
    
    public AIPlayer(String name, PlayerType symbol, DifficultyLevel difficulty) {
        super(name, symbol);
        this.difficulty = difficulty;
        this.strategy = AIDifficultyStrategyFactory.createStrategy(difficulty);
    }
    
    @Override
    public Move makeMove(Board board) {
        System.out.println(name + " is thinking...");
        Move move = strategy.getBestMove(board, symbol);
        System.out.println(name + " chose: " + move);
        return move;
    }
}

// AI Difficulty Strategy Interface
interface AIDifficultyStrategy {
    Move getBestMove(Board board, PlayerType player);
}

// Easy AI - Random moves
class EasyAIStrategy implements AIDifficultyStrategy {
    private Random random = new Random();
    
    @Override
    public Move getBestMove(Board board, PlayerType player) {
        List<Move> availableMoves = board.getAvailableMoves();
        if (availableMoves.isEmpty()) {
            return null;
        }
        return availableMoves.get(random.nextInt(availableMoves.size()));
    }
}

// Medium AI - Basic strategy
class MediumAIStrategy implements AIDifficultyStrategy {
    private Random random = new Random();
    
    @Override
    public Move getBestMove(Board board, PlayerType player) {
        // First, try to win
        Move winningMove = findWinningMove(board, player);
        if (winningMove != null) {
            return winningMove;
        }
        
        // Then, try to block opponent
        PlayerType opponent = (player == PlayerType.X) ? PlayerType.O : PlayerType.X;
        Move blockingMove = findWinningMove(board, opponent);
        if (blockingMove != null) {
            return blockingMove;
        }
        
        // Otherwise, random move
        List<Move> availableMoves = board.getAvailableMoves();
        return availableMoves.get(random.nextInt(availableMoves.size()));
    }
    
    private Move findWinningMove(Board board, PlayerType player) {
        List<Move> availableMoves = board.getAvailableMoves();
        
        for (Move move : availableMoves) {
            Board testBoard = board.copy();
            testBoard.makeMove(move.getRow(), move.getCol(), player);
            
            if (testBoard.checkWinner() == player) {
                return new Move(move.getRow(), move.getCol(), player);
            }
        }
        return null;
    }
}

// Hard AI - Minimax algorithm
class HardAIStrategy implements AIDifficultyStrategy {
    @Override
    public Move getBestMove(Board board, PlayerType player) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;
        
        List<Move> availableMoves = board.getAvailableMoves();
        for (Move move : availableMoves) {
            Board testBoard = board.copy();
            testBoard.makeMove(move.getRow(), move.getCol(), player);
            
            int score = minimax(testBoard, 0, false, player);
            if (score > bestScore) {
                bestScore = score;
                bestMove = new Move(move.getRow(), move.getCol(), player);
            }
        }
        
        return bestMove != null ? bestMove : availableMoves.get(0);
    }
    
    private int minimax(Board board, int depth, boolean isMaximizing, PlayerType player) {
        PlayerType winner = board.checkWinner();
        PlayerType opponent = (player == PlayerType.X) ? PlayerType.O : PlayerType.X;
        
        if (winner == player) {
            return 10 - depth;
        } else if (winner == opponent) {
            return depth - 10;
        } else if (board.isBoardFull()) {
            return 0;
        }
        
        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            List<Move> availableMoves = board.getAvailableMoves();
            
            for (Move move : availableMoves) {
                Board testBoard = board.copy();
                testBoard.makeMove(move.getRow(), move.getCol(), player);
                int score = minimax(testBoard, depth + 1, false, player);
                bestScore = Math.max(score, bestScore);
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            List<Move> availableMoves = board.getAvailableMoves();
            
            for (Move move : availableMoves) {
                Board testBoard = board.copy();
                testBoard.makeMove(move.getRow(), move.getCol(), opponent);
                int score = minimax(testBoard, depth + 1, true, player);
                bestScore = Math.min(score, bestScore);
            }
            return bestScore;
        }
    }
}

// AI Strategy Factory
class AIDifficultyStrategyFactory {
    public static AIDifficultyStrategy createStrategy(DifficultyLevel level) {
        switch (level) {
            case EASY:
                return new EasyAIStrategy();
            case MEDIUM:
                return new MediumAIStrategy();
            case HARD:
                return new HardAIStrategy();
            default:
                return new EasyAIStrategy();
        }
    }
}

// Game Manager
class GameManager {
    private Board board;
    private Player[] players;
    private int currentPlayerIndex;
    private GameState gameState;
    private Scanner scanner;
    
    public GameManager() {
        this.board = new Board();
        this.players = new Player[2];
        this.currentPlayerIndex = 0;
        this.gameState = GameState.PLAYING;
        this.scanner = new Scanner(System.in);
    }
    
    public void initializeGame() {
        System.out.println("Welcome to Tic-Tac-Toe!");
        System.out.println("Choose game mode:");
        System.out.println("1. Human vs Human");
        System.out.println("2. Human vs AI (Easy)");
        System.out.println("3. Human vs AI (Medium)");
        System.out.println("4. Human vs AI (Hard)");
        
        int choice = getIntInput("Enter choice (1-4): ", 1, 4);
        
        switch (choice) {
            case 1:
                setupHumanVsHuman();
                break;
            case 2:
                setupHumanVsAI(DifficultyLevel.EASY);
                break;
            case 3:
                setupHumanVsAI(DifficultyLevel.MEDIUM);
                break;
            case 4:
                setupHumanVsAI(DifficultyLevel.HARD);
                break;
        }
    }
    
    private void setupHumanVsHuman() {
        players[0] = new HumanPlayer("Player 1", PlayerType.X);
        players[1] = new HumanPlayer("Player 2", PlayerType.O);
    }
    
    private void setupHumanVsAI(DifficultyLevel difficulty) {
        players[0] = new HumanPlayer("Human", PlayerType.X);
        players[1] = new AIPlayer("AI", PlayerType.O, difficulty);
    }
    
    public void playGame() {
        while (gameState == GameState.PLAYING) {
            board.display();
            
            Player currentPlayer = players[currentPlayerIndex];
            Move move = currentPlayer.makeMove(board);
            
            if (board.makeMove(move.getRow(), move.getCol(), move.getPlayer())) {
                checkGameState();
                if (gameState == GameState.PLAYING) {
                    currentPlayerIndex = (currentPlayerIndex + 1) % 2;
                }
            } else {
                System.out.println("Invalid move! Try again.");
            }
        }
        
        displayGameResult();
    }
    
    private void checkGameState() {
        PlayerType winner = board.checkWinner();
        
        if (winner != PlayerType.EMPTY) {
            gameState = GameState.WON;
        } else if (board.isBoardFull()) {
            gameState = GameState.DRAW;
        }
    }
    
    private void displayGameResult() {
        board.display();
        
        if (gameState == GameState.WON) {
            Player winner = players[currentPlayerIndex];
            System.out.println("🎉 " + winner.getName() + " wins!");
        } else if (gameState == GameState.DRAW) {
            System.out.println("🤝 It's a draw!");
        }
    }
    
    public void resetGame() {
        board = new Board();
        currentPlayerIndex = 0;
        gameState = GameState.PLAYING;
    }
    
    private int getIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                int input = scanner.nextInt();
                if (input >= min && input <= max) {
                    return input;
                } else {
                    System.out.println("Please enter a number between " + min + " and " + max);
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }
}

// Main class
public class TicTacToeGame {
    public static void main(String[] args) {
        GameManager gameManager = new GameManager();
        
        while (true) {
            gameManager.initializeGame();
            gameManager.playGame();
            
            System.out.println("\nDo you want to play again? (y/n)");
            Scanner scanner = new Scanner(System.in);
            String choice = scanner.nextLine().toLowerCase();
            
            if (!choice.equals("y") && !choice.equals("yes")) {
                System.out.println("Thanks for playing!");
                break;
            }
            
            gameManager.resetGame();
        }
    }
}
