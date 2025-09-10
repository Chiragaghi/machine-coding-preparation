# Factory Pattern

## Purpose
Create objects without specifying their exact class. Delegate object creation to factory methods.

## When to Use
- Object creation logic is complex
- Need to create objects based on runtime conditions
- Want to decouple object creation from usage

## Implementation

### Simple Factory
```java
public class VehicleFactory {
    public static Vehicle createVehicle(String type, String licensePlate) {
        switch (type.toLowerCase()) {
            case "car":
                return new Car(licensePlate);
            case "bike":
                return new Bike(licensePlate);
            case "truck":
                return new Truck(licensePlate);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
}

// Usage
Vehicle car = VehicleFactory.createVehicle("car", "ABC123");
```

### Factory Method Pattern
```java
// Abstract creator
public abstract class PaymentProcessor {
    public abstract Payment createPayment(double amount);
    
    public void processPayment(double amount) {
        Payment payment = createPayment(amount);
        payment.process();
    }
}

// Concrete creators
public class CreditCardProcessor extends PaymentProcessor {
    @Override
    public Payment createPayment(double amount) {
        return new CreditCardPayment(amount);
    }
}

public class PayPalProcessor extends PaymentProcessor {
    @Override
    public Payment createPayment(double amount) {
        return new PayPalPayment(amount);
    }
}
```

## Machine Coding Example - Parking Lot
```java
public class VehicleFactory {
    public static Vehicle createVehicle(VehicleType type, String licensePlate) {
        switch (type) {
            case CAR:
                return new Car(licensePlate, VehicleSize.MEDIUM);
            case BIKE:
                return new Bike(licensePlate, VehicleSize.SMALL);
            case TRUCK:
                return new Truck(licensePlate, VehicleSize.LARGE);
            default:
                throw new IllegalArgumentException("Invalid vehicle type");
        }
    }
}

public enum VehicleType {
    CAR, BIKE, TRUCK
}

public enum VehicleSize {
    SMALL, MEDIUM, LARGE
}
```

## Abstract Factory Pattern
```java
// Abstract factory
public interface UIFactory {
    Button createButton();
    Dialog createDialog();
}

// Concrete factories
public class WindowsUIFactory implements UIFactory {
    public Button createButton() {
        return new WindowsButton();
    }
    
    public Dialog createDialog() {
        return new WindowsDialog();
    }
}

public class MacUIFactory implements UIFactory {
    public Button createButton() {
        return new MacButton();
    }
    
    public Dialog createDialog() {
        return new MacDialog();
    }
}
```

## Pros
- Decouples object creation from usage
- Easy to add new types
- Centralizes creation logic

## Cons
- Can become complex with many types
- May violate Open/Closed Principle if not designed well
