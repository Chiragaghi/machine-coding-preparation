# Machine Coding Round - Quick Reference

## 📚 Specialized Guides
- **[Design Patterns Quick Guide](design-patterns-quick-guide.md)** - Complete pattern reference
- **[Data Structures Quick Guide](data-structures-quick-guide.md)** - Collection selection guide  
- **[Comparators, hashCode & toString](comparators-hashcode-tostring.md)** - Implementation details
- **[Java Keywords Guide](java-keywords-guide.md)** - volatile, final, static, atomic, etc.

## 🚀 Most Common Patterns in Machine Coding

### 1. Singleton Pattern
**When to use**: Database connections, configuration managers, main system controllers
```java
// Thread-safe singleton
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
// Vehicle factory example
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
// User builder example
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
// Subject interface
public interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

// Observer interface
public interface Observer {
    void update(String message);
}
```

### 5. Strategy Pattern
**When to use**: Different algorithms for the same task
```java
// Payment strategy example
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
// Command interface
public interface Command {
    void execute();
    void undo();
}

// Concrete command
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
// State interface
public interface State {
    void handle(Context context);
}

// Context
public class Context {
    private State currentState;
    public void setState(State state) { this.currentState = state; }
    public void request() { currentState.handle(this); }
}
```

### 8. Template Method Pattern
**When to use**: Common algorithm structure with varying steps
```java
// Abstract class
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
// Facade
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
// Proxy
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

## 🎯 Machine Coding Tips

### 1. Start with Core Classes
- Identify main entities (User, Book, Vehicle, etc.)
- Define relationships between classes
- Use appropriate data structures (HashMap, List, Set)

### 2. Handle Edge Cases
- Null checks
- Input validation
- Boundary conditions
- Error handling

### 3. Use Enums for Constants
```java
enum VehicleType { CAR, BIKE, TRUCK }
enum Status { AVAILABLE, OCCUPIED, MAINTENANCE }
```

### 4. Implement Proper toString() Methods
```java
@Override
public String toString() {
    return name + " (" + id + ")";
}
```

### 5. Use UUID for Unique IDs
```java
private String id = UUID.randomUUID().toString();
```

## 🔧 Quick Data Structure Selection

### Most Common Choices
```java
// Fast lookup by key
Map<String, User> users = new HashMap<>();

// Unique elements  
Set<String> uniqueIds = new HashSet<>();

// Ordered collections
List<Item> items = new ArrayList<>();

// Stack/Queue operations
Deque<String> stack = new ArrayDeque<>();

// Thread-safe map
Map<String, Session> sessions = new ConcurrentHashMap<>();

// Priority operations
Queue<Task> tasks = new PriorityQueue<>();
```

**For detailed selection guide, see [Data Structures Quick Guide](data-structures-quick-guide.md)**

## 📝 Essential Implementation Details

### Comparators, hashCode & toString
```java
// Comparator usage
people.sort(Comparator.comparing(Person::getAge));
people.sort(Comparator.comparing(Person::getAge).reversed());

// hashCode and equals
@Override
public int hashCode() {
    return Objects.hash(name, age, email);
}

@Override
public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    Person person = (Person) obj;
    return age == person.age && Objects.equals(name, person.name);
}

// toString
@Override
public String toString() {
    return String.format("Person{name='%s', age=%d, email='%s'}", name, age, email);
}
```

**For detailed implementation, see [Comparators, hashCode & toString](comparators-hashcode-tostring.md)**

## 🔑 Essential Java Keywords

### Quick Reference
```java
// Thread safety
private volatile boolean flag = true;
private final AtomicInteger counter = new AtomicInteger(0);

// Immutability
private final String id;
private final List<String> items = Collections.unmodifiableList(list);

// Class-level members
public static final String CONSTANT = "value";
public static User createUser(String name) { return new User(name); }

// Thread synchronization
public synchronized void update() { /* thread-safe */ }
synchronized (lock) { /* critical section */ }

// Serialization control
private transient String password; // Won't be serialized

// Type safety
public enum Status { ACTIVE, INACTIVE, PENDING }
```

**For complete keywords guide, see [Java Keywords Guide](java-keywords-guide.md)**

## ⚡ Quick Implementation Checklist

1. **Define Enums** for types and statuses
2. **Create Core Classes** with proper constructors
3. **Implement Factory** for object creation
4. **Add Validation** methods
5. **Handle Edge Cases** (null, empty, invalid inputs)
6. **Use Appropriate Data Structures**
7. **Implement Search/Filter** functionality
8. **Add Status Tracking** methods
9. **Test with Sample Data**
10. **Clean up and optimize**

## 🎲 Sample Test Data
```java
// Always prepare sample data for testing
User user1 = new User("U001", "Alice", "alice@email.com");
User user2 = new User("U002", "Bob", "bob@email.com");

Item item1 = new Item("I001", "Laptop", 1000.0);
Item item2 = new Item("I002", "Phone", 500.0);
```

Remember: **Start simple, add complexity gradually, and always test your code!** 🚀
