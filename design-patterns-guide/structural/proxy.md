# Proxy Pattern

## Purpose
Provide a placeholder or surrogate for another object to control access to it. The proxy acts as an intermediary between the client and the real object.

## When to Use
- Control access to expensive objects
- Add security or access control
- Implement lazy initialization
- Add logging or monitoring
- Cache expensive operations

## Types of Proxy
1. **Virtual Proxy** - Lazy initialization
2. **Protection Proxy** - Access control
3. **Remote Proxy** - Network communication
4. **Cache Proxy** - Caching results
5. **Smart Proxy** - Additional functionality

## Implementation

### Basic Proxy Pattern
```java
// Subject interface
public interface Image {
    void display();
}

// Real subject
public class RealImage implements Image {
    private String filename;
    
    public RealImage(String filename) {
        this.filename = filename;
        loadFromDisk();
    }
    
    private void loadFromDisk() {
        System.out.println("Loading image from disk: " + filename);
    }
    
    @Override
    public void display() {
        System.out.println("Displaying image: " + filename);
    }
}

// Proxy
public class ImageProxy implements Image {
    private RealImage realImage;
    private String filename;
    
    public ImageProxy(String filename) {
        this.filename = filename;
    }
    
    @Override
    public void display() {
        if (realImage == null) {
            realImage = new RealImage(filename);
        }
        realImage.display();
    }
}
```

## Machine Coding Example - Caching Proxy
```java
// Service interface
public interface UserService {
    User getUserById(String userId);
    void updateUser(User user);
    void deleteUser(String userId);
}

// Real service
public class UserServiceImpl implements UserService {
    private Map<String, User> userDatabase;
    
    public UserServiceImpl() {
        this.userDatabase = new HashMap<>();
        // Initialize with some data
        userDatabase.put("1", new User("1", "Alice", "alice@email.com"));
        userDatabase.put("2", new User("2", "Bob", "bob@email.com"));
    }
    
    @Override
    public User getUserById(String userId) {
        System.out.println("Fetching user from database: " + userId);
        // Simulate database delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return userDatabase.get(userId);
    }
    
    @Override
    public void updateUser(User user) {
        System.out.println("Updating user in database: " + user.getId());
        userDatabase.put(user.getId(), user);
    }
    
    @Override
    public void deleteUser(String userId) {
        System.out.println("Deleting user from database: " + userId);
        userDatabase.remove(userId);
    }
}

// Caching proxy
public class CachingUserServiceProxy implements UserService {
    private UserService realService;
    private Map<String, User> cache;
    private long cacheExpiry;
    private Map<String, Long> cacheTimestamps;
    
    public CachingUserServiceProxy(UserService realService, long cacheExpiryMs) {
        this.realService = realService;
        this.cache = new HashMap<>();
        this.cacheExpiry = cacheExpiryMs;
        this.cacheTimestamps = new HashMap<>();
    }
    
    @Override
    public User getUserById(String userId) {
        // Check cache first
        if (isInCache(userId)) {
            System.out.println("Returning user from cache: " + userId);
            return cache.get(userId);
        }
        
        // Fetch from real service
        User user = realService.getUserById(userId);
        if (user != null) {
            cache.put(userId, user);
            cacheTimestamps.put(userId, System.currentTimeMillis());
        }
        return user;
    }
    
    @Override
    public void updateUser(User user) {
        realService.updateUser(user);
        // Update cache
        cache.put(user.getId(), user);
        cacheTimestamps.put(user.getId(), System.currentTimeMillis());
    }
    
    @Override
    public void deleteUser(String userId) {
        realService.deleteUser(userId);
        // Remove from cache
        cache.remove(userId);
        cacheTimestamps.remove(userId);
    }
    
    private boolean isInCache(String userId) {
        if (!cache.containsKey(userId)) {
            return false;
        }
        
        Long timestamp = cacheTimestamps.get(userId);
        return timestamp != null && (System.currentTimeMillis() - timestamp) < cacheExpiry;
    }
    
    public void clearCache() {
        cache.clear();
        cacheTimestamps.clear();
    }
}

// User class
public class User {
    private String id;
    private String name;
    private String email;
    
    public User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
    
    // Getters and setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    
    @Override
    public String toString() {
        return "User{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}
```

## Real-world Example - Access Control Proxy
```java
// Service interface
public interface DocumentService {
    String readDocument(String documentId, String userId);
    void writeDocument(String documentId, String content, String userId);
    void deleteDocument(String documentId, String userId);
}

// Real service
public class DocumentServiceImpl implements DocumentService {
    private Map<String, Document> documents;
    private Map<String, Set<String>> userPermissions;
    
    public DocumentServiceImpl() {
        this.documents = new HashMap<>();
        this.userPermissions = new HashMap<>();
        
        // Initialize some documents
        documents.put("doc1", new Document("doc1", "Secret Document", "This is a secret document"));
        documents.put("doc2", new Document("doc2", "Public Document", "This is a public document"));
        
        // Set up permissions
        userPermissions.put("user1", Set.of("doc1", "doc2"));
        userPermissions.put("user2", Set.of("doc2"));
    }
    
    @Override
    public String readDocument(String documentId, String userId) {
        System.out.println("Reading document: " + documentId);
        Document doc = documents.get(documentId);
        return doc != null ? doc.getContent() : null;
    }
    
    @Override
    public void writeDocument(String documentId, String content, String userId) {
        System.out.println("Writing document: " + documentId);
        documents.put(documentId, new Document(documentId, "Document " + documentId, content));
    }
    
    @Override
    public void deleteDocument(String documentId, String userId) {
        System.out.println("Deleting document: " + documentId);
        documents.remove(documentId);
    }
}

// Access control proxy
public class AccessControlProxy implements DocumentService {
    private DocumentService realService;
    private Map<String, Set<String>> userPermissions;
    
    public AccessControlProxy(DocumentService realService, Map<String, Set<String>> userPermissions) {
        this.realService = realService;
        this.userPermissions = userPermissions;
    }
    
    @Override
    public String readDocument(String documentId, String userId) {
        if (!hasPermission(userId, documentId, "read")) {
            throw new SecurityException("User " + userId + " does not have read permission for document " + documentId);
        }
        return realService.readDocument(documentId, userId);
    }
    
    @Override
    public void writeDocument(String documentId, String content, String userId) {
        if (!hasPermission(userId, documentId, "write")) {
            throw new SecurityException("User " + userId + " does not have write permission for document " + documentId);
        }
        realService.writeDocument(documentId, content, userId);
    }
    
    @Override
    public void deleteDocument(String documentId, String userId) {
        if (!hasPermission(userId, documentId, "delete")) {
            throw new SecurityException("User " + userId + " does not have delete permission for document " + documentId);
        }
        realService.deleteDocument(documentId, userId);
    }
    
    private boolean hasPermission(String userId, String documentId, String action) {
        Set<String> permissions = userPermissions.get(userId);
        if (permissions == null) {
            return false;
        }
        
        // Check if user has access to this document
        return permissions.contains(documentId);
    }
}

// Document class
public class Document {
    private String id;
    private String title;
    private String content;
    
    public Document(String id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
    }
    
    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
}
```

