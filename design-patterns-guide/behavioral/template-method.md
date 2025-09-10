# Template Method Pattern

## Purpose
Define the skeleton of an algorithm in a method, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

## When to Use
- Common algorithm structure with varying steps
- Avoid code duplication
- Control the algorithm flow
- Framework development

## Implementation

### Basic Template Method
```java
// Abstract class with template method
public abstract class DataProcessor {
    // Template method - defines the algorithm structure
    public final void processData(String data) {
        String validatedData = validateData(data);
        String processedData = process(validatedData);
        String formattedData = formatData(processedData);
        saveData(formattedData);
    }
    
    // Common implementation
    private String validateData(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("Data cannot be null or empty");
        }
        System.out.println("Data validated successfully");
        return data.trim();
    }
    
    // Abstract method - must be implemented by subclasses
    protected abstract String process(String data);
    
    // Hook method - can be overridden by subclasses
    protected String formatData(String data) {
        return data.toUpperCase();
    }
    
    // Common implementation
    private void saveData(String data) {
        System.out.println("Data saved: " + data);
    }
}

// Concrete implementations
public class TextProcessor extends DataProcessor {
    @Override
    protected String process(String data) {
        System.out.println("Processing text data...");
        return data.replaceAll("[^a-zA-Z0-9\\s]", ""); // Remove special characters
    }
}

public class NumberProcessor extends DataProcessor {
    @Override
    protected String process(String data) {
        System.out.println("Processing number data...");
        return data.replaceAll("[^0-9.]", ""); // Keep only numbers and decimal point
    }
    
    @Override
    protected String formatData(String data) {
        return String.format("%.2f", Double.parseDouble(data));
    }
}
```

## Machine Coding Example - Payment Processing
```java
// Abstract payment processor
public abstract class PaymentProcessor {
    // Template method
    public final PaymentResult processPayment(PaymentRequest request) {
        validatePayment(request);
        PaymentResult result = executePayment(request);
        logPayment(request, result);
        return result;
    }
    
    // Common validation
    private void validatePayment(PaymentRequest request) {
        if (request.getAmount() <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }
        if (request.getCurrency() == null || request.getCurrency().isEmpty()) {
            throw new IllegalArgumentException("Currency is required");
        }
        System.out.println("Payment validation successful");
    }
    
    // Abstract method - different for each payment type
    protected abstract PaymentResult executePayment(PaymentRequest request);
    
    // Hook method - can be overridden
    protected void logPayment(PaymentRequest request, PaymentResult result) {
        System.out.println("Payment logged: " + request.getAmount() + " " + request.getCurrency());
    }
}

// Payment request and result classes
public class PaymentRequest {
    private double amount;
    private String currency;
    private String paymentMethod;
    private Map<String, String> paymentDetails;
    
    public PaymentRequest(double amount, String currency, String paymentMethod, Map<String, String> paymentDetails) {
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.paymentDetails = paymentDetails;
    }
    
    // Getters
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public Map<String, String> getPaymentDetails() { return paymentDetails; }
}

public class PaymentResult {
    private boolean success;
    private String transactionId;
    private String message;
    
    public PaymentResult(boolean success, String transactionId, String message) {
        this.success = success;
        this.transactionId = transactionId;
        this.message = message;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getTransactionId() { return transactionId; }
    public String getMessage() { return message; }
}

// Concrete payment processors
public class CreditCardProcessor extends PaymentProcessor {
    @Override
    protected PaymentResult executePayment(PaymentRequest request) {
        System.out.println("Processing credit card payment...");
        
        String cardNumber = request.getPaymentDetails().get("cardNumber");
        String cvv = request.getPaymentDetails().get("cvv");
        
        // Simulate credit card processing
        if (isValidCard(cardNumber, cvv)) {
            String transactionId = "CC_" + System.currentTimeMillis();
            return new PaymentResult(true, transactionId, "Credit card payment successful");
        } else {
            return new PaymentResult(false, null, "Invalid card details");
        }
    }
    
    @Override
    protected void logPayment(PaymentRequest request, PaymentResult result) {
        super.logPayment(request, result);
        System.out.println("Credit card transaction ID: " + result.getTransactionId());
    }
    
    private boolean isValidCard(String cardNumber, String cvv) {
        return cardNumber != null && cardNumber.length() == 16 && 
               cvv != null && cvv.length() == 3;
    }
}

public class PayPalProcessor extends PaymentProcessor {
    @Override
    protected PaymentResult executePayment(PaymentRequest request) {
        System.out.println("Processing PayPal payment...");
        
        String email = request.getPaymentDetails().get("email");
        String password = request.getPaymentDetails().get("password");
        
        // Simulate PayPal processing
        if (isValidPayPalAccount(email, password)) {
            String transactionId = "PP_" + System.currentTimeMillis();
            return new PaymentResult(true, transactionId, "PayPal payment successful");
        } else {
            return new PaymentResult(false, null, "Invalid PayPal credentials");
        }
    }
    
    private boolean isValidPayPalAccount(String email, String password) {
        return email != null && email.contains("@") && 
               password != null && password.length() >= 6;
    }
}

public class BankTransferProcessor extends PaymentProcessor {
    @Override
    protected PaymentResult executePayment(PaymentRequest request) {
        System.out.println("Processing bank transfer...");
        
        String accountNumber = request.getPaymentDetails().get("accountNumber");
        String routingNumber = request.getPaymentDetails().get("routingNumber");
        
        // Simulate bank transfer processing
        if (isValidBankAccount(accountNumber, routingNumber)) {
            String transactionId = "BT_" + System.currentTimeMillis();
            return new PaymentResult(true, transactionId, "Bank transfer successful");
        } else {
            return new PaymentResult(false, null, "Invalid bank account details");
        }
    }
    
    @Override
    protected void logPayment(PaymentRequest request, PaymentResult result) {
        super.logPayment(request, result);
        System.out.println("Bank transfer initiated for account: " + 
                          request.getPaymentDetails().get("accountNumber"));
    }
    
    private boolean isValidBankAccount(String accountNumber, String routingNumber) {
        return accountNumber != null && accountNumber.length() >= 8 && 
               routingNumber != null && routingNumber.length() == 9;
    }
}
```

