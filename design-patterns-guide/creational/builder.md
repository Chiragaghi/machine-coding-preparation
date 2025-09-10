# Builder Pattern

## Purpose
Construct complex objects step by step. Same construction process can create different representations.

## When to Use
- Object has many optional parameters
- Need to create objects with different configurations
- Want to avoid telescoping constructor anti-pattern

## Implementation

### Basic Builder
```java
public class Computer {
    private String cpu;
    private String ram;
    private String storage;
    private String gpu;
    private boolean hasWifi;
    
    private Computer(Builder builder) {
        this.cpu = builder.cpu;
        this.ram = builder.ram;
        this.storage = builder.storage;
        this.gpu = builder.gpu;
        this.hasWifi = builder.hasWifi;
    }
    
    public static class Builder {
        private String cpu;
        private String ram;
        private String storage;
        private String gpu;
        private boolean hasWifi = false;
        
        public Builder(String cpu, String ram) {
            this.cpu = cpu;
            this.ram = ram;
        }
        
        public Builder storage(String storage) {
            this.storage = storage;
            return this;
        }
        
        public Builder gpu(String gpu) {
            this.gpu = gpu;
            return this;
        }
        
        public Builder hasWifi(boolean hasWifi) {
            this.hasWifi = hasWifi;
            return this;
        }
        
        public Computer build() {
            return new Computer(this);
        }
    }
}

// Usage
Computer computer = new Computer.Builder("Intel i7", "16GB")
    .storage("512GB SSD")
    .gpu("RTX 3080")
    .hasWifi(true)
    .build();
```

## Machine Coding Example - User Profile
```java
public class UserProfile {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Address address;
    private List<String> preferences;
    
    private UserProfile(Builder builder) {
        this.username = builder.username;
        this.email = builder.email;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.phone = builder.phone;
        this.address = builder.address;
        this.preferences = builder.preferences;
    }
    
    public static class Builder {
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private Address address;
        private List<String> preferences = new ArrayList<>();
        
        public Builder(String username, String email) {
            this.username = username;
            this.email = email;
        }
        
        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        
        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }
        
        public Builder address(Address address) {
            this.address = address;
            return this;
        }
        
        public Builder addPreference(String preference) {
            this.preferences.add(preference);
            return this;
        }
        
        public UserProfile build() {
            validate();
            return new UserProfile(this);
        }
        
        private void validate() {
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("Username is required");
            }
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("Valid email is required");
            }
        }
    }
}
```

## Fluent Builder with Inheritance
```java
public abstract class Vehicle {
    protected String brand;
    protected String model;
    protected int year;
    
    protected Vehicle(Builder<?> builder) {
        this.brand = builder.brand;
        this.model = builder.model;
        this.year = builder.year;
    }
    
    public static abstract class Builder<T extends Builder<T>> {
        protected String brand;
        protected String model;
        protected int year;
        
        public T brand(String brand) {
            this.brand = brand;
            return self();
        }
        
        public T model(String model) {
            this.model = model;
            return self();
        }
        
        public T year(int year) {
            this.year = year;
            return self();
        }
        
        protected abstract T self();
        public abstract Vehicle build();
    }
}

public class Car extends Vehicle {
    private int doors;
    
    private Car(Builder builder) {
        super(builder);
        this.doors = builder.doors;
    }
    
    public static class Builder extends Vehicle.Builder<Builder> {
        private int doors;
        
        public Builder doors(int doors) {
            this.doors = doors;
            return this;
        }
        
        @Override
        protected Builder self() {
            return this;
        }
        
        @Override
        public Car build() {
            return new Car(this);
        }
    }
}
```

## Pros
- Flexible object creation
- Readable and maintainable code
- Immutable objects possible
- Validation in build method

## Cons
- More code required
- Can be overkill for simple objects
