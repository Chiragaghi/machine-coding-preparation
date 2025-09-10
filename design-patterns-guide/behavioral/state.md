# State Pattern

## Purpose
Allow an object to alter its behavior when its internal state changes. The object will appear to change its class.

## When to Use
- Object behavior depends on its state
- Many conditional statements based on object state
- State transitions are complex
- Need to add new states easily

## Implementation

### Basic State Pattern
```java
// State interface
public interface State {
    void handle(Context context);
}

// Context
public class Context {
    private State currentState;
    
    public Context(State initialState) {
        this.currentState = initialState;
    }
    
    public void setState(State state) {
        this.currentState = state;
    }
    
    public void request() {
        currentState.handle(this);
    }
}

// Concrete states
public class ConcreteStateA implements State {
    @Override
    public void handle(Context context) {
        System.out.println("Handling in State A");
        context.setState(new ConcreteStateB());
    }
}

public class ConcreteStateB implements State {
    @Override
    public void handle(Context context) {
        System.out.println("Handling in State B");
        context.setState(new ConcreteStateA());
    }
}
```

## Machine Coding Example - Vending Machine
```java
// Vending machine states
enum VendingState {
    IDLE, COIN_INSERTED, DISPENSING, OUT_OF_STOCK
}

// State interface
public interface VendingMachineState {
    void insertCoin(VendingMachine machine, int amount);
    void selectProduct(VendingMachine machine, String productId);
    void dispenseProduct(VendingMachine machine);
    void returnChange(VendingMachine machine);
}

// Context
public class VendingMachine {
    private VendingMachineState currentState;
    private int currentAmount;
    private Map<String, Product> products;
    private Map<String, Integer> inventory;
    
    public VendingMachine() {
        this.currentState = new IdleState();
        this.currentAmount = 0;
        this.products = new HashMap<>();
        this.inventory = new HashMap<>();
    }
    
    public void setState(VendingMachineState state) {
        this.currentState = state;
    }
    
    public void insertCoin(int amount) {
        currentState.insertCoin(this, amount);
    }
    
    public void selectProduct(String productId) {
        currentState.selectProduct(this, productId);
    }
    
    public void dispenseProduct() {
        currentState.dispenseProduct(this);
    }
    
    public void returnChange() {
        currentState.returnChange(this);
    }
    
    // Getters and setters
    public int getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(int amount) { this.currentAmount = amount; }
    public Map<String, Product> getProducts() { return products; }
    public Map<String, Integer> getInventory() { return inventory; }
}

// Concrete states
public class IdleState implements VendingMachineState {
    @Override
    public void insertCoin(VendingMachine machine, int amount) {
        machine.setCurrentAmount(amount);
        machine.setState(new CoinInsertedState());
        System.out.println("Coin inserted: $" + amount);
    }
    
    @Override
    public void selectProduct(VendingMachine machine, String productId) {
        System.out.println("Please insert coin first");
    }
    
    @Override
    public void dispenseProduct(VendingMachine machine) {
        System.out.println("No product selected");
    }
    
    @Override
    public void returnChange(VendingMachine machine) {
        System.out.println("No change to return");
    }
}

public class CoinInsertedState implements VendingMachineState {
    @Override
    public void insertCoin(VendingMachine machine, int amount) {
        machine.setCurrentAmount(machine.getCurrentAmount() + amount);
        System.out.println("Additional coin inserted. Total: $" + machine.getCurrentAmount());
    }
    
    @Override
    public void selectProduct(VendingMachine machine, String productId) {
        Product product = machine.getProducts().get(productId);
        if (product == null) {
            System.out.println("Product not found");
            return;
        }
        
        if (machine.getInventory().getOrDefault(productId, 0) <= 0) {
            System.out.println("Product out of stock");
            machine.setState(new OutOfStockState());
            return;
        }
        
        if (machine.getCurrentAmount() < product.getPrice()) {
            System.out.println("Insufficient amount. Need $" + product.getPrice());
            return;
        }
        
        machine.setState(new DispensingState());
        System.out.println("Product selected: " + product.getName());
    }
    
    @Override
    public void dispenseProduct(VendingMachine machine) {
        System.out.println("Please select a product first");
    }
    
    @Override
    public void returnChange(VendingMachine machine) {
        System.out.println("Returning change: $" + machine.getCurrentAmount());
        machine.setCurrentAmount(0);
        machine.setState(new IdleState());
    }
}

public class DispensingState implements VendingMachineState {
    @Override
    public void insertCoin(VendingMachine machine, int amount) {
        System.out.println("Product is being dispensed, please wait");
    }
    
    @Override
    public void selectProduct(VendingMachine machine, String productId) {
        System.out.println("Product is being dispensed, please wait");
    }
    
    @Override
    public void dispenseProduct(VendingMachine machine) {
        System.out.println("Dispensing product...");
        // Simulate dispensing
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Product dispensed successfully");
        machine.setState(new IdleState());
    }
    
    @Override
    public void returnChange(VendingMachine machine) {
        System.out.println("Product is being dispensed, please wait");
    }
}

public class OutOfStockState implements VendingMachineState {
    @Override
    public void insertCoin(VendingMachine machine, int amount) {
        System.out.println("Machine is out of stock");
    }
    
    @Override
    public void selectProduct(VendingMachine machine, String productId) {
        System.out.println("Machine is out of stock");
    }
    
    @Override
    public void dispenseProduct(VendingMachine machine) {
        System.out.println("Machine is out of stock");
    }
    
    @Override
    public void returnChange(VendingMachine machine) {
        System.out.println("Returning change: $" + machine.getCurrentAmount());
        machine.setCurrentAmount(0);
        machine.setState(new IdleState());
    }
}

// Product class
public class Product {
    private String id;
    private String name;
    private int price;
    
    public Product(String id, String name, int price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
    
    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
}
```

