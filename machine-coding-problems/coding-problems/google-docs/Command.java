/**
 * Command interface for document operations
 * Implements Command Pattern for undo/redo functionality
 */
public interface Command {
    /**
     * Execute the command
     * @return true if successful
     */
    boolean execute();
    
    /**
     * Undo the command
     * @return true if successful
     */
    boolean undo();
    
    /**
     * Get description of the command
     * @return Command description
     */
    String getDescription();
}
