import java.util.*;

/**
 * Represents a document with text content and cursor management
 */
public class Document {
    private List<StringBuilder> lines;
    private Cursor cursor;
    private String title;
    private long lastModified;
    
    public Document(String title) {
        this.title = title;
        this.lines = new ArrayList<>();
        this.cursor = new Cursor();
        this.lastModified = System.currentTimeMillis();
        
        // Initialize with empty line
        lines.add(new StringBuilder());
        updateCursorBounds();
    }
    
    public Document() {
        this("Untitled Document");
    }
    
    // Getters
    public String getTitle() { return title; }
    public Cursor getCursor() { return cursor; }
    public long getLastModified() { return lastModified; }
    public int getLineCount() { return lines.size(); }
    public int getTotalCharacters() {
        return lines.stream().mapToInt(StringBuilder::length).sum();
    }
    
    // Setters
    public void setTitle(String title) {
        this.title = title;
        updateLastModified();
    }
    
    // Text operations
    
    /**
     * Append text at current cursor position
     */
    public void append(String text) {
        if (text == null || text.isEmpty()) return;
        
        StringBuilder currentLine = lines.get(cursor.getRow());
        
        // Ensure cursor position is within line bounds
        int col = Math.min(cursor.getCol(), currentLine.length());
        
        // Insert text at cursor position
        currentLine.insert(col, text);
        
        // Move cursor to end of inserted text
        cursor.setCol(col + text.length());
        
        updateLastModified();
        updateCursorBounds();
    }
    
    /**
     * Replace text at current cursor position
     */
    public void replace(String newText) {
        if (newText == null) return;
        
        StringBuilder currentLine = lines.get(cursor.getRow());
        
        // Replace character at cursor position
        if (cursor.getCol() < currentLine.length()) {
            currentLine.setCharAt(cursor.getCol(), newText.charAt(0));
        } else {
            // If at end of line, append
            append(newText);
            return;
        }
        
        updateLastModified();
    }
    
    /**
     * Insert a new line at current cursor position
     */
    public void insertNewLine() {
        StringBuilder currentLine = lines.get(cursor.getRow());
        String remainingText = currentLine.substring(cursor.getCol());
        
        // Truncate current line at cursor position
        currentLine.setLength(cursor.getCol());
        
        // Insert new line
        lines.add(cursor.getRow() + 1, new StringBuilder(remainingText));
        
        // Move cursor to beginning of new line
        cursor.setRow(cursor.getRow() + 1);
        cursor.setCol(0);
        
        updateLastModified();
        updateCursorBounds();
    }
    
    /**
     * Delete character at cursor position
     */
    public void delete() {
        StringBuilder currentLine = lines.get(cursor.getRow());
        
        if (cursor.getCol() < currentLine.length()) {
            // Delete character at cursor
            currentLine.deleteCharAt(cursor.getCol());
        } else if (cursor.getRow() < lines.size() - 1) {
            // Merge with next line
            StringBuilder nextLine = lines.get(cursor.getRow() + 1);
            currentLine.append(nextLine);
            lines.remove(cursor.getRow() + 1);
        }
        
        updateLastModified();
        updateCursorBounds();
    }
    
    /**
     * Backspace - delete character before cursor
     */
    public void backspace() {
        if (cursor.getCol() > 0) {
            // Move cursor left and delete
            cursor.moveLeft();
            delete();
        } else if (cursor.getRow() > 0) {
            // Merge with previous line
            StringBuilder currentLine = lines.get(cursor.getRow());
            StringBuilder prevLine = lines.get(cursor.getRow() - 1);
            
            int prevLineLength = prevLine.length();
            prevLine.append(currentLine);
            lines.remove(cursor.getRow());
            
            cursor.setRow(cursor.getRow() - 1);
            cursor.setCol(prevLineLength);
        }
        
        updateLastModified();
        updateCursorBounds();
    }
    
    // Cursor navigation
    
    public void moveCursorUp() {
        cursor.moveUp();
    }
    
    public void moveCursorDown() {
        cursor.moveDown();
    }
    
    public void moveCursorLeft() {
        cursor.moveLeft();
    }
    
    public void moveCursorRight() {
        cursor.moveRight();
    }
    
    public void moveCursorToBeginning() {
        cursor.moveToBeginningOfLine();
    }
    
    public void moveCursorToEnd() {
        cursor.moveToEndOfLine();
    }
    
    public void moveCursorToTop() {
        cursor.moveToTop();
    }
    
    public void moveCursorToBottom() {
        cursor.moveToBottom();
    }
    
    public void pageUp() {
        cursor.pageUp();
    }
    
    public void pageDown() {
        cursor.pageDown();
    }
    
    // Utility methods
    
    /**
     * Get text content as a single string
     */
    public String getContent() {
        StringBuilder content = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            content.append(lines.get(i));
            if (i < lines.size() - 1) {
                content.append('\n');
            }
        }
        return content.toString();
    }
    
    /**
     * Get specific line
     */
    public String getLine(int lineNumber) {
        if (lineNumber >= 0 && lineNumber < lines.size()) {
            return lines.get(lineNumber).toString();
        }
        return "";
    }
    
    /**
     * Get text around cursor for display
     */
    public String getTextAroundCursor(int contextLines) {
        StringBuilder result = new StringBuilder();
        int startRow = Math.max(0, cursor.getRow() - contextLines);
        int endRow = Math.min(lines.size() - 1, cursor.getRow() + contextLines);
        
        for (int i = startRow; i <= endRow; i++) {
            String line = lines.get(i).toString();
            if (i == cursor.getRow()) {
                // Highlight current line
                result.append("> ").append(line).append("\n");
                // Show cursor position
                String spaces = new String(new char[cursor.getCol()]).replace('\0', ' ');
                String cursorLine = "  " + spaces + "^";
                result.append(cursorLine).append("\n");
            } else {
                result.append("  ").append(line).append("\n");
            }
        }
        
        return result.toString();
    }
    
    /**
     * Clear all content
     */
    public void clear() {
        lines.clear();
        lines.add(new StringBuilder());
        cursor.setPosition(0, 0);
        updateLastModified();
        updateCursorBounds();
    }
    
    /**
     * Load content from string
     */
    public void loadContent(String content) {
        clear();
        if (content != null && !content.isEmpty()) {
            String[] contentLines = content.split("\n", -1);
            lines.clear();
            for (String line : contentLines) {
                lines.add(new StringBuilder(line));
            }
        }
        updateCursorBounds();
        updateLastModified();
    }
    
    // Private helper methods
    
    private void updateLastModified() {
        this.lastModified = System.currentTimeMillis();
    }
    
    private void updateCursorBounds() {
        int maxRow = Math.max(0, lines.size() - 1);
        int maxCol = 0;
        
        for (StringBuilder line : lines) {
            maxCol = Math.max(maxCol, line.length());
        }
        
        cursor.updateMaxBounds(maxRow, maxCol);
    }
    
    @Override
    public String toString() {
        return "Document{" +
                "title='" + title + '\'' +
                ", lines=" + lines.size() +
                ", cursor=" + cursor +
                ", lastModified=" + new Date(lastModified) +
                '}';
    }
}
