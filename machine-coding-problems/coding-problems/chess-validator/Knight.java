import java.util.List;
import java.util.ArrayList;

/**
 * Represents a Knight piece
 */
public class Knight extends Piece {
    
    public Knight(Color color, Position position) {
        super(color, PieceType.KNIGHT, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());
        
        // Knight moves in L-shape: 2+1 or 1+2
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        
        // All possible L-shaped moves
        int[][] knightMoves = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
        };
        
        for (int[] move : knightMoves) {
            Position to = from.add(move[0], move[1]);
            if (to.isValid() && isValidMove(from, to, board)) {
                moves.add(to);
            }
        }
        
        return moves;
    }
}