## Virtual Proxy Example - Lazy Loading
```java
// Heavy object interface
public interface HeavyObject {
    void performOperation();
    String getData();
}

// Real heavy object
public class HeavyObjectImpl implements HeavyObject {
    private String data;
    
    public HeavyObjectImpl() {
        // Simulate expensive initialization
        System.out.println("Creating heavy object...");
        try {
            Thread.sleep(2000); // Simulate 2 seconds of work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.data = "Heavy data loaded";
        System.out.println("Heavy object created");
    }
    
    @Override
    public void performOperation() {
        System.out.println("Performing heavy operation");
    }
    
    @Override
    public String getData() {
        return data;
    }
}

// Virtual proxy for lazy loading
public class HeavyObjectProxy implements HeavyObject {
    private HeavyObject realObject;
    private boolean initialized = false;
    
    @Override
    public void performOperation() {
        if (!initialized) {
            initializeObject();
        }
        realObject.performOperation();
    }
    
    @Override
    public String getData() {
        if (!initialized) {
            initializeObject();
        }
        return realObject.getData();
    }
    
    private synchronized void initializeObject() {
        if (!initialized) {
            realObject = new HeavyObjectImpl();
            initialized = true;
        }
    }
}
```

## Smart Proxy Example - Logging and Monitoring
```java
// Service interface
public interface CalculatorService {
    int add(int a, int b);
    int multiply(int a, int b);
    int divide(int a, int b);
}

// Real service
public class CalculatorServiceImpl implements CalculatorService {
    @Override
    public int add(int a, int b) {
        return a + b;
    }
    
    @Override
    public int multiply(int a, int b) {
        return a * b;
    }
    
    @Override
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        return a / b;
    }
}

// Smart proxy with logging and monitoring
public class LoggingCalculatorProxy implements CalculatorService {
    private CalculatorService realService;
    private Map<String, Integer> methodCallCount;
    private Map<String, Long> totalExecutionTime;
    
    public LoggingCalculatorProxy(CalculatorService realService) {
        this.realService = realService;
        this.methodCallCount = new HashMap<>();
        this.totalExecutionTime = new HashMap<>();
    }
    
    @Override
    public int add(int a, int b) {
        return executeWithLogging("add", () -> realService.add(a, b), a, b);
    }
    
    @Override
    public int multiply(int a, int b) {
        return executeWithLogging("multiply", () -> realService.multiply(a, b), a, b);
    }
    
    @Override
    public int divide(int a, int b) {
        return executeWithLogging("divide", () -> realService.divide(a, b), a, b);
    }
    
    private int executeWithLogging(String methodName, CalculatorOperation operation, int a, int b) {
        long startTime = System.currentTimeMillis();
        
        try {
            System.out.println("Executing " + methodName + "(" + a + ", " + b + ")");
            int result = operation.execute();
            
            long executionTime = System.currentTimeMillis() - startTime;
            updateStatistics(methodName, executionTime);
            
            System.out.println("Result: " + result + " (execution time: " + executionTime + "ms)");
            return result;
            
        } catch (Exception e) {
            System.out.println("Error in " + methodName + ": " + e.getMessage());
            throw e;
        }
    }
    
    private void updateStatistics(String methodName, long executionTime) {
        methodCallCount.merge(methodName, 1, Integer::sum);
        totalExecutionTime.merge(methodName, executionTime, Long::sum);
    }
    
    public void printStatistics() {
        System.out.println("\n=== Calculator Statistics ===");
        for (String method : methodCallCount.keySet()) {
            int calls = methodCallCount.get(method);
            long totalTime = totalExecutionTime.get(method);
            double avgTime = (double) totalTime / calls;
            
            System.out.println(method + ": " + calls + " calls, " + 
                             "total time: " + totalTime + "ms, " + 
                             "avg time: " + String.format("%.2f", avgTime) + "ms");
        }
    }
    
    @FunctionalInterface
    private interface CalculatorOperation {
        int execute();
    }
}
```

## Pros
- Controls access to real objects
- Can add functionality without changing real objects
- Supports lazy initialization
- Can implement caching, logging, security
- Follows Single Responsibility Principle

## Cons
- Adds complexity
- Can introduce performance overhead
- May hide important functionality
- Can make debugging more difficult
