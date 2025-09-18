# Google Docs-like Text Editor

A simplified implementation of a text editor similar to Google Docs, featuring text operations, cursor navigation, and undo/redo functionality.

## Features

### Core Text Operations
- **Append**: Add text at current cursor position
- **Replace**: Replace character at cursor position
- **New Line**: Insert new line at cursor position
- **Delete**: Delete character at cursor position
- **Backspace**: Delete character before cursor

### Cursor Navigation
- **Arrow Keys**: Move cursor up, down, left, right
- **Line Navigation**: Move to beginning/end of line
- **Document Navigation**: Move to top/bottom of document
- **Page Navigation**: Page up/page down (10 lines per page)

### Advanced Features
- **Undo/Redo**: Full command history with undo/redo support
- **Command Pattern**: Clean separation of operations
- **Statistics**: Document and command usage statistics
- **Real-time Cursor Tracking**: Visual cursor position display

## Architecture

### Design Patterns Used

1. **Command Pattern**: All operations are encapsulated as commands for undo/redo
2. **Strategy Pattern**: Different navigation strategies
3. **Builder Pattern**: For document construction
4. **Observer Pattern**: For cursor position tracking

### Core Classes

- **`Document`**: Main document with text content and line management
- **`Cursor`**: Cursor position tracking with navigation methods
- **`Command`**: Interface for all operations
- **`CommandManager`**: Manages command history and undo/redo
- **`GoogleDocs`**: Main editor integrating all components

### Data Structures

- **`List<StringBuilder>`**: Efficient line-based text storage
- **`Queue<Command>`**: Command history for undo/redo
- **`Stack<Command>`**: Redo stack for redo operations

## Usage

### Compile and Run
```bash
# Compile all classes
javac *.java

# Run interactive mode
java GoogleDocsDriver

# Run test suite
java TestGoogleDocs
```

### Example Commands
```bash
# Text operations
append Hello World
replace X
newline
delete
backspace

# Navigation
up down left right
home end top bottom
pgup pgdown

# Undo/Redo
undo
redo

# Display
show
showcursor
stats
```

## API Examples

### Basic Usage
```java
// Create document
GoogleDocs docs = new GoogleDocs("My Document");

// Append text
docs.append("Hello World");

// Navigate cursor
docs.moveRight();
docs.moveDown();

// Replace character
docs.replace("X");

// Undo operation
docs.undo();
```

### Advanced Usage
```java
// Create document with title
GoogleDocs docs = new GoogleDocs("Test Document");

// Perform multiple operations
docs.append("Line 1");
docs.insertNewLine();
docs.append("Line 2");

// Navigate and edit
docs.moveUp();
docs.moveToEndOfLine();
docs.append(" - Modified");

// Check statistics
Map<String, Object> stats = docs.getDocumentStats();
System.out.println("Lines: " + stats.get("lineCount"));
```

## Key Features for Machine Coding

### Text Operations
- **Append**: Insert text at cursor position
- **Replace**: Replace single character at cursor
- **New Line**: Insert line break
- **Delete/Backspace**: Remove characters

### Cursor Navigation
- **Arrow Keys**: 4-directional movement
- **Line Navigation**: Beginning/end of line
- **Document Navigation**: Top/bottom of document
- **Page Navigation**: 10-line page up/down

### Undo/Redo System
- **Command History**: Tracks all operations
- **Undo**: Reverse last operation
- **Redo**: Restore undone operation
- **History Limit**: Prevents memory issues

## Performance Characteristics

- **Text Storage**: O(n) where n = total characters
- **Cursor Movement**: O(1) for most operations
- **Undo/Redo**: O(1) for execute/undo
- **Memory Usage**: O(n) for document + O(k) for history

## Test Coverage

The test suite covers:
- ✅ Basic text operations (append, replace, delete)
- ✅ Cursor navigation (arrows, line, document)
- ✅ Page navigation (page up/down)
- ✅ Undo/redo functionality
- ✅ Complex document operations
- ✅ Statistics and monitoring
- ✅ Edge cases and error handling

## Real-world Applications

- **Text Editors**: Basic text editing functionality
- **Code Editors**: Cursor navigation and text operations
- **Document Processors**: Word processing features
- **Collaborative Editing**: Real-time text editing
- **Command-line Tools**: Text manipulation utilities

## Extensibility

The system is designed to be easily extensible:
- **New Commands**: Implement `Command` interface
- **New Navigation**: Add to `NavigationCommand.Direction`
- **Persistence**: Save/load document state
- **Collaborative Features**: Multi-user editing
- **Rich Text**: Formatting and styling
- **Plugins**: Extensible command system

## Machine Coding Interview Tips

1. **Start Simple**: Begin with basic text operations
2. **Add Navigation**: Implement cursor movement
3. **Use Design Patterns**: Command pattern for undo/redo
4. **Handle Edge Cases**: Empty documents, boundary conditions
5. **Optimize**: Efficient data structures and algorithms
6. **Test Thoroughly**: Comprehensive test coverage

## Command Reference

### Text Operations
- `append <text>` - Append text at cursor
- `replace <char>` - Replace character at cursor
- `newline` - Insert new line
- `delete` - Delete character at cursor
- `backspace` - Delete character before cursor

### Navigation
- `up` - Move cursor up
- `down` - Move cursor down
- `left` - Move cursor left
- `right` - Move cursor right
- `home` - Move to beginning of line
- `end` - Move to end of line
- `top` - Move to top of document
- `bottom` - Move to bottom of document
- `pgup` - Page up
- `pgdown` - Page down

### Undo/Redo
- `undo` - Undo last command
- `redo` - Redo last undone command

### Display
- `show` - Show full document
- `showcursor` - Show document with cursor
- `stats` - Show statistics

### Document Management
- `clear` - Clear document
- `load <content>` - Load content
- `title <name>` - Set title
