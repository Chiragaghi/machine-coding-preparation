/**
 * Command for cursor navigation operations
 */
public class NavigationCommand implements Command {
    public enum Direction {
        UP, DOWN, LEFT, RIGHT, 
        BEGINNING_OF_LINE, END_OF_LINE,
        TOP, BOTTOM, PAGE_UP, PAGE_DOWN
    }
    
    private final Document document;
    private final Direction direction;
    private final int originalRow;
    private final int originalCol;
    
    public NavigationCommand(Document document, Direction direction) {
        this.document = document;
        this.direction = direction;
        this.originalRow = document.getCursor().getRow();
        this.originalCol = document.getCursor().getCol();
    }
    
    @Override
    public boolean execute() {
        switch (direction) {
            case UP:
                document.moveCursorUp();
                break;
            case DOWN:
                document.moveCursorDown();
                break;
            case LEFT:
                document.moveCursorLeft();
                break;
            case RIGHT:
                document.moveCursorRight();
                break;
            case BEGINNING_OF_LINE:
                document.moveCursorToBeginning();
                break;
            case END_OF_LINE:
                document.moveCursorToEnd();
                break;
            case TOP:
                document.moveCursorToTop();
                break;
            case BOTTOM:
                document.moveCursorToBottom();
                break;
            case PAGE_UP:
                document.pageUp();
                break;
            case PAGE_DOWN:
                document.pageDown();
                break;
            default:
                return false;
        }
        return true;
    }
    
    @Override
    public boolean undo() {
        // Move cursor back to original position
        document.getCursor().setPosition(originalRow, originalCol);
        return true;
    }
    
    @Override
    public String getDescription() {
        return "Navigate: " + direction.name();
    }
}
