# Java Keywords Guide for Machine Coding

## 🎯 Essential Keywords for Machine Coding Rounds

### 1. **volatile** - Thread Visibility
**Purpose**: Ensures variable visibility across threads without synchronization

```java
public class Singleton {
    private static volatile Singleton instance;
    
    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}

// Counter with volatile
public class Counter {
    private volatile int count = 0;
    
    public void increment() {
        count++; // Not thread-safe for increment, but visible to other threads
    }
    
    public int getCount() {
        return count; // Always sees latest value
    }
}
```

**When to use**:
- Single-writer, multiple-reader scenarios
- Flags and status variables
- Double-checked locking pattern
- Performance counters

**Machine Coding Example**:
```java
public class ParkingLotManager {
    private volatile boolean isOpen = true;
    private volatile int availableSpots = 100;
    
    public boolean isParkingAvailable() {
        return isOpen && availableSpots > 0;
    }
}
```

### 2. **final** - Immutability and Constants
**Purpose**: Prevents modification after initialization

```java
// Final variables
public class User {
    private final String id;
    private final String name;
    private final LocalDate createdAt;
    
    public User(String id, String name) {
        this.id = id;
        this.name = name;
        this.createdAt = LocalDate.now();
    }
    
    // Getters only - no setters
    public String getId() { return id; }
    public String getName() { return name; }
    public LocalDate getCreatedAt() { return createdAt; }
}

// Final methods - cannot be overridden
public class Vehicle {
    public final String getType() {
        return "Vehicle";
    }
}

// Final classes - cannot be extended
public final class UtilityClass {
    private UtilityClass() {} // Private constructor
    
    public static void doSomething() {
        // Utility methods
    }
}
```

**When to use**:
- Immutable objects
- Constants and configuration
- Utility classes
- Method parameters (defensive programming)

**Machine Coding Example**:
```java
public class ParkingSpot {
    private final String spotId;
    private final SpotType type;
    private final int floorNumber;
    private volatile SpotStatus status;
    
    public ParkingSpot(String spotId, SpotType type, int floorNumber) {
        this.spotId = spotId;
        this.type = type;
        this.floorNumber = floorNumber;
        this.status = SpotStatus.AVAILABLE;
    }
}
```

### 3. **static** - Class-level Members
**Purpose**: Belongs to class rather than instance

```java
public class MathUtils {
    // Static constants
    public static final double PI = 3.14159;
    public static final int MAX_RETRY_ATTEMPTS = 3;
    
    // Static methods
    public static int add(int a, int b) {
        return a + b;
    }
    
    // Static factory method
    public static User createUser(String name) {
        return new User(UUID.randomUUID().toString(), name);
    }
    
    // Static block for initialization
    static {
        System.out.println("MathUtils class loaded");
    }
}

// Static nested class
public class OuterClass {
    private static String outerField = "Outer";
    
    public static class StaticNestedClass {
        public void printOuterField() {
            System.out.println(outerField); // Can access static members
        }
    }
}
```

**When to use**:
- Utility methods
- Constants
- Factory methods
- Main method
- Static nested classes

**Machine Coding Example**:
```java
public class VehicleFactory {
    private static final Map<VehicleType, Class<? extends Vehicle>> VEHICLE_TYPES = 
        Map.of(
            VehicleType.CAR, Car.class,
            VehicleType.BIKE, Bike.class,
            VehicleType.TRUCK, Truck.class
        );
    
    public static Vehicle createVehicle(VehicleType type, String licensePlate) {
        Class<? extends Vehicle> vehicleClass = VEHICLE_TYPES.get(type);
        if (vehicleClass == null) {
            throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
        
        try {
            return vehicleClass.getDeclaredConstructor(String.class)
                .newInstance(licensePlate);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create vehicle", e);
        }
    }
}
```

### 4. **synchronized** - Thread Synchronization
**Purpose**: Ensures only one thread can access code block at a time

```java
public class ThreadSafeCounter {
    private int count = 0;
    
    // Synchronized method
    public synchronized void increment() {
        count++;
    }
    
    // Synchronized block
    public void decrement() {
        synchronized (this) {
            count--;
        }
    }
    
    // Synchronized static method
    public static synchronized void doSomething() {
        // Class-level synchronization
    }
}

// Synchronized collections
public class DataManager {
    private final Map<String, String> data = Collections.synchronizedMap(new HashMap<>());
    
    public void putData(String key, String value) {
        synchronized (data) {
            data.put(key, value);
        }
    }
}
```

**When to use**:
- Shared mutable state
- Critical sections
- Thread-safe collections
- Singleton pattern

