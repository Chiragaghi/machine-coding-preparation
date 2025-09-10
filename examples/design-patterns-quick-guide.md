# Design Patterns Quick Guide

## 🎯 Most Common Patterns in Machine Coding

### 1. Singleton Pattern
**When to use**: Database connections, configuration managers, main system controllers
```java
public class DatabaseManager {
    private static volatile DatabaseManager instance;
    private DatabaseManager() {}
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }
}
```

### 2. Factory Pattern
**When to use**: Creating different types of objects based on input
```java
public class VehicleFactory {
    public static Vehicle createVehicle(String type, String id) {
        switch (type.toLowerCase()) {
            case "car": return new Car(id);
            case "bike": return new Bike(id);
            case "truck": return new Truck(id);
            default: throw new IllegalArgumentException("Invalid type");
        }
    }
}
```

### 3. Builder Pattern
**When to use**: Objects with many optional parameters
```java
public class User {
    private String name, email, phone;
    private User(Builder builder) {
        this.name = builder.name;
        this.email = builder.email;
        this.phone = builder.phone;
    }
    
    public static class Builder {
        private String name, email, phone;
        public Builder(String name) { this.name = name; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        public User build() { return new User(this); }
    }
}
```

### 4. Observer Pattern
**When to use**: Notify multiple objects about changes
```java
public interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

public interface Observer {
    void update(String message);
}
```

### 5. Strategy Pattern
**When to use**: Different algorithms for the same task
```java
public interface PaymentStrategy {
    void pay(double amount);
}

public class CreditCardPayment implements PaymentStrategy {
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " via Credit Card");
    }
}
```

### 6. Command Pattern
**When to use**: Undo/redo operations, queuing requests, logging
```java
public interface Command {
    void execute();
    void undo();
}

public class LightOnCommand implements Command {
    private Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.turnOn(); }
    public void undo() { light.turnOff(); }
}
```

### 7. State Pattern
**When to use**: Object behavior changes based on state
```java
public interface State {
    void handle(Context context);
}

public class Context {
    private State currentState;
    public void setState(State state) { this.currentState = state; }
    public void request() { currentState.handle(this); }
}
```

### 8. Template Method Pattern
**When to use**: Common algorithm structure with varying steps
```java
public abstract class DataProcessor {
    public final void processData(String data) {
        String validated = validateData(data);
        String processed = process(validated);
        saveData(processed);
    }
    protected abstract String process(String data);
}
```

### 9. Facade Pattern
**When to use**: Simplify complex subsystem interfaces
```java
public class OrderProcessingFacade {
    private InventoryService inventory;
    private PaymentService payment;
    private ShippingService shipping;
    
    public String processOrder(OrderRequest request) {
        inventory.checkAvailability(request.getProductId());
        payment.processPayment(request.getAmount());
        return shipping.createShipment(request);
    }
}
```

### 10. Proxy Pattern
**When to use**: Control access, caching, lazy loading
```java
public class CachingProxy implements UserService {
    private UserService realService;
    private Map<String, User> cache = new HashMap<>();
    
    public User getUserById(String id) {
        if (cache.containsKey(id)) {
            return cache.get(id);
        }
        User user = realService.getUserById(id);
        cache.put(id, user);
        return user;
    }
}
```

## 🚀 Quick Decision Matrix

| Scenario | Pattern | Why |
|----------|---------|-----|
| Single instance needed | Singleton | Ensures only one instance |
| Create objects based on type | Factory | Decouples creation from usage |
| Many optional parameters | Builder | Flexible object construction |
| Notify multiple objects | Observer | Loose coupling, event-driven |
| Different algorithms | Strategy | Interchangeable algorithms |
| Undo/redo operations | Command | Encapsulate operations |
| State-dependent behavior | State | Clean state management |
| Common algorithm structure | Template Method | Code reuse, consistent flow |
| Simplify complex system | Facade | Single entry point |
| Control access/caching | Proxy | Add functionality without changing |

## 💡 Pattern Selection Tips

### 1. Start Simple
- Use the simplest pattern that solves your problem
- Don't over-engineer for simple scenarios

### 2. Common Combinations
- **Singleton + Factory**: System manager with object creation
- **Observer + Strategy**: Event notifications with different handlers
- **Builder + Factory**: Complex object construction
- **Command + State**: State machine with undoable operations

### 3. Machine Coding Favorites
- **Singleton**: For main system controllers
- **Factory**: For creating different entity types
- **Observer**: For notifications and events
- **Strategy**: For different algorithms (sorting, payment, etc.)
- **Builder**: For complex configuration objects

### 4. When NOT to Use Patterns
- **Singleton**: When you need multiple instances
- **Factory**: For simple object creation
- **Observer**: For one-to-one communication
- **Strategy**: When you have only one algorithm

## 🔧 Implementation Checklist

### Before Implementing:
1. **Identify the problem** - What are you trying to solve?
2. **Check existing patterns** - Is there a standard solution?
3. **Consider alternatives** - Is there a simpler approach?
4. **Plan the structure** - How will classes interact?

### During Implementation:
1. **Start with interfaces** - Define contracts first
2. **Implement concrete classes** - One at a time
3. **Add error handling** - Validate inputs and handle exceptions
4. **Test with examples** - Verify the pattern works

### After Implementation:
1. **Review the design** - Does it solve the original problem?
2. **Check for over-engineering** - Is it too complex?
3. **Document usage** - How should others use it?
4. **Consider extensions** - How easy is it to add new features?

## 🎯 Common Machine Coding Scenarios

### 1. Parking Lot System
```java
// Singleton for main manager
public class ParkingLotManager {
    private static volatile ParkingLotManager instance;
    // ... singleton implementation
}

// Factory for vehicles
public class VehicleFactory {
    public static Vehicle createVehicle(VehicleType type, String id) {
        // ... factory implementation
    }
}

// Strategy for parking algorithms
public interface ParkingStrategy {
    ParkingSpot findSpot(List<ParkingSpot> spots, Vehicle vehicle);
}
```

### 2. Splitwise App
```java
// Strategy for different split types
public interface SplitStrategy {
    List<Split> calculateSplits(double amount, List<String> participants);
}

// Observer for notifications
public interface ExpenseObserver {
    void onExpenseAdded(Expense expense);
    void onExpenseUpdated(Expense expense);
}
```

### 3. Library Management
```java
// State for book status
public interface BookState {
    void borrow(Book book, Member member);
    void returnBook(Book book);
}

// Command for operations
public interface LibraryCommand {
    void execute();
    void undo();
}
```

## ⚡ Quick Reference Commands

### Create Pattern Structure:
```bash
# Singleton
- Create private constructor
- Add static volatile instance
- Add synchronized getInstance()

# Factory
- Create static factory method
- Use switch/if-else for types
- Return interface type

# Builder
- Create static Builder class
- Add fluent methods
- Add build() method

# Observer
- Create Subject interface
- Create Observer interface
- Implement add/remove/notify methods
```

### Common Mistakes to Avoid:
1. **Overusing Singleton** - Not everything needs to be singleton
2. **Complex Factories** - Keep factory methods simple
3. **Observer Memory Leaks** - Always remove observers
4. **Strategy Overhead** - Don't use for simple if-else
5. **Builder Complexity** - Don't over-engineer simple objects

Remember: **Patterns are tools, not rules. Use them to solve problems, not to show off!** 🎯
