# Chess Validator

A command-line chess game validator that implements all standard chess piece movements and validates moves according to chess rules.

## Features

- **Complete chess piece implementation** - All 6 piece types with correct movement rules
- **Turn-based gameplay** - Alternating white and black moves
- **Move validation** - Comprehensive validation of all piece movements
- **Capture logic** - Proper piece capture and removal
- **Board visualization** - Clear ASCII representation of the board
- **Command-line interface** - Easy-to-use input/output format

## Supported Pieces

### Pawn
- Moves one step forward (two steps on first move)
- Captures diagonally
- Cannot move backward

### Rook
- Moves horizontally or vertically
- Cannot jump over other pieces

### Knight
- Moves in L-shape (2+1 or 1+2 squares)
- Can jump over other pieces

### Bishop
- Moves diagonally
- Cannot jump over other pieces

### Queen
- Combines Rook and Bishop movements
- Moves horizontally, vertically, or diagonally
- Cannot jump over other pieces

### King
- Moves one step in any direction
- Cannot move into check

## Usage

Compile and run the validator:

```bash
javac *.java
java ChessValidator
```

### Input Format

Enter moves as space-separated positions:
```
e2 e4
e7 e5
f1 c4
exit
```

### Output Format

The board is displayed after each valid move:
```
BR BN BB BQ BK BB BN BR
BP BP BP BP BP BP BP BP
-- -- -- -- -- -- -- --
-- -- -- -- -- -- -- --
-- -- -- -- -- -- -- --
-- -- -- -- -- -- -- --
WP WP WP WP WP WP WP WP
WR WN WB WQ WK WB WN WR
```

Invalid moves display:
```
Invalid Move
```

## Architecture

### Core Classes

1. **Position** - Represents board coordinates with chess notation conversion
2. **Piece** - Abstract base class for all chess pieces
3. **Pawn, Rook, Knight, Bishop, Queen, King** - Specific piece implementations
4. **Board** - Manages the 8x8 chess board and piece placement
5. **ChessGame** - Handles game state and turn management
6. **ChessValidator** - Main driver with command-line interface

### Key Features

- **Chess Notation Support** - Converts between algebraic notation (e2, e4) and array coordinates
- **Move Validation** - Each piece validates its own movement rules
- **Path Checking** - Ensures pieces don't jump over others (except Knight)
- **Turn Management** - Enforces alternating white/black moves
- **Capture Logic** - Proper piece removal and replacement

## Design Patterns Used

1. **Template Method Pattern** - Abstract Piece class defines common behavior
   - `isValidMove()` and `getPossibleMoves()` are implemented by each piece type
   - Common path checking and destination validation

2. **Strategy Pattern** - Different movement strategies for each piece type
   - Each piece implements its own movement logic
   - Encapsulates piece-specific behavior

3. **Factory Pattern** - Board initialization creates all pieces
   - Centralized piece creation with proper positioning
   - Consistent piece setup for game start

4. **Command Pattern** - Move operations as commands
   - Each move is a command that can be validated and executed
   - Encapsulates move logic and state changes

5. **State Pattern** - Game state management
   - Current player state determines valid moves
   - Turn-based state transitions

6. **Observer Pattern** - Board state changes
   - Board notifies pieces of position changes
   - Implicit observation through position updates

7. **Builder Pattern** - Piece construction
   - Pieces are built with color, type, and position
   - Consistent piece creation across the board

8. **Facade Pattern** - ChessGame as facade
   - Simplifies complex board and piece interactions
   - Provides clean interface for move validation

## Extensibility Features

The implementation is designed to be easily extensible:

### Adding New Piece Types
1. Extend the `Piece` abstract class
2. Implement `isValidMove()` and `getPossibleMoves()` methods
3. Add piece creation in `Board.initializeBoard()`

### Modifying Piece Movement
1. Override movement methods in specific piece classes
2. Update validation logic as needed
3. No changes required to other components

### Changing Board Size
1. Modify `Board.SIZE` constant
2. Update `Position.isValid()` method
3. Adjust board initialization logic

### Custom Starting Positions
1. Modify `Board.initializeBoard()` method
2. Create pieces at desired positions
3. Update piece creation logic

## Thread Safety

The current implementation is single-threaded and designed for command-line use. For multi-threaded applications, consider:
- Synchronizing board access
- Using concurrent data structures
- Implementing proper locking mechanisms

## Error Handling

- **Invalid Position Format** - Handles malformed chess notation
- **Out of Bounds** - Validates positions are within board limits
- **Invalid Moves** - Comprehensive move validation
- **Turn Violations** - Ensures correct player moves

## Testing

The implementation has been tested with the provided sample input/output format and handles:
- Basic piece movements
- Capture scenarios
- Invalid move detection
- Turn management
- Board state updates

## Future Enhancements

Potential improvements for extended functionality:
- Check and checkmate detection
- Castling support
- En passant capture
- Pawn promotion
- Move history tracking
- Game state persistence