**Machine Coding Example**:
```java
public class ParkingLotManager {
    private final Map<String, ParkingSpot> spots = new HashMap<>();
    private final Object lock = new Object();
    
    public boolean parkVehicle(Vehicle vehicle) {
        synchronized (lock) {
            ParkingSpot spot = findAvailableSpot(vehicle);
            if (spot != null) {
                spot.parkVehicle(vehicle);
                return true;
            }
            return false;
        }
    }
}
```

### 5. **transient** - Serialization Control
**Purpose**: Excludes fields from serialization

```java
public class User implements Serializable {
    private String id;
    private String name;
    private transient String password; // Won't be serialized
    private transient LocalDateTime lastLogin; // Won't be serialized
    
    // Custom serialization
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        // Custom serialization logic
    }
    
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        // Custom deserialization logic
    }
}
```

**When to use**:
- Sensitive data (passwords, tokens)
- Computed fields
- Non-serializable objects
- Temporary data

### 6. **Atomic Classes** - Lock-free Thread Safety
**Purpose**: Thread-safe operations without synchronization

```java
import java.util.concurrent.atomic.*;

public class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger(0);
    private final AtomicLong timestamp = new AtomicLong(System.currentTimeMillis());
    private final AtomicReference<String> status = new AtomicReference<>("INITIAL");
    
    public void increment() {
        count.incrementAndGet();
    }
    
    public int getCount() {
        return count.get();
    }
    
    public boolean compareAndSetStatus(String expected, String update) {
        return status.compareAndSet(expected, update);
    }
    
    // Atomic operations
    public int addAndGet(int delta) {
        return count.addAndGet(delta);
    }
    
    public boolean compareAndSet(int expected, int update) {
        return count.compareAndSet(expected, update);
    }
}
```

**When to use**:
- Counters and accumulators
- Flags and status variables
- Lock-free algorithms
- High-performance scenarios

**Machine Coding Example**:
```java
public class ThreadSafeParkingLot {
    private final AtomicInteger availableSpots = new AtomicInteger(100);
    private final AtomicInteger totalVehicles = new AtomicInteger(0);
    private final AtomicReference<ParkingLotStatus> status = 
        new AtomicReference<>(ParkingLotStatus.OPEN);
    
    public boolean parkVehicle() {
        if (status.get() != ParkingLotStatus.OPEN) {
            return false;
        }
        
        // Atomic decrement
        int currentSpots = availableSpots.get();
        if (currentSpots > 0 && availableSpots.compareAndSet(currentSpots, currentSpots - 1)) {
            totalVehicles.incrementAndGet();
            return true;
        }
        return false;
    }
}
```

### 7. **enum** - Type-Safe Constants
**Purpose**: Defines a fixed set of constants

```java
// Basic enum
public enum VehicleType {
    CAR, BIKE, TRUCK
}

// Enum with properties and methods
public enum SpotType {
    SMALL(1, "Small"),
    MEDIUM(2, "Medium"),
    LARGE(3, "Large");
    
    private final int priority;
    private final String description;
    
    SpotType(int priority, String description) {
        this.priority = priority;
        this.description = description;
    }
    
    public int getPriority() { return priority; }
    public String getDescription() { return description; }
    
    public boolean canAccommodate(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> this == SMALL;
            case CAR -> this == MEDIUM || this == LARGE;
            case TRUCK -> this == LARGE;
        };
    }
}

// Enum with behavior
public enum OrderStatus {
    PENDING {
        @Override
        public OrderStatus next() { return CONFIRMED; }
    },
    CONFIRMED {
        @Override
        public OrderStatus next() { return SHIPPED; }
    },
    SHIPPED {
        @Override
        public OrderStatus next() { return DELIVERED; }
    },
    DELIVERED {
        @Override
        public OrderStatus next() { return this; }
    };
    
    public abstract OrderStatus next();
}
```

**When to use**:
- Fixed set of constants
- State machines
- Strategy patterns
- Type-safe alternatives to strings

### 8. **interface** - Contracts and Abstractions
**Purpose**: Defines contracts that implementing classes must follow

```java
// Basic interface
public interface Drawable {
    void draw();
    default void drawWithBorder() {
        System.out.println("Drawing border...");
        draw();
    }
}

// Functional interface
@FunctionalInterface
public interface Calculator {
    int calculate(int a, int b);
    
    // Can have default methods
    default Calculator andThen(Calculator after) {
        return (a, b) -> after.calculate(calculate(a, b), 0);
    }
}

// Interface with static methods
public interface MathOperations {
    static int add(int a, int b) {
        return a + b;
    }
    
    static int multiply(int a, int b) {
        return a * b;
    }
}
```

**When to use**:
- Define contracts
- Multiple inheritance
- Strategy pattern
- Dependency injection
- API design

### 9. **abstract** - Partial Implementation
**Purpose**: Cannot be instantiated, provides common implementation

