import java.util.List;
import java.util.ArrayList;

/**
 * Represents a Bishop piece
 */
public class Bishop extends Piece {
    
    public Bishop(Color color, Position position) {
        super(color, PieceType.BISHOP, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        // Bishop moves diagonally
        if (!from.isSameDiagonal(to)) {
            return false;
        }
        
        return isPathClear(from, to, board);
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        
        // Diagonal moves in all four directions
        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        
        for (int[] direction : directions) {
            for (int i = 1; i < 8; i++) {
                Position to = from.add(i * direction[0], i * direction[1]);
                if (!to.isValid()) break;
                
                if (isValidMove(from, to, board)) {
                    moves.add(to);
                } else {
                    break; // Stop if path is blocked
                }
            }
        }
        
        return moves;
    }
}
