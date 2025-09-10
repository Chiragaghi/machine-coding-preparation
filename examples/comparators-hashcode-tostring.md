# Comparators, hashCode & toString Guide

## 🎯 Quick Reference

### Comparator vs Comparable
| Aspect | Comparable | Comparator |
|--------|------------|------------|
| **Interface** | `implements Comparable<T>` | `implements Comparator<T>` |
| **Method** | `compareTo(T other)` | `compare(T o1, T o2)` |
| **Location** | Inside the class | Separate class or lambda |
| **Natural Order** | Defines natural ordering | Custom ordering |
| **Multiple Orders** | Only one | Multiple comparators |

## 📊 Comparator Examples

### 1. Basic Comparator Usage
```java
// Using lambda expressions (Java 8+)
List<Person> people = Arrays.asList(
    new Person("Alice", 25),
    new Person("Bob", 30),
    new Person("Charlie", 20)
);

// Sort by age (ascending)
people.sort((p1, p2) -> Integer.compare(p1.getAge(), p2.getAge()));

// Sort by name (ascending)
people.sort((p1, p2) -> p1.getName().compareTo(p2.getName()));

// Sort by age (descending)
people.sort((p1, p2) -> Integer.compare(p2.getAge(), p1.getAge()));

// Using Comparator.comparing()
people.sort(Comparator.comparing(Person::getAge));
people.sort(Comparator.comparing(Person::getName));
people.sort(Comparator.comparing(Person::getAge).reversed());
```

### 2. Multiple Field Sorting
```java
// Sort by age, then by name
people.sort(Comparator.comparing(Person::getAge)
    .thenComparing(Person::getName));

// Sort by department, then by salary (descending), then by name
employees.sort(Comparator.comparing(Employee::getDepartment)
    .thenComparing(Employee::getSalary, Comparator.reverseOrder())
    .thenComparing(Employee::getName));
```

### 3. Custom Comparator Classes
```java
// Age comparator
public class AgeComparator implements Comparator<Person> {
    @Override
    public int compare(Person p1, Person p2) {
        return Integer.compare(p1.getAge(), p2.getAge());
    }
}

// Name comparator (case-insensitive)
public class NameComparator implements Comparator<Person> {
    @Override
    public int compare(Person p1, Person p2) {
        return p1.getName().toLowerCase().compareTo(p2.getName().toLowerCase());
    }
}

// Usage
people.sort(new AgeComparator());
people.sort(new NameComparator());
```

### 4. Advanced Comparator Techniques
```java
// Null-safe comparator
people.sort(Comparator.comparing(Person::getName, 
    Comparator.nullsLast(String::compareTo)));

// Custom comparison logic
people.sort((p1, p2) -> {
    // Custom logic: sort by age group first, then by name
    int ageGroup1 = p1.getAge() / 10;
    int ageGroup2 = p2.getAge() / 10;
    
    if (ageGroup1 != ageGroup2) {
        return Integer.compare(ageGroup1, ageGroup2);
    }
    return p1.getName().compareTo(p2.getName());
});

// Chaining comparators
people.sort(Comparator.comparing(Person::getAge)
    .thenComparing(Person::getName)
    .thenComparing(Person::getCity));
```

## 🔧 hashCode() Implementation

### 1. Basic hashCode Rules
```java
public class Person {
    private String name;
    private int age;
    private String email;
    
    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + age;
        result = 31 * result + (email != null ? email.hashCode() : 0);
        return result;
    }
}
```

### 2. Using Objects.hash() (Java 7+)
```java
@Override
public int hashCode() {
    return Objects.hash(name, age, email);
}
```

### 3. Using Lombok (if available)
```java
@EqualsAndHashCode
public class Person {
    private String name;
    private int age;
    private String email;
}
```

### 4. hashCode Best Practices
```java
public class Employee {
    private String id;
    private String name;
    private Department department;
    private LocalDate joinDate;
    
    @Override
    public int hashCode() {
        // Use immutable fields for hashCode
        // Include all fields used in equals()
        return Objects.hash(id, name, department, joinDate);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Employee employee = (Employee) obj;
        return Objects.equals(id, employee.id) &&
               Objects.equals(name, employee.name) &&
               Objects.equals(department, employee.department) &&
               Objects.equals(joinDate, employee.joinDate);
    }
}
```

## 📝 toString() Implementation

### 1. Basic toString()
```java
public class Person {
    private String name;
    private int age;
    private String email;
    
    @Override
    public String toString() {
        return "Person{" +
               "name='" + name + '\'' +
               ", age=" + age +
               ", email='" + email + '\'' +
               '}';
    }
}
```

### 2. Using String.format()
```java
@Override
public String toString() {
    return String.format("Person{name='%s', age=%d, email='%s'}", 
                        name, age, email);
}
```

### 3. Using StringBuilder (for complex objects)
```java
@Override
public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("Person{");
    sb.append("name='").append(name).append('\'');
    sb.append(", age=").append(age);
    sb.append(", email='").append(email).append('\'');
    sb.append('}');
    return sb.toString();
}
```

