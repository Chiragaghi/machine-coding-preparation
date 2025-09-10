# Tic-Tac-Toe Game

## Problem Statement
Design a Tic-Tac-Toe game that supports:
- Two players (Human vs Human, Human vs AI)
- Different difficulty levels for AI
- Game state management
- Win/draw detection
- Game history and statistics

## Requirements
1. **Game Board**: 3x3 grid for playing
2. **Players**: Support for human and AI players
3. **AI Difficulty**: Easy, Medium, Hard levels
4. **Game States**: Playing, Won, Draw, Game Over
5. **Move Validation**: Check for valid moves
6. **Win Detection**: Check rows, columns, diagonals

## Design Patterns Used
- **Strategy Pattern**: Different AI difficulty strategies
- **State Pattern**: Game state management
- **Observer Pattern**: Notify about game events
- **Factory Pattern**: Create different player types

## Classes Design
```
TicTacToeGame
├── Board
├── Player
│   ├── HumanPlayer
│   └── AIPlayer
├── GameState
├── Move
├── AIDifficultyStrategy
└── GameManager
```

## Key Methods
- `makeMove(int row, int col) -> boolean`
- `checkWinner() -> Player`
- `isBoardFull() -> boolean`
- `getAvailableMoves() -> List<Move>`
- `resetGame()`
