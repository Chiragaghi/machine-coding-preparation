import java.util.*;

/**
 * Main Google Docs-like text editor
 * Integrates document, cursor, and command management
 */
public class GoogleDocs {
    private Document document;
    private CommandManager commandManager;
    private boolean isRunning;
    
    public GoogleDocs() {
        this.document = new Document();
        this.commandManager = new CommandManager();
        this.isRunning = false;
    }
    
    public GoogleDocs(String title) {
        this.document = new Document(title);
        this.commandManager = new CommandManager();
        this.isRunning = false;
    }
    
    // Document operations
    
    /**
     * Append text at current cursor position
     */
    public boolean append(String text) {
        AppendCommand command = new AppendCommand(document, text);
        return commandManager.executeCommand(command);
    }
    
    /**
     * Replace character at current cursor position
     */
    public boolean replace(String newText) {
        ReplaceCommand command = new ReplaceCommand(document, newText);
        return commandManager.executeCommand(command);
    }
    
    /**
     * Insert new line at current cursor position
     */
    public boolean insertNewLine() {
        // For new line, we don't need a command as it's not easily undoable
        document.insertNewLine();
        return true;
    }
    
    /**
     * Delete character at cursor position
     */
    public boolean delete() {
        document.delete();
        return true;
    }
    
    /**
     * Backspace - delete character before cursor
     */
    public boolean backspace() {
        document.backspace();
        return true;
    }
    
    // Navigation operations
    
    public boolean moveUp() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.UP);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveDown() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.DOWN);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveLeft() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.LEFT);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveRight() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.RIGHT);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveToBeginningOfLine() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.BEGINNING_OF_LINE);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveToEndOfLine() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.END_OF_LINE);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveToTop() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.TOP);
        return commandManager.executeCommand(command);
    }
    
    public boolean moveToBottom() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.BOTTOM);
        return commandManager.executeCommand(command);
    }
    
    public boolean pageUp() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.PAGE_UP);
        return commandManager.executeCommand(command);
    }
    
    public boolean pageDown() {
        NavigationCommand command = new NavigationCommand(document, NavigationCommand.Direction.PAGE_DOWN);
        return commandManager.executeCommand(command);
    }
    
    // Undo/Redo operations
    
    public boolean undo() {
        return commandManager.undo();
    }
    
    public boolean redo() {
        return commandManager.redo();
    }
    
    public boolean canUndo() {
        return commandManager.canUndo();
    }
    
    public boolean canRedo() {
        return commandManager.canRedo();
    }
    
    // Document management
    
    public void setTitle(String title) {
        document.setTitle(title);
    }
    
    public String getTitle() {
        return document.getTitle();
    }
    
    public void clear() {
        document.clear();
        commandManager.clearHistory();
    }
    
    public void loadContent(String content) {
        document.loadContent(content);
        commandManager.clearHistory();
    }
    
    // Getters
    
    public Document getDocument() {
        return document;
    }
    
    public Cursor getCursor() {
        return document.getCursor();
    }
    
    public String getContent() {
        return document.getContent();
    }
    
    public String getTextAroundCursor(int contextLines) {
        return document.getTextAroundCursor(contextLines);
    }
    
    public int getLineCount() {
        return document.getLineCount();
    }
    
    public int getTotalCharacters() {
        return document.getTotalCharacters();
    }
    
    // Statistics and information
    
    public Map<String, Object> getDocumentStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("title", document.getTitle());
        stats.put("lineCount", document.getLineCount());
        stats.put("totalCharacters", document.getTotalCharacters());
        stats.put("cursorPosition", document.getCursor().toString());
        stats.put("lastModified", new Date(document.getLastModified()));
        return stats;
    }
    
    public Map<String, Object> getCommandStats() {
        return commandManager.getStatistics();
    }
    
    public List<String> getRecentCommands(int count) {
        return commandManager.getRecentCommands(count);
    }
    
    // Display methods
    
    public void displayDocument() {
        System.out.println("=== " + document.getTitle() + " ===");
        System.out.println("Cursor: " + document.getCursor());
        System.out.println("Lines: " + document.getLineCount() + ", Characters: " + document.getTotalCharacters());
        System.out.println();
        
        String content = document.getContent();
        if (content.isEmpty()) {
            System.out.println("(Empty document)");
        } else {
            System.out.println(content);
        }
        System.out.println();
    }
    
    public void displayWithCursor() {
        System.out.println("=== " + document.getTitle() + " ===");
        System.out.println("Cursor: " + document.getCursor());
        System.out.println();
        
        String textAroundCursor = document.getTextAroundCursor(3);
        if (textAroundCursor.isEmpty()) {
            System.out.println("(Empty document)");
        } else {
            System.out.println(textAroundCursor);
        }
        System.out.println();
    }
    
    // Utility methods
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void start() {
        this.isRunning = true;
    }
    
    public void stop() {
        this.isRunning = false;
    }
}
