import java.util.Objects;

/**
 * Represents cursor position in the document
 */
public class Cursor {
    private int row;
    private int col;
    private int maxRow;
    private int maxCol;
    
    public Cursor(int row, int col) {
        this.row = row;
        this.col = col;
        this.maxRow = 0;
        this.maxCol = 0;
    }
    
    public Cursor() {
        this(0, 0);
    }
    
    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getMaxRow() { return maxRow; }
    public int getMaxCol() { return maxCol; }
    
    // Setters
    public void setRow(int row) { 
        this.row = Math.max(0, Math.min(row, maxRow)); 
    }
    
    public void setCol(int col) { 
        this.col = Math.max(0, Math.min(col, maxCol)); 
    }
    
    public void setPosition(int row, int col) {
        setRow(row);
        setCol(col);
    }
    
    // Update maximum bounds
    public void updateMaxBounds(int maxRow, int maxCol) {
        this.maxRow = Math.max(0, maxRow);
        this.maxCol = Math.max(0, maxCol);
        // Ensure current position is within bounds
        setRow(this.row);
        setCol(this.col);
    }
    
    // Navigation methods
    public void moveUp() {
        setRow(row - 1);
    }
    
    public void moveDown() {
        setRow(row + 1);
    }
    
    public void moveLeft() {
        if (col > 0) {
            setCol(col - 1);
        } else if (row > 0) {
            // Move to end of previous line
            setRow(row - 1);
            setCol(maxCol);
        }
    }
    
    public void moveRight() {
        if (col < maxCol) {
            setCol(col + 1);
        } else if (row < maxRow) {
            // Move to beginning of next line
            setRow(row + 1);
            setCol(0);
        }
    }
    
    public void moveToBeginningOfLine() {
        setCol(0);
    }
    
    public void moveToEndOfLine() {
        setCol(maxCol);
    }
    
    public void moveToTop() {
        setRow(0);
        setCol(0);
    }
    
    public void moveToBottom() {
        setRow(maxRow);
        setCol(maxCol);
    }
    
    // Page navigation (assuming 10 lines per page)
    public void pageUp() {
        setRow(Math.max(0, row - 10));
    }
    
    public void pageDown() {
        setRow(Math.min(maxRow, row + 10));
    }
    
    // Check if cursor is at specific position
    public boolean isAt(int row, int col) {
        return this.row == row && this.col == col;
    }
    
    // Check if cursor is at beginning of document
    public boolean isAtBeginning() {
        return row == 0 && col == 0;
    }
    
    // Check if cursor is at end of document
    public boolean isAtEnd() {
        return row == maxRow && col == maxCol;
    }
    
    @Override
    public String toString() {
        return "Cursor{row=" + row + ", col=" + col + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cursor cursor = (Cursor) obj;
        return row == cursor.row && col == cursor.col;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
