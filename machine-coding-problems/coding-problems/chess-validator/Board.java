/**
 * Represents the chess board
 */
public class Board {
    private static final int SIZE = 8;
    private Piece[][] squares;
    
    public Board() {
        this.squares = new Piece[SIZE][SIZE];
        initializeBoard();
    }
    
    /**
     * Initializes the board with pieces in their starting positions
     */
    private void initializeBoard() {
        // Initialize black pieces (top of board)
        squares[0][0] = new Rook(Color.BLACK, new Position(0, 0));
        squares[0][1] = new Knight(Color.BLACK, new Position(0, 1));
        squares[0][2] = new Bishop(Color.BLACK, new Position(0, 2));
        squares[0][3] = new Queen(Color.BLACK, new Position(0, 3));
        squares[0][4] = new King(Color.BLACK, new Position(0, 4));
        squares[0][5] = new Bishop(Color.BLACK, new Position(0, 5));
        squares[0][6] = new Knight(Color.BLACK, new Position(0, 6));
        squares[0][7] = new Rook(Color.BLACK, new Position(0, 7));
        
        // Initialize black pawns
        for (int col = 0; col < SIZE; col++) {
            squares[1][col] = new Pawn(Color.BLACK, new Position(1, col));
        }
        
        // Initialize white pawns
        for (int col = 0; col < SIZE; col++) {
            squares[6][col] = new Pawn(Color.WHITE, new Position(6, col));
        }
        
        // Initialize white pieces (bottom of board)
        squares[7][0] = new Rook(Color.WHITE, new Position(7, 0));
        squares[7][1] = new Knight(Color.WHITE, new Position(7, 1));
        squares[7][2] = new Bishop(Color.WHITE, new Position(7, 2));
        squares[7][3] = new Queen(Color.WHITE, new Position(7, 3));
        squares[7][4] = new King(Color.WHITE, new Position(7, 4));
        squares[7][5] = new Bishop(Color.WHITE, new Position(7, 5));
        squares[7][6] = new Knight(Color.WHITE, new Position(7, 6));
        squares[7][7] = new Rook(Color.WHITE, new Position(7, 7));
    }
    
    /**
     * Gets the piece at the specified position
     */
    public Piece getPiece(Position position) {
        if (!position.isValid()) {
            return null;
        }
        return squares[position.getRow()][position.getCol()];
    }
    
    /**
     * Sets a piece at the specified position
     */
    public void setPiece(Position position, Piece piece) {
        if (position.isValid()) {
            squares[position.getRow()][position.getCol()] = piece;
            if (piece != null) {
                piece.setPosition(position);
            }
        }
    }
    
    /**
     * Moves a piece from one position to another
     */
    public void movePiece(Position from, Position to) {
        Piece piece = getPiece(from);
        if (piece != null) {
            setPiece(to, piece);
            setPiece(from, null);
        }
    }
    
    /**
     * Checks if a move is valid
     */
    public boolean isValidMove(Position from, Position to, Color currentPlayer) {
        if (!from.isValid() || !to.isValid()) {
            return false;
        }
        
        Piece piece = getPiece(from);
        if (piece == null || piece.getColor() != currentPlayer) {
            return false;
        }
        
        return piece.isValidMove(from, to, this);
    }
    
    /**
     * Executes a move if it's valid
     */
    public boolean makeMove(Position from, Position to, Color currentPlayer) {
        if (!isValidMove(from, to, currentPlayer)) {
            return false;
        }
        
        movePiece(from, to);
        return true;
    }
    
    /**
     * Prints the board in the required format
     */
    public void printBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece == null) {
                    System.out.print("--");
                } else {
                    System.out.print(piece.getSymbol());
                }
                
                if (col < SIZE - 1) {
                    System.out.print(" ");
                }
            }
            System.out.println();
        }
    }
    
    /**
     * Gets the size of the board
     */
    public int getSize() {
        return SIZE;
    }
}
