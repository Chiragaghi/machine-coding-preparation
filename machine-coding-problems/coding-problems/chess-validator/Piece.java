import java.util.List;
import java.util.ArrayList;

/**
 * Abstract base class for all chess pieces
 */
public abstract class Piece {
    protected final Color color;
    protected final PieceType type;
    protected Position position;
    protected boolean hasMoved;
    
    public Piece(Color color, PieceType type, Position position) {
        this.color = color;
        this.type = type;
        this.position = position;
        this.hasMoved = false;
    }
    
    public Color getColor() {
        return color;
    }
    
    public PieceType getType() {
        return type;
    }
    
    public Position getPosition() {
        return position;
    }
    
    public void setPosition(Position position) {
        this.position = position;
        this.hasMoved = true;
    }
    
    public boolean hasMoved() {
        return hasMoved;
    }
    
    public String getSymbol() {
        return color.getSymbol() + type.getSymbol();
    }
    
    /**
     * Checks if a move is valid for this piece
     */
    public abstract boolean isValidMove(Position from, Position to, Board board);
    
    /**
     * Gets all possible moves for this piece from the given position
     */
    public abstract List<Position> getPossibleMoves(Position from, Board board);
    
    /**
     * Checks if the path between two positions is clear (no pieces in between)
     */
    protected boolean isPathClear(Position from, Position to, Board board) {
        int rowStep = Integer.signum(to.getRow() - from.getRow());
        int colStep = Integer.signum(to.getCol() - from.getCol());
        
        Position current = from.add(rowStep, colStep);
        
        while (!current.equals(to)) {
            if (board.getPiece(current) != null) {
                return false;
            }
            current = current.add(rowStep, colStep);
        }
        
        return true;
    }
    
    /**
     * Checks if the destination position is valid (empty or contains opponent piece)
     */
    protected boolean isValidDestination(Position to, Board board) {
        Piece pieceAtDestination = board.getPiece(to);
        return pieceAtDestination == null || pieceAtDestination.getColor() != this.color;
    }
}