## Real-world Example - Order Processing System
```java
// Order states
enum OrderState {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED, REFUNDED
}

// State interface
public interface OrderStateHandler {
    void process(Order order);
    void cancel(Order order);
    void refund(Order order);
    boolean canTransitionTo(OrderState newState);
}

// Context
public class Order {
    private String orderId;
    private OrderState currentState;
    private Map<OrderState, OrderStateHandler> stateHandlers;
    
    public Order(String orderId) {
        this.orderId = orderId;
        this.currentState = OrderState.PENDING;
        initializeStateHandlers();
    }
    
    private void initializeStateHandlers() {
        stateHandlers = new HashMap<>();
        stateHandlers.put(OrderState.PENDING, new PendingStateHandler());
        stateHandlers.put(OrderState.CONFIRMED, new ConfirmedStateHandler());
        stateHandlers.put(OrderState.SHIPPED, new ShippedStateHandler());
        stateHandlers.put(OrderState.DELIVERED, new DeliveredStateHandler());
        stateHandlers.put(OrderState.CANCELLED, new CancelledStateHandler());
        stateHandlers.put(OrderState.REFUNDED, new RefundedStateHandler());
    }
    
    public void process() {
        stateHandlers.get(currentState).process(this);
    }
    
    public void cancel() {
        stateHandlers.get(currentState).cancel(this);
    }
    
    public void refund() {
        stateHandlers.get(currentState).refund(this);
    }
    
    public void setState(OrderState newState) {
        if (stateHandlers.get(currentState).canTransitionTo(newState)) {
            this.currentState = newState;
            System.out.println("Order " + orderId + " state changed to: " + newState);
        } else {
            System.out.println("Invalid state transition from " + currentState + " to " + newState);
        }
    }
    
    public OrderState getCurrentState() { return currentState; }
}

// Concrete state handlers
public class PendingStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Processing pending order...");
        order.setState(OrderState.CONFIRMED);
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cancelling pending order...");
        order.setState(OrderState.CANCELLED);
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Cannot refund pending order");
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return newState == OrderState.CONFIRMED || newState == OrderState.CANCELLED;
    }
}

public class ConfirmedStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Order confirmed, preparing for shipment...");
        order.setState(OrderState.SHIPPED);
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cancelling confirmed order...");
        order.setState(OrderState.CANCELLED);
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Cannot refund confirmed order");
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return newState == OrderState.SHIPPED || newState == OrderState.CANCELLED;
    }
}

public class ShippedStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Order shipped, tracking delivery...");
        order.setState(OrderState.DELIVERED);
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cannot cancel shipped order");
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Cannot refund shipped order");
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return newState == OrderState.DELIVERED;
    }
}

public class DeliveredStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Order already delivered");
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cannot cancel delivered order");
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Processing refund for delivered order...");
        order.setState(OrderState.REFUNDED);
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return newState == OrderState.REFUNDED;
    }
}

public class CancelledStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Cannot process cancelled order");
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Order already cancelled");
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Processing refund for cancelled order...");
        order.setState(OrderState.REFUNDED);
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return newState == OrderState.REFUNDED;
    }
}

public class RefundedStateHandler implements OrderStateHandler {
    @Override
    public void process(Order order) {
        System.out.println("Cannot process refunded order");
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cannot cancel refunded order");
    }
    
    @Override
    public void refund(Order order) {
        System.out.println("Order already refunded");
    }
    
    @Override
    public boolean canTransitionTo(OrderState newState) {
        return false; // Final state
    }
}
```

## Pros
- Eliminates conditional statements
- Easy to add new states
- State-specific behavior is localized
- Follows Open/Closed Principle

## Cons
- Can be overkill for simple state machines
- Increases number of classes
- State transitions can become complex