```java
// Abstract class
public abstract class Vehicle {
    protected String licensePlate;
    protected VehicleType type;
    
    public Vehicle(String licensePlate, VehicleType type) {
        this.licensePlate = licensePlate;
        this.type = type;
    }
    
    // Concrete method
    public String getLicensePlate() {
        return licensePlate;
    }
    
    // Abstract method - must be implemented by subclasses
    public abstract int getMaxSpeed();
    
    // Template method
    public final void start() {
        System.out.println("Starting " + type + " with license " + licensePlate);
        performStartupChecks();
        startEngine();
        System.out.println("Vehicle started successfully");
    }
    
    protected abstract void performStartupChecks();
    protected abstract void startEngine();
}

// Concrete implementation
public class Car extends Vehicle {
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR);
    }
    
    @Override
    public int getMaxSpeed() {
        return 120;
    }
    
    @Override
    protected void performStartupChecks() {
        System.out.println("Checking car systems...");
    }
    
    @Override
    protected void startEngine() {
        System.out.println("Starting car engine...");
    }
}
```

**When to use**:
- Common implementation with some abstract methods
- Template method pattern
- Partial implementation
- Framework development

### 10. **default** - Interface Default Methods
**Purpose**: Provides default implementation in interfaces

```java
public interface PaymentProcessor {
    // Abstract method
    boolean processPayment(double amount);
    
    // Default method
    default boolean processPaymentWithRetry(double amount, int maxRetries) {
        for (int i = 0; i < maxRetries; i++) {
            if (processPayment(amount)) {
                return true;
            }
            System.out.println("Payment attempt " + (i + 1) + " failed, retrying...");
        }
        return false;
    }
    
    // Static method
    static PaymentProcessor createDefault() {
        return new DefaultPaymentProcessor();
    }
}
```

## 🚀 Machine Coding Examples

### 1. Thread-Safe Singleton with volatile
```java
public class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private final String connectionString;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);
    
    private DatabaseConnection(String connectionString) {
        this.connectionString = connectionString;
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection("jdbc:mysql://localhost:3306/mydb");
                }
            }
        }
        return instance;
    }
    
    public boolean connect() {
        return isConnected.compareAndSet(false, true);
    }
}
```

### 2. Immutable Value Object
```java
public final class Money {
    private final BigDecimal amount;
    private final Currency currency;
    
    public Money(BigDecimal amount, Currency currency) {
        this.amount = Objects.requireNonNull(amount);
        this.currency = Objects.requireNonNull(currency);
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    // Getters only
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Money money = (Money) obj;
        return Objects.equals(amount, money.amount) && 
               Objects.equals(currency, money.currency);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
}
```

### 3. Thread-Safe Counter with AtomicInteger
```java
public class ThreadSafeCounter {
    private final AtomicInteger count = new AtomicInteger(0);
    private final AtomicLong lastResetTime = new AtomicLong(System.currentTimeMillis());
    
    public int increment() {
        return count.incrementAndGet();
    }
    
    public int decrement() {
        return count.decrementAndGet();
    }
    
    public int get() {
        return count.get();
    }
    
    public void reset() {
        count.set(0);
        lastResetTime.set(System.currentTimeMillis());
    }
    
    public boolean compareAndSet(int expected, int update) {
        return count.compareAndSet(expected, update);
    }
}
```

## 💡 Pro Tips

### 1. **volatile vs synchronized**
```java
// ❌ Wrong: volatile for compound operations
private volatile int count = 0;
public void increment() {
    count++; // Not atomic!
}

// ✅ Correct: synchronized for compound operations
private int count = 0;
public synchronized void increment() {
    count++;
}

// ✅ Correct: AtomicInteger for thread-safe counters
private final AtomicInteger count = new AtomicInteger(0);
public void increment() {
    count.incrementAndGet();
}
```

### 2. **final for immutability**
```java
// ❌ Wrong: Mutable object
public class User {
    private String name;
    private List<String> hobbies = new ArrayList<>();
    
    public List<String> getHobbies() {
        return hobbies; // Exposes mutable list!
    }
}

// ✅ Correct: Immutable object
public class User {
    private final String name;
    private final List<String> hobbies;
    
    public User(String name, List<String> hobbies) {
        this.name = name;
        this.hobbies = Collections.unmodifiableList(new ArrayList<>(hobbies));
    }
    
    public List<String> getHobbies() {
        return hobbies; // Returns unmodifiable list
    }
}
```

### 3. **static for utilities**
```java
// ✅ Good: Utility class with static methods
public final class StringUtils {
    private StringUtils() {} // Prevent instantiation
    
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    public static String capitalize(String str) {
        if (isEmpty(str)) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
```

Remember: **Choose the right keyword for the right scenario!** 🎯

