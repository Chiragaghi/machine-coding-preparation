# Observer Pattern

## Purpose
Define a one-to-many dependency between objects. When one object changes state, all dependents are notified automatically.

## When to Use
- One object needs to notify multiple objects about changes
- Loose coupling between objects
- Event-driven systems

## Implementation

### Basic Observer Pattern
```java
// Subject interface
public interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

// Observer interface
public interface Observer {
    void update(String message);
}

// Concrete subject
public class NewsAgency implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String news;
    
    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(news);
        }
    }
    
    public void setNews(String news) {
        this.news = news;
        notifyObservers();
    }
}

// Concrete observers
public class NewsChannel implements Observer {
    private String name;
    
    public NewsChannel(String name) {
        this.name = name;
    }
    
    @Override
    public void update(String news) {
        System.out.println(name + " received news: " + news);
    }
}

// Usage
NewsAgency agency = new NewsAgency();
NewsChannel channel1 = new NewsChannel("CNN");
NewsChannel channel2 = new NewsChannel("BBC");

agency.registerObserver(channel1);
agency.registerObserver(channel2);

agency.setNews("Breaking: Important news!");
```

## Machine Coding Example - Stock Price System
```java
// Subject
public interface StockSubject {
    void addObserver(StockObserver observer);
    void removeObserver(StockObserver observer);
    void notifyObservers();
}

// Observer
public interface StockObserver {
    void update(String stockSymbol, double price);
}

// Concrete subject
public class Stock implements StockSubject {
    private String symbol;
    private double price;
    private List<StockObserver> observers = new ArrayList<>();
    
    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }
    
    public void setPrice(double price) {
        this.price = price;
        notifyObservers();
    }
    
    @Override
    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers() {
        for (StockObserver observer : observers) {
            observer.update(symbol, price);
        }
    }
}

// Concrete observers
public class Investor implements StockObserver {
    private String name;
    private double threshold;
    
    public Investor(String name, double threshold) {
        this.name = name;
        this.threshold = threshold;
    }
    
    @Override
    public void update(String stockSymbol, double price) {
        if (price > threshold) {
            System.out.println(name + " should consider selling " + stockSymbol + " at $" + price);
        } else {
            System.out.println(name + " monitoring " + stockSymbol + " at $" + price);
        }
    }
}

public class Portfolio implements StockObserver {
    private String name;
    private Map<String, Integer> holdings = new HashMap<>();
    
    public Portfolio(String name) {
        this.name = name;
    }
    
    public void addHolding(String stockSymbol, int quantity) {
        holdings.put(stockSymbol, quantity);
    }
    
    @Override
    public void update(String stockSymbol, double price) {
        if (holdings.containsKey(stockSymbol)) {
            int quantity = holdings.get(stockSymbol);
            double value = quantity * price;
            System.out.println(name + " portfolio: " + stockSymbol + " value = $" + value);
        }
    }
}
```

## Real-world Example - Event System
```java
// Event interface
public interface Event {
    String getType();
    Object getData();
}

// Concrete event
public class UserLoginEvent implements Event {
    private String username;
    private long timestamp;
    
    public UserLoginEvent(String username) {
        this.username = username;
        this.timestamp = System.currentTimeMillis();
    }
    
    @Override
    public String getType() {
        return "USER_LOGIN";
    }
    
    @Override
    public Object getData() {
        return Map.of("username", username, "timestamp", timestamp);
    }
}

// Event subject
public class EventBus implements Subject {
    private List<Observer> observers = new ArrayList<>();
    
    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers() {
        // This would be called with specific event
    }
    
    public void publishEvent(Event event) {
        for (Observer observer : observers) {
            observer.update(event.getType(), event.getData());
        }
    }
}

// Event observers
public class LoggingService implements Observer {
    @Override
    public void update(String message) {
        System.out.println("[LOG] " + message);
    }
}

public class AnalyticsService implements Observer {
    @Override
    public void update(String message) {
        System.out.println("[ANALYTICS] Processing: " + message);
    }
}

public class NotificationService implements Observer {
    @Override
    public void update(String message) {
        System.out.println("[NOTIFICATION] " + message);
    }
}
```

## Push vs Pull Model
```java
// Push model - Subject pushes data to observers
public interface PushObserver {
    void update(String stockSymbol, double price, double volume, long timestamp);
}

// Pull model - Observers pull data from subject
public interface PullObserver {
    void update(StockSubject subject);
}

public class PullStockObserver implements PullObserver {
    @Override
    public void update(StockSubject subject) {
        // Observer pulls specific data it needs
        if (subject instanceof Stock) {
            Stock stock = (Stock) subject;
            System.out.println("Stock: " + stock.getSymbol() + ", Price: " + stock.getPrice());
        }
    }
}
```

## Pros
- Loose coupling between subject and observers
- Dynamic relationships
- Broadcast communication
- Open/Closed Principle

## Cons
- Memory leaks if observers not removed
- Unexpected updates
- Debugging can be difficult
