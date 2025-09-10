# Singleton Pattern

## Purpose
Ensure a class has only one instance and provide global access to it.

## When to Use
- Database connections
- Logger instances
- Configuration managers
- Cache managers

## Implementation

### Lazy Initialization (Thread-Safe)
```java
public class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private String connectionString;
    
    private DatabaseConnection() {
        this.connectionString = "jdbc:mysql://localhost:3306/mydb";
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    public void connect() {
        System.out.println("Connected to: " + connectionString);
    }
}
```

### Eager Initialization
```java
public class Logger {
    private static final Logger instance = new Logger();
    
    private Logger() {}
    
    public static Logger getInstance() {
        return instance;
    }
    
    public void log(String message) {
        System.out.println("[LOG] " + message);
    }
}
```

## Machine Coding Example
In a parking lot system, you might have a single `ParkingLotManager` that coordinates all operations.

```java
public class ParkingLotManager {
    private static volatile ParkingLotManager instance;
    private Map<String, ParkingSpot> spots;
    private Map<String, Vehicle> vehicles;
    
    private ParkingLotManager() {
        this.spots = new HashMap<>();
        this.vehicles = new HashMap<>();
    }
    
    public static ParkingLotManager getInstance() {
        if (instance == null) {
            synchronized (ParkingLotManager.class) {
                if (instance == null) {
                    instance = new ParkingLotManager();
                }
            }
        }
        return instance;
    }
}
```

## Pros
- Controlled access to single instance
- Lazy initialization possible
- Thread-safe implementation

## Cons
- Can be difficult to test
- Violates Single Responsibility Principle
- Can mask bad design
