/**
 * Command to replace character at cursor position
 */
public class ReplaceCommand implements Command {
    private final Document document;
    private final String newText;
    private final int originalRow;
    private final int originalCol;
    private String originalChar;
    
    public ReplaceCommand(Document document, String newText) {
        this.document = document;
        this.newText = newText;
        this.originalRow = document.getCursor().getRow();
        this.originalCol = document.getCursor().getCol();
        this.originalChar = null;
    }
    
    @Override
    public boolean execute() {
        if (newText == null || newText.isEmpty()) {
            return false;
        }
        
        // Store original character for undo
        String currentLine = document.getLine(originalRow);
        if (originalCol < currentLine.length()) {
            originalChar = String.valueOf(currentLine.charAt(originalCol));
        } else {
            originalChar = "";
        }
        
        document.replace(newText);
        return true;
    }
    
    @Override
    public boolean undo() {
        // Move cursor back to original position
        document.getCursor().setPosition(originalRow, originalCol);
        
        if (originalChar != null && !originalChar.isEmpty()) {
            document.replace(originalChar);
        }
        
        return true;
    }
    
    @Override
    public String getDescription() {
        return "Replace with: \"" + newText + "\"";
    }
}
