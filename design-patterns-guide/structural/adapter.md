# Adapter Pattern

## Purpose
Allow incompatible interfaces to work together. Acts as a bridge between two incompatible interfaces.

## When to Use
- Integrating third-party libraries
- Legacy system integration
- Interface compatibility issues

## Implementation

### Object Adapter
```java
// Target interface
public interface MediaPlayer {
    void play(String audioType, String fileName);
}

// Adaptee (existing class)
public class Mp4Player {
    public void playMp4(String fileName) {
        System.out.println("Playing mp4 file: " + fileName);
    }
}

public class VlcPlayer {
    public void playVlc(String fileName) {
        System.out.println("Playing vlc file: " + fileName);
    }
}

// Adapter
public class MediaAdapter implements MediaPlayer {
    private Mp4Player mp4Player;
    private VlcPlayer vlcPlayer;
    
    public MediaAdapter(String audioType) {
        if (audioType.equalsIgnoreCase("mp4")) {
            mp4Player = new Mp4Player();
        } else if (audioType.equalsIgnoreCase("vlc")) {
            vlcPlayer = new VlcPlayer();
        }
    }
    
    @Override
    public void play(String audioType, String fileName) {
        if (audioType.equalsIgnoreCase("mp4")) {
            mp4Player.playMp4(fileName);
        } else if (audioType.equalsIgnoreCase("vlc")) {
            vlcPlayer.playVlc(fileName);
        }
    }
}

// Client
public class AudioPlayer implements MediaPlayer {
    private MediaAdapter mediaAdapter;
    
    @Override
    public void play(String audioType, String fileName) {
        if (audioType.equalsIgnoreCase("mp3")) {
            System.out.println("Playing mp3 file: " + fileName);
        } else if (audioType.equalsIgnoreCase("mp4") || audioType.equalsIgnoreCase("vlc")) {
            mediaAdapter = new MediaAdapter(audioType);
            mediaAdapter.play(audioType, fileName);
        } else {
            System.out.println("Unsupported audio type: " + audioType);
        }
    }
}
```

## Machine Coding Example - Payment Gateway Integration
```java
// Target interface
public interface PaymentProcessor {
    boolean processPayment(double amount, String currency);
}

// Legacy payment system (Adaptee)
public class LegacyPaymentSystem {
    public boolean chargeCard(String cardNumber, double amount) {
        System.out.println("Charging card " + cardNumber + " amount: $" + amount);
        return true;
    }
}

// New payment system (Adaptee)
public class ModernPaymentAPI {
    public PaymentResult processPayment(PaymentRequest request) {
        System.out.println("Processing payment via modern API: " + request.getAmount());
        return new PaymentResult(true, "Payment successful");
    }
}

// Adapter for legacy system
public class LegacyPaymentAdapter implements PaymentProcessor {
    private LegacyPaymentSystem legacySystem;
    
    public LegacyPaymentAdapter(LegacyPaymentSystem legacySystem) {
        this.legacySystem = legacySystem;
    }
    
    @Override
    public boolean processPayment(double amount, String currency) {
        // Convert to legacy format
        String cardNumber = "1234-5678-9012-3456"; // In real app, get from user
        return legacySystem.chargeCard(cardNumber, amount);
    }
}

// Adapter for modern system
public class ModernPaymentAdapter implements PaymentProcessor {
    private ModernPaymentAPI modernAPI;
    
    public ModernPaymentAdapter(ModernPaymentAPI modernAPI) {
        this.modernAPI = modernAPI;
    }
    
    @Override
    public boolean processPayment(double amount, String currency) {
        PaymentRequest request = new PaymentRequest(amount, currency);
        PaymentResult result = modernAPI.processPayment(request);
        return result.isSuccess();
    }
}
```

## Class Adapter (Using Inheritance)
```java
// Target
public interface Target {
    void request();
}

// Adaptee
public class Adaptee {
    public void specificRequest() {
        System.out.println("Adaptee specific request");
    }
}

// Class Adapter
public class ClassAdapter extends Adaptee implements Target {
    @Override
    public void request() {
        specificRequest();
    }
}
```

## Real-world Example - Database Adapter
```java
// Target interface
public interface Database {
    void connect();
    void query(String sql);
    void disconnect();
}

// MySQL (Adaptee)
public class MySQLDatabase {
    public void mysqlConnect() {
        System.out.println("Connected to MySQL");
    }
    
    public void mysqlQuery(String sql) {
        System.out.println("MySQL Query: " + sql);
    }
    
    public void mysqlDisconnect() {
        System.out.println("Disconnected from MySQL");
    }
}

// PostgreSQL (Adaptee)
public class PostgreSQLDatabase {
    public void postgresConnect() {
        System.out.println("Connected to PostgreSQL");
    }
    
    public void postgresQuery(String sql) {
        System.out.println("PostgreSQL Query: " + sql);
    }
    
    public void postgresDisconnect() {
        System.out.println("Disconnected from PostgreSQL");
    }
}

// MySQL Adapter
public class MySQLAdapter implements Database {
    private MySQLDatabase mysql;
    
    public MySQLAdapter(MySQLDatabase mysql) {
        this.mysql = mysql;
    }
    
    @Override
    public void connect() {
        mysql.mysqlConnect();
    }
    
    @Override
    public void query(String sql) {
        mysql.mysqlQuery(sql);
    }
    
    @Override
    public void disconnect() {
        mysql.mysqlDisconnect();
    }
}
```

## Pros
- Allows incompatible interfaces to work together
- Reuses existing code
- Single Responsibility Principle

## Cons
- Adds complexity
- Can make code harder to understand
