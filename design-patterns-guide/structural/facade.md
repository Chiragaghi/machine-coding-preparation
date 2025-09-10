# Facade Pattern

## Purpose
Provide a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

## When to Use
- Simplify complex subsystem interfaces
- Provide a simple interface to a complex system
- Decouple client code from subsystem classes
- Create a layered architecture

## Implementation

### Basic Facade Pattern
```java
// Complex subsystem classes
public class CPU {
    public void freeze() {
        System.out.println("CPU frozen");
    }
    
    public void jump(long position) {
        System.out.println("CPU jumping to position: " + position);
    }
    
    public void execute() {
        System.out.println("CPU executing");
    }
}

public class Memory {
    public void load(long position, byte[] data) {
        System.out.println("Memory loading data at position: " + position);
    }
}

public class HardDrive {
    public byte[] read(long lba, int size) {
        System.out.println("Hard drive reading " + size + " bytes from LBA " + lba);
        return new byte[size];
    }
}

// Facade
public class ComputerFacade {
    private CPU cpu;
    private Memory memory;
    private HardDrive hardDrive;
    
    public ComputerFacade() {
        this.cpu = new CPU();
        this.memory = new Memory();
        this.hardDrive = new HardDrive();
    }
    
    public void startComputer() {
        System.out.println("Starting computer...");
        cpu.freeze();
        memory.load(0, hardDrive.read(0, 1024));
        cpu.jump(0);
        cpu.execute();
        System.out.println("Computer started successfully");
    }
    
    public void shutdownComputer() {
        System.out.println("Shutting down computer...");
        cpu.freeze();
        System.out.println("Computer shutdown complete");
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        ComputerFacade computer = new ComputerFacade();
        computer.startComputer();
        // ... do work
        computer.shutdownComputer();
    }
}
```

## Machine Coding Example - Order Processing System
```java
// Complex subsystem classes
public class InventoryService {
    public boolean checkAvailability(String productId, int quantity) {
        System.out.println("Checking inventory for product: " + productId);
        return true; // Simplified
    }
    
    public void reserveItems(String productId, int quantity) {
        System.out.println("Reserving " + quantity + " items of product: " + productId);
    }
    
    public void releaseItems(String productId, int quantity) {
        System.out.println("Releasing " + quantity + " items of product: " + productId);
    }
}

public class PaymentService {
    public boolean processPayment(String paymentMethod, double amount) {
        System.out.println("Processing payment of $" + amount + " via " + paymentMethod);
        return true; // Simplified
    }
    
    public void refundPayment(String transactionId, double amount) {
        System.out.println("Refunding $" + amount + " for transaction: " + transactionId);
    }
}

public class ShippingService {
    public String createShipment(String orderId, String address) {
        System.out.println("Creating shipment for order: " + orderId);
        return "SHIP_" + System.currentTimeMillis();
    }
    
    public void trackShipment(String shipmentId) {
        System.out.println("Tracking shipment: " + shipmentId);
    }
}

public class NotificationService {
    public void sendOrderConfirmation(String customerEmail, String orderId) {
        System.out.println("Sending order confirmation to: " + customerEmail);
    }
    
    public void sendShippingNotification(String customerEmail, String shipmentId) {
        System.out.println("Sending shipping notification to: " + customerEmail);
    }
}

// Order processing facade
public class OrderProcessingFacade {
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private ShippingService shippingService;
    private NotificationService notificationService;
    
    public OrderProcessingFacade() {
        this.inventoryService = new InventoryService();
        this.paymentService = new PaymentService();
        this.shippingService = new ShippingService();
        this.notificationService = new NotificationService();
    }
    
    public String processOrder(OrderRequest request) {
        try {
            // Step 1: Check inventory
            if (!inventoryService.checkAvailability(request.getProductId(), request.getQuantity())) {
                throw new RuntimeException("Product not available");
            }
            
            // Step 2: Reserve items
            inventoryService.reserveItems(request.getProductId(), request.getQuantity());
            
            // Step 3: Process payment
            if (!paymentService.processPayment(request.getPaymentMethod(), request.getTotalAmount())) {
                inventoryService.releaseItems(request.getProductId(), request.getQuantity());
                throw new RuntimeException("Payment failed");
            }
            
            // Step 4: Create shipment
            String shipmentId = shippingService.createShipment(request.getOrderId(), request.getShippingAddress());
            
            // Step 5: Send notifications
            notificationService.sendOrderConfirmation(request.getCustomerEmail(), request.getOrderId());
            notificationService.sendShippingNotification(request.getCustomerEmail(), shipmentId);
            
            return shipmentId;
            
        } catch (Exception e) {
            // Rollback operations
            rollbackOrder(request);
            throw e;
        }
    }
    
    public void cancelOrder(String orderId, String productId, int quantity) {
        System.out.println("Cancelling order: " + orderId);
        
        // Release reserved items
        inventoryService.releaseItems(productId, quantity);
        
        // Process refund
        paymentService.refundPayment(orderId, 0.0); // Simplified
        
        System.out.println("Order cancelled successfully");
    }
    
    private void rollbackOrder(OrderRequest request) {
        System.out.println("Rolling back order: " + request.getOrderId());
        inventoryService.releaseItems(request.getProductId(), request.getQuantity());
    }
}

// Order request class
public class OrderRequest {
    private String orderId;
    private String productId;
    private int quantity;
    private double totalAmount;
    private String paymentMethod;
    private String customerEmail;
    private String shippingAddress;
    
    // Constructor and getters
    public OrderRequest(String orderId, String productId, int quantity, 
                       double totalAmount, String paymentMethod, 
                       String customerEmail, String shippingAddress) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
    }
    
    // Getters
    public String getOrderId() { return orderId; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getCustomerEmail() { return customerEmail; }
    public String getShippingAddress() { return shippingAddress; }
}
```

