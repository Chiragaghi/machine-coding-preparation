# Strategy Pattern

## Purpose
Define a family of algorithms, encapsulate each one, and make them interchangeable. Strategy lets the algorithm vary independently from clients.

## When to Use
- Multiple ways to perform a task
- Need to switch algorithms at runtime
- Avoid conditional statements for algorithm selection

## Implementation

### Basic Strategy Pattern
```java
// Strategy interface
public interface PaymentStrategy {
    void pay(double amount);
}

// Concrete strategies
public class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    private String cvv;
    
    public CreditCardPayment(String cardNumber, String cvv) {
        this.cardNumber = cardNumber;
        this.cvv = cvv;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using Credit Card ending in " + 
                          cardNumber.substring(cardNumber.length() - 4));
    }
}

public class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using PayPal account: " + email);
    }
}

public class BankTransferPayment implements PaymentStrategy {
    private String accountNumber;
    
    public BankTransferPayment(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " via bank transfer to account: " + accountNumber);
    }
}

// Context
public class PaymentProcessor {
    private PaymentStrategy paymentStrategy;
    
    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }
    
    public void processPayment(double amount) {
        if (paymentStrategy == null) {
            throw new IllegalStateException("Payment strategy not set");
        }
        paymentStrategy.pay(amount);
    }
}

// Usage
PaymentProcessor processor = new PaymentProcessor();
processor.setPaymentStrategy(new CreditCardPayment("1234567890123456", "123"));
processor.processPayment(100.0);

processor.setPaymentStrategy(new PayPalPayment("user@example.com"));
processor.processPayment(50.0);
```

## Machine Coding Example - Sorting Algorithm
```java
// Strategy interface
public interface SortingStrategy {
    void sort(int[] array);
    String getAlgorithmName();
}

// Concrete strategies
public class BubbleSortStrategy implements SortingStrategy {
    @Override
    public void sort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }
        }
    }
    
    @Override
    public String getAlgorithmName() {
        return "Bubble Sort";
    }
}

public class QuickSortStrategy implements SortingStrategy {
    @Override
    public void sort(int[] array) {
        quickSort(array, 0, array.length - 1);
    }
    
    private void quickSort(int[] array, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(array, low, high);
            quickSort(array, low, pivotIndex - 1);
            quickSort(array, pivotIndex + 1, high);
        }
    }
    
    private int partition(int[] array, int low, int high) {
        int pivot = array[high];
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            if (array[j] < pivot) {
                i++;
                swap(array, i, j);
            }
        }
        swap(array, i + 1, high);
        return i + 1;
    }
    
    private void swap(int[] array, int i, int j) {
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
    
    @Override
    public String getAlgorithmName() {
        return "Quick Sort";
    }
}

public class MergeSortStrategy implements SortingStrategy {
    @Override
    public void sort(int[] array) {
        mergeSort(array, 0, array.length - 1);
    }
    
    private void mergeSort(int[] array, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(array, left, mid);
            mergeSort(array, mid + 1, right);
            merge(array, left, mid, right);
        }
    }
    
    private void merge(int[] array, int left, int mid, int right) {
        int[] temp = new int[right - left + 1];
        int i = left, j = mid + 1, k = 0;
        
        while (i <= mid && j <= right) {
            if (array[i] <= array[j]) {
                temp[k++] = array[i++];
            } else {
                temp[k++] = array[j++];
            }
        }
        
        while (i <= mid) temp[k++] = array[i++];
        while (j <= right) temp[k++] = array[j++];
        
        for (i = left; i <= right; i++) {
            array[i] = temp[i - left];
        }
    }
    
    @Override
    public String getAlgorithmName() {
        return "Merge Sort";
    }
}

// Context
public class Sorter {
    private SortingStrategy strategy;
    
    public void setStrategy(SortingStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void sortArray(int[] array) {
        if (strategy == null) {
            throw new IllegalStateException("Sorting strategy not set");
        }
        
        long startTime = System.currentTimeMillis();
        strategy.sort(array);
        long endTime = System.currentTimeMillis();
        
        System.out.println("Sorted using " + strategy.getAlgorithmName() + 
                          " in " + (endTime - startTime) + "ms");
    }
}
```

## Real-world Example - Compression Strategy
```java
// Strategy interface
public interface CompressionStrategy {
    byte[] compress(byte[] data);
    byte[] decompress(byte[] compressedData);
    String getAlgorithmName();
}

// Concrete strategies
public class ZipCompression implements CompressionStrategy {
    @Override
    public byte[] compress(byte[] data) {
        System.out.println("Compressing using ZIP algorithm");
        // Simulate compression
        return ("ZIP:" + new String(data)).getBytes();
    }
    
    @Override
    public byte[] decompress(byte[] compressedData) {
        System.out.println("Decompressing ZIP data");
        String data = new String(compressedData);
        return data.substring(4).getBytes(); // Remove "ZIP:" prefix
    }
    
    @Override
    public String getAlgorithmName() {
        return "ZIP";
    }
}

public class RarCompression implements CompressionStrategy {
    @Override
    public byte[] compress(byte[] data) {
        System.out.println("Compressing using RAR algorithm");
        return ("RAR:" + new String(data)).getBytes();
    }
    
    @Override
    public byte[] decompress(byte[] compressedData) {
        System.out.println("Decompressing RAR data");
        String data = new String(compressedData);
        return data.substring(4).getBytes();
    }
    
    @Override
    public String getAlgorithmName() {
        return "RAR";
    }
}

// Context
public class FileCompressor {
    private CompressionStrategy strategy;
    
    public void setCompressionStrategy(CompressionStrategy strategy) {
        this.strategy = strategy;
    }
    
    public byte[] compressFile(byte[] fileData) {
        if (strategy == null) {
            throw new IllegalStateException("Compression strategy not set");
        }
        return strategy.compress(fileData);
    }
    
    public byte[] decompressFile(byte[] compressedData) {
        if (strategy == null) {
            throw new IllegalStateException("Compression strategy not set");
        }
        return strategy.decompress(compressedData);
    }
}
```

## Strategy with Factory
```java
public class PaymentStrategyFactory {
    public static PaymentStrategy createStrategy(String type, Map<String, String> params) {
        switch (type.toLowerCase()) {
            case "creditcard":
                return new CreditCardPayment(
                    params.get("cardNumber"), 
                    params.get("cvv")
                );
            case "paypal":
                return new PayPalPayment(params.get("email"));
            case "banktransfer":
                return new BankTransferPayment(params.get("accountNumber"));
            default:
                throw new IllegalArgumentException("Unknown payment type: " + type);
        }
    }
}

// Usage
Map<String, String> params = new HashMap<>();
params.put("cardNumber", "1234567890123456");
params.put("cvv", "123");

PaymentStrategy strategy = PaymentStrategyFactory.createStrategy("creditcard", params);
PaymentProcessor processor = new PaymentProcessor();
processor.setPaymentStrategy(strategy);
processor.processPayment(100.0);
```

## Pros
- Algorithms can be switched at runtime
- Eliminates conditional statements
- Open/Closed Principle
- Easy to add new strategies

## Cons
- Increases number of classes
- Client must know about different strategies
- Communication overhead between context and strategies