### 4. toString() for Collections
```java
public class Department {
    private String name;
    private List<Employee> employees;
    
    @Override
    public String toString() {
        return "Department{" +
               "name='" + name + '\'' +
               ", employees=" + employees +
               '}';
    }
}
```

## 🚀 Machine Coding Examples

### 1. Sorting in Parking Lot System
```java
// Sort parking spots by floor, then by spot number
spots.sort(Comparator.comparing(ParkingSpot::getFloorNumber)
    .thenComparing(ParkingSpot::getSpotNumber));

// Sort vehicles by type, then by license plate
vehicles.sort(Comparator.comparing(Vehicle::getType)
    .thenComparing(Vehicle::getLicensePlate));
```

### 2. Priority Queue with Custom Comparator
```java
// Task scheduler with priority
Queue<Task> taskQueue = new PriorityQueue<>((t1, t2) -> {
    // Higher priority first, then by creation time
    int priorityCompare = Integer.compare(t2.getPriority(), t1.getPriority());
    if (priorityCompare != 0) return priorityCompare;
    return t1.getCreatedAt().compareTo(t2.getCreatedAt());
});

// Emergency room patient queue
Queue<Patient> patientQueue = new PriorityQueue<>((p1, p2) -> {
    // Critical patients first, then by arrival time
    int severityCompare = Integer.compare(p2.getSeverity(), p1.getSeverity());
    if (severityCompare != 0) return severityCompare;
    return p1.getArrivalTime().compareTo(p2.getArrivalTime());
});
```

### 3. TreeMap with Custom Comparator
```java
// Sort by value instead of key
Map<String, Integer> scores = new TreeMap<>((k1, k2) -> 
    scores.get(k1).compareTo(scores.get(k2)));

// Case-insensitive TreeMap
Map<String, String> caseInsensitiveMap = new TreeMap<>(
    String.CASE_INSENSITIVE_ORDER);
```

### 4. HashSet with Custom Objects
```java
public class Book {
    private String isbn;
    private String title;
    private String author;
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Book book = (Book) obj;
        return Objects.equals(isbn, book.isbn);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
    
    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s'}", 
                           isbn, title, author);
    }
}
```

## 💡 Pro Tips

### 1. Comparator Best Practices
```java
// ✅ Good: Use Comparator.comparing()
people.sort(Comparator.comparing(Person::getAge));

// ❌ Avoid: Manual comparison
people.sort((p1, p2) -> p1.getAge() - p2.getAge()); // Can overflow

// ✅ Good: Safe comparison
people.sort((p1, p2) -> Integer.compare(p1.getAge(), p2.getAge()));
```

### 2. hashCode() Best Practices
```java
// ✅ Good: Use Objects.hash()
@Override
public int hashCode() {
    return Objects.hash(name, age, email);
}

// ❌ Avoid: Inconsistent with equals
@Override
public int hashCode() {
    return name.hashCode(); // Only using name, but equals uses all fields
}
```

### 3. toString() Best Practices
```java
// ✅ Good: Include all important fields
@Override
public String toString() {
    return "Person{name='" + name + "', age=" + age + "}";
}

// ❌ Avoid: Too much information
@Override
public String toString() {
    return "Person{name='" + name + "', age=" + age + 
           ", internalId=" + internalId + ", debugInfo=" + debugInfo + "}";
}
```

## 🔧 Common Patterns

### 1. Natural Ordering with Comparable
```java
public class Student implements Comparable<Student> {
    private String name;
    private int grade;
    
    @Override
    public int compareTo(Student other) {
        // First by grade (descending), then by name (ascending)
        int gradeCompare = Integer.compare(other.grade, this.grade);
        if (gradeCompare != 0) return gradeCompare;
        return this.name.compareTo(other.name);
    }
}
```

### 2. Multiple Comparators for Different Use Cases
```java
public class Product {
    private String name;
    private double price;
    private int rating;
    
    // Comparator for price sorting
    public static final Comparator<Product> BY_PRICE = 
        Comparator.comparing(Product::getPrice);
    
    // Comparator for rating sorting
    public static final Comparator<Product> BY_RATING = 
        Comparator.comparing(Product::getRating).reversed();
    
    // Comparator for name sorting
    public static final Comparator<Product> BY_NAME = 
        Comparator.comparing(Product::getName);
}
```

### 3. Complex Sorting Logic
```java
// Sort employees by department, then by salary (descending), then by name
employees.sort(Comparator.comparing(Employee::getDepartment)
    .thenComparing(Employee::getSalary, Comparator.reverseOrder())
    .thenComparing(Employee::getName));

// Sort products by availability, then by price
products.sort(Comparator.comparing(Product::isAvailable, Comparator.reverseOrder())
    .thenComparing(Product::getPrice));
```

Remember: **Always implement equals() and hashCode() together, and make sure they're consistent!** 🎯
