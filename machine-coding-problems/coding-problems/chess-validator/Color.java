/**
 * Represents the color of a chess piece
 */
public enum Color {
    WHITE("W"),
    BLACK("B");
    
    private final String symbol;
    
    Color(String symbol) {
        this.symbol = symbol;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public Color getOpposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
