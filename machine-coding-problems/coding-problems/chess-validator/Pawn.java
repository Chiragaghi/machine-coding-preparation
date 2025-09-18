import java.util.List;
import java.util.ArrayList;

/**
 * Represents a Pawn piece
 */
public class Pawn extends Piece {
    
    public Pawn(Color color, Position position) {
        super(color, PieceType.PAWN, position);
    }
    
    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        if (!isValidDestination(to, board)) {
            return false;
        }
        
        int rowDiff = to.getRow() - from.getRow();
        int colDiff = Math.abs(to.getCol() - from.getCol());
        
        // Determine direction based on color
        int direction = (color == Color.WHITE) ? -1 : 1;
        
        // Forward move (one or two steps)
        if (colDiff == 0) {
            if (rowDiff == direction) {
                return board.getPiece(to) == null;
            } else if (rowDiff == 2 * direction && !hasMoved) {
                return board.getPiece(to) == null && 
                       board.getPiece(from.add(direction, 0)) == null;
            }
        }
        // Diagonal capture
        else if (colDiff == 1 && rowDiff == direction) {
            return board.getPiece(to) != null && 
                   board.getPiece(to).getColor() != this.color;
        }
        
        return false;
    }
    
    @Override
    public List<Position> getPossibleMoves(Position from, Board board) {
        List<Position> moves = new ArrayList<>();
        int direction = (color == Color.WHITE) ? -1 : 1;
        
        // Forward moves
        Position oneStep = from.add(direction, 0);
        if (oneStep.isValid() && board.getPiece(oneStep) == null) {
            moves.add(oneStep);
            
            // Two steps on first move
            if (!hasMoved) {
                Position twoStep = from.add(2 * direction, 0);
                if (twoStep.isValid() && board.getPiece(twoStep) == null) {
                    moves.add(twoStep);
                }
            }
        }
        
        // Diagonal captures
        for (int colOffset : new int[]{-1, 1}) {
            Position diagonal = from.add(direction, colOffset);
            if (diagonal.isValid() && board.getPiece(diagonal) != null && 
                board.getPiece(diagonal).getColor() != this.color) {
                moves.add(diagonal);
            }
        }
        
        return moves;
    }
}
