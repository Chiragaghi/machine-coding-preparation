import java.util.*;

/**
 * Comprehensive test suite for Google Docs-like text editor
 */
public class TestGoogleDocs {
    public static void main(String[] args) {
        System.out.println("=== Google Docs Test Suite ===\n");
        
        // Test 1: Basic Text Operations
        System.out.println("=== Test 1: Basic Text Operations ===");
        testBasicTextOperations();
        
        // Test 2: Cursor Navigation
        System.out.println("=== Test 2: Cursor Navigation ===");
        testCursorNavigation();
        
        // Test 3: Page Navigation
        System.out.println("=== Test 3: Page Navigation ===");
        testPageNavigation();
        
        // Test 4: Undo/Redo Functionality
        System.out.println("=== Test 4: Undo/Redo Functionality ===");
        testUndoRedo();
        
        // Test 5: Complex Document Operations
        System.out.println("=== Test 5: Complex Document Operations ===");
        testComplexOperations();
        
        // Test 6: Statistics and Monitoring
        System.out.println("=== Test 6: Statistics and Monitoring ===");
        testStatistics();
        
        System.out.println("=== All Tests Completed Successfully! ===");
    }
    
    private static void testBasicTextOperations() {
        GoogleDocs docs = new GoogleDocs("Test Document");
        
        System.out.println("Testing append operation:");
        docs.append("Hello");
        docs.append(" ");
        docs.append("World");
        docs.append("!");
        System.out.println("Content: \"" + docs.getContent() + "\"");
        System.out.println("Cursor: " + docs.getCursor());
        
        System.out.println("\nTesting replace operation:");
        docs.moveLeft(); // Move to '!'
        docs.replace("?");
        System.out.println("Content: \"" + docs.getContent() + "\"");
        
        System.out.println("\nTesting new line:");
        docs.moveToBeginningOfLine();
        docs.insertNewLine();
        docs.append("This is a new line");
        System.out.println("Content: \"" + docs.getContent() + "\"");
        
        System.out.println();
    }
    
    private static void testCursorNavigation() {
        GoogleDocs docs = new GoogleDocs("Navigation Test");
        
        // Create a multi-line document
        docs.append("Line 1: Hello World");
        docs.insertNewLine();
        docs.append("Line 2: This is a test");
        docs.insertNewLine();
        docs.append("Line 3: Cursor navigation");
        
        System.out.println("Initial document:");
        docs.displayWithCursor();
        
        System.out.println("Testing arrow navigation:");
        
        // Move right
        for (int i = 0; i < 5; i++) {
            docs.moveRight();
        }
        System.out.println("After 5 right moves: " + docs.getCursor());
        
        // Move down
        docs.moveDown();
        System.out.println("After 1 down move: " + docs.getCursor());
        
        // Move left
        for (int i = 0; i < 3; i++) {
            docs.moveLeft();
        }
        System.out.println("After 3 left moves: " + docs.getCursor());
        
        // Move up
        docs.moveUp();
        System.out.println("After 1 up move: " + docs.getCursor());
        
        System.out.println("\nTesting line navigation:");
        docs.moveToBeginningOfLine();
        System.out.println("Beginning of line: " + docs.getCursor());
        
        docs.moveToEndOfLine();
        System.out.println("End of line: " + docs.getCursor());
        
        docs.moveToTop();
        System.out.println("Top of document: " + docs.getCursor());
        
        docs.moveToBottom();
        System.out.println("Bottom of document: " + docs.getCursor());
        
        System.out.println();
    }
    
    private static void testPageNavigation() {
        GoogleDocs docs = new GoogleDocs("Page Navigation Test");
        
        // Create a document with many lines
        for (int i = 1; i <= 25; i++) {
            docs.append("Line " + i + ": This is line number " + i);
            if (i < 25) {
                docs.insertNewLine();
            }
        }
        
        System.out.println("Created document with 25 lines");
        System.out.println("Current cursor: " + docs.getCursor());
        
        // Test page down
        docs.pageDown();
        System.out.println("After page down: " + docs.getCursor());
        
        docs.pageDown();
        System.out.println("After another page down: " + docs.getCursor());
        
        // Test page up
        docs.pageUp();
        System.out.println("After page up: " + docs.getCursor());
        
        docs.pageUp();
        System.out.println("After another page up: " + docs.getCursor());
        
        System.out.println();
    }
    
