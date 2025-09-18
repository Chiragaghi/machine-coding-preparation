/**
 * Represents the chess game with turn management
 */
public class ChessGame {
    private Board board;
    private Color currentPlayer;
    
    public ChessGame() {
        this.board = new Board();
        this.currentPlayer = Color.WHITE; // White starts first
    }
    
    /**
     * Gets the current board
     */
    public Board getBoard() {
        return board;
    }
    
    /**
     * Gets the current player
     */
    public Color getCurrentPlayer() {
        return currentPlayer;
    }
    
    /**
     * Makes a move and returns true if successful
     */
    public boolean makeMove(String fromStr, String toStr) {
        try {
            Position from = new Position(fromStr);
            Position to = new Position(toStr);
            
            if (board.makeMove(from, to, currentPlayer)) {
                // Switch turns
                currentPlayer = currentPlayer.getOpposite();
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Prints the current board
     */
    public void printBoard() {
        board.printBoard();
    }
    
    /**
     * Gets the current player's symbol
     */
    public String getCurrentPlayerSymbol() {
        return currentPlayer.getSymbol();
    }
}
