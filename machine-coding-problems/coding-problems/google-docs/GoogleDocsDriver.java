import java.util.*;

/**
 * Driver class for Google Docs-like text editor
 * Provides command-line interface for testing and demonstration
 */
public class GoogleDocsDriver {
    private GoogleDocs googleDocs;
    private Scanner scanner;
    
    public GoogleDocsDriver() {
        this.googleDocs = new GoogleDocs();
        this.scanner = new Scanner(System.in);
    }
    
    public GoogleDocsDriver(String title) {
        this.googleDocs = new GoogleDocs(title);
        this.scanner = new Scanner(System.in);
    }
    
    public void run() {
        System.out.println("=== Google Docs-like Text Editor ===");
        System.out.println("Features: Append, Replace, Navigation, Undo/Redo");
        System.out.println();
        showHelp();
        
        googleDocs.start();
        
        while (googleDocs.isRunning()) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            
            try {
                switch (command) {
                    case "append":
                        handleAppend(parts);
                        break;
                    case "replace":
                        handleReplace(parts);
                        break;
                    case "newline":
                        handleNewLine();
                        break;
                    case "delete":
                        handleDelete();
                        break;
                    case "backspace":
                        handleBackspace();
                        break;
                    case "up":
                        handleMoveUp();
                        break;
                    case "down":
                        handleMoveDown();
                        break;
                    case "left":
                        handleMoveLeft();
                        break;
                    case "right":
                        handleMoveRight();
                        break;
                    case "home":
                        handleMoveToBeginning();
                        break;
                    case "end":
                        handleMoveToEnd();
                        break;
                    case "top":
                        handleMoveToTop();
                        break;
                    case "bottom":
                        handleMoveToBottom();
                        break;
                    case "pgup":
                        handlePageUp();
                        break;
                    case "pgdown":
                        handlePageDown();
                        break;
                    case "undo":
                        handleUndo();
                        break;
                    case "redo":
                        handleRedo();
                        break;
                    case "show":
                        handleShow();
                        break;
                    case "showcursor":
                        handleShowCursor();
                        break;
                    case "stats":
                        handleStats();
                        break;
                    case "clear":
                        handleClear();
                        break;
                    case "load":
                        handleLoad(parts);
                        break;
                    case "title":
                        handleTitle(parts);
                        break;
                    case "help":
                        showHelp();
                        break;
                    case "exit":
                        System.out.println("Goodbye!");
                        googleDocs.stop();
                        return;
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    // Command handlers
    
    private void handleAppend(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: append <text>");
            return;
        }
        
        String text = parts[1];
        boolean success = googleDocs.append(text);
        if (success) {
            System.out.println("Text appended: \"" + text + "\"");
        } else {
            System.out.println("Failed to append text");
        }
    }
    
    private void handleReplace(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: replace <character>");
            return;
        }
        
        String newText = parts[1];
        if (newText.length() != 1) {
            System.out.println("Replace command only accepts single character");
            return;
        }
        
        boolean success = googleDocs.replace(newText);
        if (success) {
            System.out.println("Character replaced with: \"" + newText + "\"");
        } else {
            System.out.println("Failed to replace character");
        }
    }
    
    private void handleNewLine() {
        boolean success = googleDocs.insertNewLine();
        if (success) {
            System.out.println("New line inserted");
        } else {
            System.out.println("Failed to insert new line");
        }
    }
    
    private void handleDelete() {
        boolean success = googleDocs.delete();
        if (success) {
            System.out.println("Character deleted");
        } else {
            System.out.println("Nothing to delete");
        }
    }
    
    private void handleBackspace() {
        boolean success = googleDocs.backspace();
        if (success) {
            System.out.println("Character backspaced");
        } else {
            System.out.println("Nothing to backspace");
        }
    }
    
    // Navigation handlers
    
    private void handleMoveUp() {
        boolean success = googleDocs.moveUp();
        System.out.println("Cursor moved up: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveDown() {
        boolean success = googleDocs.moveDown();
        System.out.println("Cursor moved down: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveLeft() {
        boolean success = googleDocs.moveLeft();
        System.out.println("Cursor moved left: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveRight() {
        boolean success = googleDocs.moveRight();
        System.out.println("Cursor moved right: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveToBeginning() {
        boolean success = googleDocs.moveToBeginningOfLine();
        System.out.println("Cursor moved to beginning of line: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveToEnd() {
        boolean success = googleDocs.moveToEndOfLine();
        System.out.println("Cursor moved to end of line: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveToTop() {
        boolean success = googleDocs.moveToTop();
        System.out.println("Cursor moved to top: " + (success ? "Success" : "Failed"));
    }
    
    private void handleMoveToBottom() {
        boolean success = googleDocs.moveToBottom();
        System.out.println("Cursor moved to bottom: " + (success ? "Success" : "Failed"));
    }
    
    private void handlePageUp() {
        boolean success = googleDocs.pageUp();
        System.out.println("Cursor moved page up: " + (success ? "Success" : "Failed"));
    }
    
    private void handlePageDown() {
        boolean success = googleDocs.pageDown();
        System.out.println("Cursor moved page down: " + (success ? "Success" : "Failed"));
    }
    
    // Undo/Redo handlers
    
    private void handleUndo() {
        boolean success = googleDocs.undo();
        if (success) {
            System.out.println("Command undone");
        } else {
            System.out.println("Nothing to undo");
        }
    }
    
    private void handleRedo() {
        boolean success = googleDocs.redo();
        if (success) {
            System.out.println("Command redone");
        } else {
            System.out.println("Nothing to redo");
        }
    }
    
    // Display handlers
    
    private void handleShow() {
        googleDocs.displayDocument();
    }
    
    private void handleShowCursor() {
        googleDocs.displayWithCursor();
    }
    
    private void handleStats() {
        Map<String, Object> docStats = googleDocs.getDocumentStats();
        Map<String, Object> cmdStats = googleDocs.getCommandStats();
        
        System.out.println("=== Document Statistics ===");
        System.out.println("Title: " + docStats.get("title"));
        System.out.println("Lines: " + docStats.get("lineCount"));
        System.out.println("Characters: " + docStats.get("totalCharacters"));
        System.out.println("Cursor: " + docStats.get("cursorPosition"));
        System.out.println("Last Modified: " + docStats.get("lastModified"));
        
        System.out.println("\n=== Command Statistics ===");
        System.out.println("Total Commands: " + cmdStats.get("totalCommands"));
        System.out.println("Can Undo: " + cmdStats.get("canUndo"));
        System.out.println("Can Redo: " + cmdStats.get("canRedo"));
        
        @SuppressWarnings("unchecked")
        Map<String, Integer> commandTypes = (Map<String, Integer>) cmdStats.get("commandTypes");
        if (commandTypes != null && !commandTypes.isEmpty()) {
            System.out.println("\nCommand Types:");
            for (Map.Entry<String, Integer> entry : commandTypes.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }
        }
        
        List<String> recentCommands = googleDocs.getRecentCommands(5);
        if (!recentCommands.isEmpty()) {
            System.out.println("\nRecent Commands:");
            for (String cmd : recentCommands) {
                System.out.println("  " + cmd);
            }
        }
    }
    
    private void handleClear() {
        googleDocs.clear();
        System.out.println("Document cleared");
    }
    
    private void handleLoad(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: load <content>");
            return;
        }
        
        String content = parts[1];
        googleDocs.loadContent(content);
        System.out.println("Content loaded");
    }
    
    private void handleTitle(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: title <new_title>");
            return;
        }
        
        String title = parts[1];
        googleDocs.setTitle(title);
        System.out.println("Title set to: " + title);
    }
    
    private void showHelp() {
        System.out.println("=== Available Commands ===");
        System.out.println();
        System.out.println("Text Operations:");
        System.out.println("  append <text> - Append text at cursor position");
        System.out.println("  replace <char> - Replace character at cursor position");
        System.out.println("  newline - Insert new line at cursor position");
        System.out.println("  delete - Delete character at cursor position");
        System.out.println("  backspace - Delete character before cursor");
        System.out.println();
        System.out.println("Navigation:");
        System.out.println("  up - Move cursor up");
        System.out.println("  down - Move cursor down");
        System.out.println("  left - Move cursor left");
        System.out.println("  right - Move cursor right");
        System.out.println("  home - Move to beginning of line");
        System.out.println("  end - Move to end of line");
        System.out.println("  top - Move to top of document");
        System.out.println("  bottom - Move to bottom of document");
        System.out.println("  pgup - Page up");
        System.out.println("  pgdown - Page down");
        System.out.println();
        System.out.println("Undo/Redo:");
        System.out.println("  undo - Undo last command");
        System.out.println("  redo - Redo last undone command");
        System.out.println();
        System.out.println("Display:");
        System.out.println("  show - Show full document");
        System.out.println("  showcursor - Show document with cursor position");
        System.out.println("  stats - Show document and command statistics");
        System.out.println();
        System.out.println("Document Management:");
        System.out.println("  clear - Clear document");
        System.out.println("  load <content> - Load content into document");
        System.out.println("  title <name> - Set document title");
        System.out.println();
        System.out.println("Other:");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Exit program");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  append Hello World");
        System.out.println("  replace X");
        System.out.println("  right right right");
        System.out.println("  undo");
        System.out.println("  show");
    }
    
    public static void main(String[] args) {
        GoogleDocsDriver driver = new GoogleDocsDriver();
        driver.run();
    }
}
