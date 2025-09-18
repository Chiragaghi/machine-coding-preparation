import java.util.*;

/**
 * Manages command execution, undo, and redo functionality
 * Implements Command Pattern with history tracking
 */
public class CommandManager {
    private final List<Command> commandHistory;
    private final List<Command> redoStack;
    private int currentPosition;

    public CommandManager() {
        this.commandHistory = new ArrayList<>();
        this.redoStack = new ArrayList<>();
        this.currentPosition = -1;
    }

    /**
     * Execute a command and add to history
     * @param command The command to execute
     * @return true if command executed successfully
     */
    public boolean executeCommand(Command command) {
        if (command == null) {
            return false;
        }

        boolean success = command.execute();
        if (success) {
            // Clear redo stack when new command is executed
            redoStack.clear();

            // Remove any commands after current position
            if (currentPosition < commandHistory.size() - 1) {
                commandHistory.subList(currentPosition + 1, commandHistory.size()).clear();
            }

            // Add command to history
            commandHistory.add(command);
            currentPosition = commandHistory.size() - 1;

            // Limit history size to prevent memory issues
            if (commandHistory.size() > 100) {
                commandHistory.remove(0);
                currentPosition--;
            }
        }

        return success;
    }

    /**
     * Undo the last command
     * @return true if undo was successful
     */
    public boolean undo() {
        if (currentPosition < 0 || currentPosition >= commandHistory.size()) {
            return false;
        }

        Command command = commandHistory.get(currentPosition);
        boolean success = command.undo();

        if (success) {
            // Move command to redo stack
            redoStack.add(command);
            currentPosition--;
        }

        return success;
    }

    /**
     * Redo the last undone command
     * @return true if redo was successful
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }

        Command command = redoStack.remove(redoStack.size() - 1);
        boolean success = command.execute();

        if (success) {
            commandHistory.add(command);
            currentPosition = commandHistory.size() - 1;
        } else {
            // If redo failed, put command back in redo stack
            redoStack.add(command);
        }

        return success;
    }

    /**
     * Check if undo is available
     * @return true if undo is possible
     */
    public boolean canUndo() {
        return currentPosition >= 0;
    }

    /**
     * Check if redo is available
     * @return true if redo is possible
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Get the last executed command
     * @return Last command or null if none
     */
    public Command getLastCommand() {
        if (currentPosition >= 0 && currentPosition < commandHistory.size()) {
            return commandHistory.get(currentPosition);
        }
        return null;
    }

    /**
     * Get command history
     * @return List of all commands
     */
    public List<Command> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }

    /**
     * Clear all command history
     */
    public void clearHistory() {
        commandHistory.clear();
        redoStack.clear();
        currentPosition = -1;
    }

    /**
     * Get statistics about command usage
     * @return Map with command statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCommands", commandHistory.size());
        stats.put("canUndo", canUndo());
        stats.put("canRedo", canRedo());
        stats.put("currentPosition", currentPosition);
        stats.put("redoStackSize", redoStack.size());

        // Count command types
        Map<String, Integer> commandTypes = new HashMap<>();
        for (Command command : commandHistory) {
            String type = command.getClass().getSimpleName();
            commandTypes.put(type, commandTypes.getOrDefault(type, 0) + 1);
        }
        stats.put("commandTypes", commandTypes);

        return stats;
    }

    /**
     * Get recent commands for display
     * @param count Number of recent commands to return
     * @return List of recent commands
     */
    public List<String> getRecentCommands(int count) {
        List<String> recent = new ArrayList<>();
        int start = Math.max(0, commandHistory.size() - count);

        for (int i = start; i < commandHistory.size(); i++) {
            Command command = commandHistory.get(i);
            recent.add((i + 1) + ". " + command.getDescription());
        }

        return recent;
    }
}
