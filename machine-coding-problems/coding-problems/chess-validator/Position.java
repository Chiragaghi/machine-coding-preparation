/**
 * Represents a position on the chess board
 */
public class Position {
    private final int row;
    private final int col;
    
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }
    
    public Position(String position) {
        if (position.length() != 2) {
            throw new IllegalArgumentException("Invalid position format: " + position);
        }
        
        char colChar = position.charAt(0);
        char rowChar = position.charAt(1);
        
        if (colChar < 'a' || colChar > 'h') {
            throw new IllegalArgumentException("Invalid column: " + colChar);
        }
        
        if (rowChar < '1' || rowChar > '8') {
            throw new IllegalArgumentException("Invalid row: " + rowChar);
        }
        
        this.col = colChar - 'a';
        this.row = 8 - (rowChar - '0'); // Convert to 0-based with row 0 at top
    }
    
    public int getRow() {
        return row;
    }
    
    public int getCol() {
        return col;
    }
    
    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
    
    public Position add(int deltaRow, int deltaCol) {
        return new Position(row + deltaRow, col + deltaCol);
    }
    
    public int getDistance(Position other) {
        return Math.max(Math.abs(row - other.row), Math.abs(col - other.col));
    }
    
    public boolean isSameRow(Position other) {
        return row == other.row;
    }
    
    public boolean isSameCol(Position other) {
        return col == other.col;
    }
    
    public boolean isSameDiagonal(Position other) {
        return Math.abs(row - other.row) == Math.abs(col - other.col);
    }
    
    public String toString() {
        return String.valueOf((char)('a' + col)) + (8 - row);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return row == position.row && col == position.col;
    }
    
    @Override
    public int hashCode() {
        return row * 8 + col;
    }
}
