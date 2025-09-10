# Command Pattern

## Purpose
Encapsulate a request as an object, allowing you to parameterize clients with different requests, queue or log requests, and support undoable operations.

## When to Use
- Need to parameterize objects with operations
- Queue, log, or support undo/redo operations
- Decouple sender from receiver
- Support macro operations (composite commands)

## Implementation

### Basic Command Pattern
```java
// Command interface
public interface Command {
    void execute();
    void undo();
}

// Receiver
public class Light {
    private boolean isOn = false;
    
    public void turnOn() {
        isOn = true;
        System.out.println("Light is ON");
    }
    
    public void turnOff() {
        isOn = false;
        System.out.println("Light is OFF");
    }
    
    public boolean isOn() { return isOn; }
}

// Concrete commands
public class LightOnCommand implements Command {
    private Light light;
    
    public LightOnCommand(Light light) {
        this.light = light;
    }
    
    @Override
    public void execute() {
        light.turnOn();
    }
    
    @Override
    public void undo() {
        light.turnOff();
    }
}

public class LightOffCommand implements Command {
    private Light light;
    
    public LightOffCommand(Light light) {
        this.light = light;
    }
    
    @Override
    public void execute() {
        light.turnOff();
    }
    
    @Override
    public void undo() {
        light.turnOn();
    }
}

// Invoker
public class RemoteControl {
    private Command[] onCommands;
    private Command[] offCommands;
    private Command lastCommand;
    
    public RemoteControl(int slots) {
        onCommands = new Command[slots];
        offCommands = new Command[slots];
    }
    
    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }
    
    public void pressOnButton(int slot) {
        if (onCommands[slot] != null) {
            onCommands[slot].execute();
            lastCommand = onCommands[slot];
        }
    }
    
    public void pressOffButton(int slot) {
        if (offCommands[slot] != null) {
            offCommands[slot].execute();
            lastCommand = offCommands[slot];
        }
    }
    
    public void pressUndoButton() {
        if (lastCommand != null) {
            lastCommand.undo();
        }
    }
}
```

## Machine Coding Example - Text Editor
```java
// Command interface
public interface TextCommand {
    void execute();
    void undo();
}

// Receiver
public class TextEditor {
    private StringBuilder content;
    private int cursorPosition;
    
    public TextEditor() {
        this.content = new StringBuilder();
        this.cursorPosition = 0;
    }
    
    public void insertText(String text, int position) {
        content.insert(position, text);
        cursorPosition = position + text.length();
    }
    
    public void deleteText(int start, int end) {
        content.delete(start, end);
        cursorPosition = start;
    }
    
    public String getContent() { return content.toString(); }
    public int getCursorPosition() { return cursorPosition; }
}

// Concrete commands
public class InsertTextCommand implements TextCommand {
    private TextEditor editor;
    private String text;
    private int position;
    
    public InsertTextCommand(TextEditor editor, String text, int position) {
        this.editor = editor;
        this.text = text;
        this.position = position;
    }
    
    @Override
    public void execute() {
        editor.insertText(text, position);
    }
    
    @Override
    public void undo() {
        editor.deleteText(position, position + text.length());
    }
}

public class DeleteTextCommand implements TextCommand {
    private TextEditor editor;
    private int start;
    private int end;
    private String deletedText;
    
    public DeleteTextCommand(TextEditor editor, int start, int end) {
        this.editor = editor;
        this.start = start;
        this.end = end;
    }
    
    @Override
    public void execute() {
        deletedText = editor.getContent().substring(start, end);
        editor.deleteText(start, end);
    }
    
    @Override
    public void undo() {
        editor.insertText(deletedText, start);
    }
}

// Macro command (composite command)
public class MacroCommand implements TextCommand {
    private List<TextCommand> commands;
    
    public MacroCommand(List<TextCommand> commands) {
        this.commands = commands;
    }
    
    @Override
    public void execute() {
        for (TextCommand command : commands) {
            command.execute();
        }
    }
    
    @Override
    public void undo() {
        // Undo in reverse order
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}

// Invoker
public class TextEditorInvoker {
    private List<TextCommand> commandHistory;
    private int currentPosition;
    
    public TextEditorInvoker() {
        this.commandHistory = new ArrayList<>();
        this.currentPosition = -1;
    }
    
    public void executeCommand(TextCommand command) {
        // Remove any commands after current position
        if (currentPosition < commandHistory.size() - 1) {
            commandHistory = commandHistory.subList(0, currentPosition + 1);
        }
        
        command.execute();
        commandHistory.add(command);
        currentPosition++;
    }
    
    public void undo() {
        if (currentPosition >= 0) {
            commandHistory.get(currentPosition).undo();
            currentPosition--;
        }
    }
    
    public void redo() {
        if (currentPosition < commandHistory.size() - 1) {
            currentPosition++;
            commandHistory.get(currentPosition).execute();
        }
    }
}
```

## Real-world Example - Order Processing
```java
// Command interface
public interface OrderCommand {
    void execute();
    void undo();
}

// Receiver
public class Order {
    private String orderId;
    private String customerId;
    private List<String> items;
    private double totalAmount;
    private OrderStatus status;
    
    public Order(String orderId, String customerId) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.items = new ArrayList<>();
        this.totalAmount = 0.0;
        this.status = OrderStatus.PENDING;
    }
    
    public void addItem(String item, double price) {
        items.add(item);
        totalAmount += price;
    }
    
    public void removeItem(String item, double price) {
        items.remove(item);
        totalAmount -= price;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    // Getters
    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public List<String> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
}

enum OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
}

// Concrete commands
public class AddItemCommand implements OrderCommand {
    private Order order;
    private String item;
    private double price;
    
    public AddItemCommand(Order order, String item, double price) {
        this.order = order;
        this.item = item;
        this.price = price;
    }
    
    @Override
    public void execute() {
        order.addItem(item, price);
        System.out.println("Added " + item + " to order " + order.getOrderId());
    }
    
    @Override
    public void undo() {
        order.removeItem(item, price);
        System.out.println("Removed " + item + " from order " + order.getOrderId());
    }
}

public class ConfirmOrderCommand implements OrderCommand {
    private Order order;
    private OrderStatus previousStatus;
    
    public ConfirmOrderCommand(Order order) {
        this.order = order;
    }
    
    @Override
    public void execute() {
        previousStatus = order.getStatus();
        order.setStatus(OrderStatus.CONFIRMED);
        System.out.println("Order " + order.getOrderId() + " confirmed");
    }
    
    @Override
    public void undo() {
        order.setStatus(previousStatus);
        System.out.println("Order " + order.getOrderId() + " status reverted");
    }
}

// Command processor
public class OrderProcessor {
    private List<OrderCommand> commandQueue;
    private List<OrderCommand> executedCommands;
    
    public OrderProcessor() {
        this.commandQueue = new ArrayList<>();
        this.executedCommands = new ArrayList<>();
    }
    
    public void addCommand(OrderCommand command) {
        commandQueue.add(command);
    }
    
    public void processCommands() {
        for (OrderCommand command : commandQueue) {
            command.execute();
            executedCommands.add(command);
        }
        commandQueue.clear();
    }
    
    public void undoLastCommand() {
        if (!executedCommands.isEmpty()) {
            OrderCommand lastCommand = executedCommands.remove(executedCommands.size() - 1);
            lastCommand.undo();
        }
    }
}
```

## Pros
- Decouples sender from receiver
- Easy to add new commands
- Supports undo/redo functionality
- Supports macro operations
- Can queue and log requests

## Cons
- Increases number of classes
- Can be complex for simple operations
- Memory overhead for command history
