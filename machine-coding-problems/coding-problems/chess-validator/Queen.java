import java.util.List;
import java.util.ArrayList;

/**
 * Represents a Queen piece
 */
public class Queen extends Piece {
    
    public Queen(Color color, Position position) {
        super(color, PieceType.QUEEN, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        // Queen moves horizontally, vertically, or diagonally
        if (!from.isSameRow(to) && !from.isSameCol(to) && !from.isSameDiagonal(to)) {
            return false;
        }
        
        return isPathClear(from, to, board);
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        
        // Horizontal and vertical moves
        for (int i = 0; i < 8; i++) {
            if (i != from.getRow()) {
                Position to = new Position(i, from.getCol());
                if (isValidMove(from, to, board)) {
                    moves.add(to);
                }
            }
            if (i != from.getCol()) {
                Position to = new Position(from.getRow(), i);
                if (isValidMove(from, to, board)) {
                    moves.add(to);
                }
            }
        }
        
        // Diagonal moves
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
