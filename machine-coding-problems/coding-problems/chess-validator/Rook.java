import java.util.List;
import java.util.ArrayList;

/**
 * Represents a Rook piece
 */
public class Rook extends Piece {
    
    public Rook(Color color, Position position) {
        super(color, PieceType.ROOK, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        // Rook moves horizontally or vertically
        if (!from.isSameRow(to) && !from.isSameCol(to)) {
            return false;
        }
        
        return isPathClear(from, to, board);
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        
        // Horizontal moves
        for (int col = 0; col < 8; col++) {
            if (col != from.getCol()) {
                Position to = new Position(from.getRow(), col);
                if (isValidMove(from, to, board)) {
                    moves.add(to);
                }
            }
        }
        
        // Vertical moves
        for (int row = 0; row < 8; row++) {
            if (row != from.getRow()) {
                Position to = new Position(row, from.getCol());
                if (isValidMove(from, to, board)) {
                    moves.add(to);
                }
            }
        }
        
        return moves;
    }
}
