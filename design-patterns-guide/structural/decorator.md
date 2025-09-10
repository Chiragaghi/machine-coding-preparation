# Decorator Pattern

## Purpose
Add new functionality to objects dynamically without altering their structure. Provides flexible alternative to subclassing.

## When to Use
- Add responsibilities to objects at runtime
- When subclassing is impractical
- Need to add/remove features dynamically

## Implementation

### Basic Decorator
```java
// Component interface
public interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete component
public class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 2.0;
    }
    
    @Override
    public String getDescription() {
        return "Simple coffee";
    }
}

// Base decorator
public abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;
    
    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
    
    @Override
    public double getCost() {
        return coffee.getCost();
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription();
    }
}

// Concrete decorators
public class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.5;
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", milk";
    }
}

public class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.2;
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", sugar";
    }
}

// Usage
Coffee coffee = new SimpleCoffee();
coffee = new MilkDecorator(coffee);
coffee = new SugarDecorator(coffee);

System.out.println(coffee.getDescription()); // "Simple coffee, milk, sugar"
System.out.println(coffee.getCost()); // 2.7
```

## Machine Coding Example - Text Editor
```java
// Component
public interface TextComponent {
    String getText();
    void setText(String text);
}

// Concrete component
public class PlainText implements TextComponent {
    private String text;
    
    @Override
    public String getText() {
        return text;
    }
    
    @Override
    public void setText(String text) {
        this.text = text;
    }
}

// Base decorator
public abstract class TextDecorator implements TextComponent {
    protected TextComponent textComponent;
    
    public TextDecorator(TextComponent textComponent) {
        this.textComponent = textComponent;
    }
    
    @Override
    public String getText() {
        return textComponent.getText();
    }
    
    @Override
    public void setText(String text) {
        textComponent.setText(text);
    }
}

// Concrete decorators
public class BoldDecorator extends TextDecorator {
    public BoldDecorator(TextComponent textComponent) {
        super(textComponent);
    }
    
    @Override
    public String getText() {
        return "<b>" + textComponent.getText() + "</b>";
    }
}

public class ItalicDecorator extends TextDecorator {
    public ItalicDecorator(TextComponent textComponent) {
        super(textComponent);
    }
    
    @Override
    public String getText() {
        return "<i>" + textComponent.getText() + "</i>";
    }
}

public class UnderlineDecorator extends TextDecorator {
    public UnderlineDecorator(TextComponent textComponent) {
        super(textComponent);
    }
    
    @Override
    public String getText() {
        return "<u>" + textComponent.getText() + "</u>";
    }
}
```

## Real-world Example - File I/O
```java
// Component
public interface DataSource {
    void writeData(String data);
    String readData();
}

// Concrete component
public class FileDataSource implements DataSource {
    private String filename;
    
    public FileDataSource(String filename) {
        this.filename = filename;
    }
    
    @Override
    public void writeData(String data) {
        System.out.println("Writing to file " + filename + ": " + data);
    }
    
    @Override
    public String readData() {
        return "Data from file " + filename;
    }
}

// Base decorator
public abstract class DataSourceDecorator implements DataSource {
    protected DataSource dataSource;
    
    public DataSourceDecorator(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @Override
    public void writeData(String data) {
        dataSource.writeData(data);
    }
    
    @Override
    public String readData() {
        return dataSource.readData();
    }
}

// Encryption decorator
public class EncryptionDecorator extends DataSourceDecorator {
    public EncryptionDecorator(DataSource dataSource) {
        super(dataSource);
    }
    
    @Override
    public void writeData(String data) {
        String encrypted = encrypt(data);
        dataSource.writeData(encrypted);
    }
    
    @Override
    public String readData() {
        String encrypted = dataSource.readData();
        return decrypt(encrypted);
    }
    
    private String encrypt(String data) {
        return "ENCRYPTED(" + data + ")";
    }
    
    private String decrypt(String data) {
        return data.replace("ENCRYPTED(", "").replace(")", "");
    }
}

// Compression decorator
public class CompressionDecorator extends DataSourceDecorator {
    public CompressionDecorator(DataSource dataSource) {
        super(dataSource);
    }
    
    @Override
    public void writeData(String data) {
        String compressed = compress(data);
        dataSource.writeData(compressed);
    }
    
    @Override
    public String readData() {
        String compressed = dataSource.readData();
        return decompress(compressed);
    }
    
    private String compress(String data) {
        return "COMPRESSED(" + data + ")";
    }
    
    private String decompress(String data) {
        return data.replace("COMPRESSED(", "").replace(")", "");
    }
}

// Usage
DataSource dataSource = new FileDataSource("data.txt");
dataSource = new CompressionDecorator(dataSource);
dataSource = new EncryptionDecorator(dataSource);

dataSource.writeData("Hello World");
String data = dataSource.readData();
```

## Pros
- Add behavior dynamically
- Flexible alternative to inheritance
- Follows Open/Closed Principle
- Can combine multiple decorators

## Cons
- Can result in many small objects
- Hard to debug decorated objects
- Order of decorators matters