## Real-world Example - Game Development
```java
// Abstract game template
public abstract class Game {
    // Template method
    public final void play() {
        initializeGame();
        while (!isGameOver()) {
            playTurn();
        }
        endGame();
    }
    
    // Common implementation
    private void initializeGame() {
        System.out.println("Initializing game...");
        setupBoard();
        setupPlayers();
        System.out.println("Game initialized successfully");
    }
    
    // Abstract methods - must be implemented by subclasses
    protected abstract void setupBoard();
    protected abstract void setupPlayers();
    protected abstract void playTurn();
    protected abstract boolean isGameOver();
    
    // Hook method - can be overridden
    protected void endGame() {
        System.out.println("Game ended");
    }
}

// Concrete game implementations
public class ChessGame extends Game {
    private String[][] board;
    private List<String> players;
    private int currentPlayer;
    
    @Override
    protected void setupBoard() {
        board = new String[8][8];
        // Initialize chess board
        System.out.println("Chess board setup complete");
    }
    
    @Override
    protected void setupPlayers() {
        players = Arrays.asList("Player 1 (White)", "Player 2 (Black)");
        currentPlayer = 0;
        System.out.println("Chess players setup complete");
    }
    
    @Override
    protected void playTurn() {
        System.out.println(players.get(currentPlayer) + " is playing...");
        // Simulate chess move
        System.out.println("Move made");
        currentPlayer = (currentPlayer + 1) % 2;
    }
    
    @Override
    protected boolean isGameOver() {
        // Simulate game over condition
        return Math.random() < 0.1; // 10% chance to end
    }
    
    @Override
    protected void endGame() {
        System.out.println("Chess game ended. Winner: " + players.get((currentPlayer + 1) % 2));
    }
}

public class TicTacToeGame extends Game {
    private char[][] board;
    private List<String> players;
    private int currentPlayer;
    private int moves;
    
    @Override
    protected void setupBoard() {
        board = new char[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = '-';
            }
        }
        System.out.println("Tic-tac-toe board setup complete");
    }
    
    @Override
    protected void setupPlayers() {
        players = Arrays.asList("Player X", "Player O");
        currentPlayer = 0;
        moves = 0;
        System.out.println("Tic-tac-toe players setup complete");
    }
    
    @Override
    protected void playTurn() {
        System.out.println(players.get(currentPlayer) + " is playing...");
        // Simulate move
        moves++;
        currentPlayer = (currentPlayer + 1) % 2;
    }
    
    @Override
    protected boolean isGameOver() {
        return moves >= 9; // All squares filled
    }
    
    @Override
    protected void endGame() {
        System.out.println("Tic-tac-toe game ended. Total moves: " + moves);
    }
}
```

## Advanced Example - Data Processing Pipeline
```java
// Abstract data processing pipeline
public abstract class DataProcessingPipeline {
    // Template method
    public final List<ProcessedData> process(List<RawData> rawDataList) {
        List<RawData> validatedData = validateData(rawDataList);
        List<RawData> cleanedData = cleanData(validatedData);
        List<ProcessedData> processedData = transformData(cleanedData);
        List<ProcessedData> enrichedData = enrichData(processedData);
        List<ProcessedData> finalData = applyBusinessRules(enrichedData);
        
        return finalData;
    }
    
    // Common validation
    private List<RawData> validateData(List<RawData> rawDataList) {
        System.out.println("Validating data...");
        return rawDataList.stream()
                .filter(data -> data != null && data.isValid())
                .collect(Collectors.toList());
    }
    
    // Abstract methods
    protected abstract List<RawData> cleanData(List<RawData> data);
    protected abstract List<ProcessedData> transformData(List<RawData> data);
    protected abstract List<ProcessedData> enrichData(List<ProcessedData> data);
    
    // Hook methods
    protected List<ProcessedData> applyBusinessRules(List<ProcessedData> data) {
        System.out.println("Applying default business rules...");
        return data;
    }
}

// Data classes
public class RawData {
    private String id;
    private String content;
    private boolean valid;
    
    public RawData(String id, String content) {
        this.id = id;
        this.content = content;
        this.valid = true;
    }
    
    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
    public String getId() { return id; }
    public String getContent() { return content; }
}

public class ProcessedData {
    private String id;
    private String processedContent;
    private Map<String, Object> metadata;
    
    public ProcessedData(String id, String processedContent) {
        this.id = id;
        this.processedContent = processedContent;
        this.metadata = new HashMap<>();
    }
    
    // Getters and setters
    public String getId() { return id; }
    public String getProcessedContent() { return processedContent; }
    public Map<String, Object> getMetadata() { return metadata; }
}
```

## Pros
- Code reuse through common algorithm structure
- Easy to add new implementations
- Controls algorithm flow
- Follows Open/Closed Principle

## Cons
- Can be rigid if algorithm structure changes
- Inheritance-based (not composition)
- Can lead to deep inheritance hierarchies