## Real-world Example - Database Facade
```java
// Database subsystem classes
public class ConnectionPool {
    public Connection getConnection() {
        System.out.println("Getting database connection");
        return new Connection();
    }
    
    public void releaseConnection(Connection connection) {
        System.out.println("Releasing database connection");
    }
}

public class QueryExecutor {
    public ResultSet executeQuery(Connection connection, String query) {
        System.out.println("Executing query: " + query);
        return new ResultSet();
    }
    
    public int executeUpdate(Connection connection, String query) {
        System.out.println("Executing update: " + query);
        return 1;
    }
}

public class TransactionManager {
    public void beginTransaction(Connection connection) {
        System.out.println("Beginning transaction");
    }
    
    public void commitTransaction(Connection connection) {
        System.out.println("Committing transaction");
    }
    
    public void rollbackTransaction(Connection connection) {
        System.out.println("Rolling back transaction");
    }
}

// Database facade
public class DatabaseFacade {
    private ConnectionPool connectionPool;
    private QueryExecutor queryExecutor;
    private TransactionManager transactionManager;
    
    public DatabaseFacade() {
        this.connectionPool = new ConnectionPool();
        this.queryExecutor = new QueryExecutor();
        this.transactionManager = new TransactionManager();
    }
    
    public List<Map<String, Object>> find(String table, Map<String, Object> criteria) {
        Connection connection = null;
        try {
            connection = connectionPool.getConnection();
            String query = buildSelectQuery(table, criteria);
            ResultSet resultSet = queryExecutor.executeQuery(connection, query);
            return convertResultSetToList(resultSet);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
    
    public int save(String table, Map<String, Object> data) {
        Connection connection = null;
        try {
            connection = connectionPool.getConnection();
            transactionManager.beginTransaction(connection);
            
            String query = buildInsertQuery(table, data);
            int result = queryExecutor.executeUpdate(connection, query);
            
            transactionManager.commitTransaction(connection);
            return result;
        } catch (Exception e) {
            if (connection != null) {
                transactionManager.rollbackTransaction(connection);
            }
            throw new RuntimeException("Database operation failed", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
    
    public int update(String table, Map<String, Object> data, Map<String, Object> criteria) {
        Connection connection = null;
        try {
            connection = connectionPool.getConnection();
            transactionManager.beginTransaction(connection);
            
            String query = buildUpdateQuery(table, data, criteria);
            int result = queryExecutor.executeUpdate(connection, query);
            
            transactionManager.commitTransaction(connection);
            return result;
        } catch (Exception e) {
            if (connection != null) {
                transactionManager.rollbackTransaction(connection);
            }
            throw new RuntimeException("Database operation failed", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
    
    private String buildSelectQuery(String table, Map<String, Object> criteria) {
        // Simplified query building
        return "SELECT * FROM " + table + " WHERE " + criteria.keySet().iterator().next() + " = ?";
    }
    
    private String buildInsertQuery(String table, Map<String, Object> data) {
        // Simplified query building
        return "INSERT INTO " + table + " VALUES (?)";
    }
    
    private String buildUpdateQuery(String table, Map<String, Object> data, Map<String, Object> criteria) {
        // Simplified query building
        return "UPDATE " + table + " SET column = ? WHERE id = ?";
    }
    
    private List<Map<String, Object>> convertResultSetToList(ResultSet resultSet) {
        // Simplified conversion
        return new ArrayList<>();
    }
}

// Simplified classes for example
class Connection {}
class ResultSet {}
```

## Pros
- Simplifies complex subsystems
- Reduces coupling between client and subsystem
- Provides a single entry point
- Makes subsystem easier to use

## Cons
- Can become a "god object" if not designed carefully
- May limit flexibility for advanced users
- Can hide important subsystem functionality
