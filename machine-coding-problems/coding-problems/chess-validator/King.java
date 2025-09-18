import java.util.List;
import java.util.ArrayList;

/**
 * Represents a King piece
 */
public class King extends Piece {
    
    public King(Color color, Position position) {
        super(color, PieceType.KING, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());
        
        // King moves one step in any direction
        return rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0);
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        
        // All 8 possible moves around the king
        for (int row = -1; row <= 1; row++) {
            for (int col = -1; col <= 1; col++) {
                if (row == 0 && col == 0) continue; // Skip current position
                
                Position to = from.add(row, col);
                if (to.isValid() && isValidMove(from, to, board)) {
                    moves.add(to);
                }
            }
        }
        
        return moves;
    }
}