    private static void testUndoRedo() {
        GoogleDocs docs = new GoogleDocs("Undo/Redo Test");
        
        System.out.println("Testing undo/redo functionality:");
        
        // Perform some operations
        docs.append("Hello");
        docs.append(" ");
        docs.append("World");
        System.out.println("After append operations: \"" + docs.getContent() + "\"");
        
        // Test undo
        System.out.println("Can undo: " + docs.canUndo());
        docs.undo();
        System.out.println("After undo: \"" + docs.getContent() + "\"");
        
        docs.undo();
        System.out.println("After another undo: \"" + docs.getContent() + "\"");
        
        // Test redo
        System.out.println("Can redo: " + docs.canRedo());
        docs.redo();
        System.out.println("After redo: \"" + docs.getContent() + "\"");
        
        docs.redo();
        System.out.println("After another redo: \"" + docs.getContent() + "\"");
        
        // Test navigation undo/redo
        docs.moveRight();
        docs.moveRight();
        System.out.println("After navigation: " + docs.getCursor());
        
        docs.undo();
        System.out.println("After navigation undo: " + docs.getCursor());
        
        docs.redo();
        System.out.println("After navigation redo: " + docs.getCursor());
        
        System.out.println();
    }
    
    private static void testComplexOperations() {
        GoogleDocs docs = new GoogleDocs("Complex Operations Test");
        
        System.out.println("Testing complex document operations:");
        
        // Create a paragraph
        docs.append("This is a sample document for testing.");
        docs.insertNewLine();
        docs.append("It contains multiple lines of text.");
        docs.insertNewLine();
        docs.append("We will test various operations on it.");
        
        System.out.println("Initial document:");
        docs.displayWithCursor();
        
        // Move to middle of first line and insert text
        docs.moveToTop();
        for (int i = 0; i < 10; i++) {
            docs.moveRight();
        }
        docs.append(" wonderful");
        System.out.println("After inserting 'wonderful':");
        docs.displayWithCursor();
        
        // Move to second line and replace text
        docs.moveDown();
        docs.moveToBeginningOfLine();
        for (int i = 0; i < 3; i++) {
            docs.moveRight();
        }
        docs.replace("X");
        System.out.println("After replacing 'I' with 'X':");
        docs.displayWithCursor();
        
        // Test backspace
        docs.moveRight();
        docs.backspace();
        System.out.println("After backspace:");
        docs.displayWithCursor();
        
        // Test delete
        docs.moveLeft();
        docs.delete();
        System.out.println("After delete:");
        docs.displayWithCursor();
        
        System.out.println();
    }
    
    private static void testStatistics() {
        GoogleDocs docs = new GoogleDocs("Statistics Test");
        
        System.out.println("Testing statistics and monitoring:");
        
        // Perform various operations
        docs.append("Hello World");
        docs.insertNewLine();
        docs.append("This is a test");
        docs.moveUp();
        docs.moveRight();
        docs.moveRight();
        docs.append("ing");
        docs.moveDown();
        docs.moveToEndOfLine();
        docs.append(" document");
        
        // Show document statistics
        Map<String, Object> docStats = docs.getDocumentStats();
        System.out.println("Document Statistics:");
        System.out.println("  Title: " + docStats.get("title"));
        System.out.println("  Lines: " + docStats.get("lineCount"));
        System.out.println("  Characters: " + docStats.get("totalCharacters"));
        System.out.println("  Cursor: " + docStats.get("cursorPosition"));
        
        // Show command statistics
        Map<String, Object> cmdStats = docs.getCommandStats();
        System.out.println("\nCommand Statistics:");
        System.out.println("  Total Commands: " + cmdStats.get("totalCommands"));
        System.out.println("  Can Undo: " + cmdStats.get("canUndo"));
        System.out.println("  Can Redo: " + cmdStats.get("canRedo"));
        
        @SuppressWarnings("unchecked")
        Map<String, Integer> commandTypes = (Map<String, Integer>) cmdStats.get("commandTypes");
        if (commandTypes != null) {
            System.out.println("  Command Types:");
            for (Map.Entry<String, Integer> entry : commandTypes.entrySet()) {
                System.out.println("    " + entry.getKey() + ": " + entry.getValue());
            }
        }
        
        // Show recent commands
        List<String> recentCommands = docs.getRecentCommands(5);
        System.out.println("\nRecent Commands:");
        for (String cmd : recentCommands) {
            System.out.println("  " + cmd);
        }
        
        System.out.println("\nFinal document:");
        docs.displayDocument();
        
        System.out.println();
    }
}
