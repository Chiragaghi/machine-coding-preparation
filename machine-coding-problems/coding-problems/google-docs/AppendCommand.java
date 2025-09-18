/**
 * Command to append text at cursor position
 */
public class AppendCommand implements Command {
    private final Document document;
    private final String text;
    private final int originalRow;
    private final int originalCol;
    
    public AppendCommand(Document document, String text) {
        this.document = document;
        this.text = text;
        this.originalRow = document.getCursor().getRow();
        this.originalCol = document.getCursor().getCol();
    }
    
    @Override
    public boolean execute() {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        document.append(text);
        return true;
    }
    
    @Override
    public boolean undo() {
        // Move cursor back to original position
        document.getCursor().setPosition(originalRow, originalCol);
        
        // Delete the appended text
        for (int i = 0; i < text.length(); i++) {
            document.backspace();
        }
        
        return true;
    }
    
    @Override
    public String getDescription() {
        return "Append: \"" + text + "\"";
    }
}
