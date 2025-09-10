import java.util.*;

// User class
class User {
    private String userId;
    private String name;
    private String email;
    
    public User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }
    
    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    
    @Override
    public String toString() {
        return name + " (" + userId + ")";
    }
}

// Balance class to track who owes whom
class Balance {
    private String debtor;  // Who owes money
    private String creditor; // Who is owed money
    private double amount;
    
    public Balance(String debtor, String creditor, double amount) {
        this.debtor = debtor;
        this.creditor = creditor;
        this.amount = amount;
    }
    
    public void addAmount(double amount) {
        this.amount += amount;
    }
    
    public void subtractAmount(double amount) {
        this.amount -= amount;
    }
    
    // Getters
    public String getDebtor() { return debtor; }
    public String getCreditor() { return creditor; }
    public double getAmount() { return amount; }
    
    @Override
    public String toString() {
        return debtor + " owes " + creditor + " $" + String.format("%.2f", amount);
    }
}

// Split strategy interface
interface SplitStrategy {
    List<Split> calculateSplits(double totalAmount, List<String> participants, Map<String, Double> splitDetails);
}

// Split class
class Split {
    private String userId;
    private double amount;
    
    public Split(String userId, double amount) {
        this.userId = userId;
        this.amount = amount;
    }
    
    // Getters
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }
}

// Equal split strategy
class EqualSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> calculateSplits(double totalAmount, List<String> participants, Map<String, Double> splitDetails) {
        List<Split> splits = new ArrayList<>();
        double amountPerPerson = totalAmount / participants.size();
        
        for (String participant : participants) {
            splits.add(new Split(participant, amountPerPerson));
        }
        
        return splits;
    }
}

// Exact split strategy
class ExactSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> calculateSplits(double totalAmount, List<String> participants, Map<String, Double> splitDetails) {
        List<Split> splits = new ArrayList<>();
        
        for (String participant : participants) {
            double amount = splitDetails.getOrDefault(participant, 0.0);
            splits.add(new Split(participant, amount));
        }
        
        return splits;
    }
}

// Percentage split strategy
class PercentageSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> calculateSplits(double totalAmount, List<String> participants, Map<String, Double> splitDetails) {
        List<Split> splits = new ArrayList<>();
        
        for (String participant : participants) {
            double percentage = splitDetails.getOrDefault(participant, 0.0);
            double amount = (totalAmount * percentage) / 100.0;
            splits.add(new Split(participant, amount));
        }
        
        return splits;
    }
}

// Expense types enum
enum ExpenseType {
    EQUAL, EXACT, PERCENTAGE
}

// Abstract Expense class
abstract class Expense {
    protected String expenseId;
    protected String paidBy;
    protected double amount;
    protected String description;
    protected List<String> participants;
    protected SplitStrategy splitStrategy;
    protected List<Split> splits;
    
    public Expense(String paidBy, double amount, String description, List<String> participants) {
        this.expenseId = UUID.randomUUID().toString();
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
        this.participants = new ArrayList<>(participants);
    }
    
    public abstract void calculateSplits();
    
    // Getters
    public String getExpenseId() { return expenseId; }
    public String getPaidBy() { return paidBy; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public List<String> getParticipants() { return participants; }
    public List<Split> getSplits() { return splits; }
}

// Equal expense
class EqualExpense extends Expense {
    public EqualExpense(String paidBy, double amount, String description, List<String> participants) {
        super(paidBy, amount, description, participants);
        this.splitStrategy = new EqualSplitStrategy();
    }
    
    @Override
    public void calculateSplits() {
        this.splits = splitStrategy.calculateSplits(amount, participants, new HashMap<>());
    }
}

// Exact expense
class ExactExpense extends Expense {
    private Map<String, Double> exactAmounts;
    
    public ExactExpense(String paidBy, double amount, String description, 
                       List<String> participants, Map<String, Double> exactAmounts) {
        super(paidBy, amount, description, participants);
        this.exactAmounts = exactAmounts;
        this.splitStrategy = new ExactSplitStrategy();
    }
    
    @Override
    public void calculateSplits() {
        this.splits = splitStrategy.calculateSplits(amount, participants, exactAmounts);
    }
}

// Percentage expense
class PercentageExpense extends Expense {
    private Map<String, Double> percentages;
    
    public PercentageExpense(String paidBy, double amount, String description, 
                           List<String> participants, Map<String, Double> percentages) {
        super(paidBy, amount, description, participants);
        this.percentages = percentages;
        this.splitStrategy = new PercentageSplitStrategy();
    }
    
    @Override
    public void calculateSplits() {
        this.splits = splitStrategy.calculateSplits(amount, participants, percentages);
    }
}

// Expense factory
class ExpenseFactory {
    public static Expense createExpense(ExpenseType type, String paidBy, double amount, 
                                      String description, List<String> participants, 
                                      Map<String, Double> splitDetails) {
        switch (type) {
            case EQUAL:
                return new EqualExpense(paidBy, amount, description, participants);
            case EXACT:
                return new ExactExpense(paidBy, amount, description, participants, splitDetails);
            case PERCENTAGE:
                return new PercentageExpense(paidBy, amount, description, participants, splitDetails);
            default:
                throw new IllegalArgumentException("Invalid expense type");
        }
    }
}

// Balance manager
class BalanceManager {
    private Map<String, Map<String, Double>> balances; // userId -> {otherUserId -> amount}
    
    public BalanceManager() {
        this.balances = new HashMap<>();
    }
    
    public void addExpense(Expense expense) {
        String paidBy = expense.getPaidBy();
        List<Split> splits = expense.getSplits();
        
        for (Split split : splits) {
            String participant = split.getUserId();
            double amount = split.getAmount();
            
            if (!participant.equals(paidBy)) {
                // Participant owes money to the person who paid
                addBalance(participant, paidBy, amount);
            }
        }
    }
    
    private void addBalance(String debtor, String creditor, double amount) {
        balances.computeIfAbsent(debtor, k -> new HashMap<>());
        balances.computeIfAbsent(creditor, k -> new HashMap<>());
        
        // Add debt
        balances.get(debtor).merge(creditor, amount, Double::sum);
        
        // Reduce reverse debt if exists
        double reverseDebt = balances.get(creditor).getOrDefault(debtor, 0.0);
        if (reverseDebt > 0) {
            double netAmount = amount - reverseDebt;
            if (netAmount > 0) {
                balances.get(debtor).put(creditor, netAmount);
                balances.get(creditor).remove(debtor);
            } else if (netAmount < 0) {
                balances.get(creditor).put(debtor, Math.abs(netAmount));
                balances.get(debtor).remove(creditor);
            } else {
                balances.get(debtor).remove(creditor);
                balances.get(creditor).remove(debtor);
            }
        }
    }
    
    public Map<String, Double> getBalanceForUser(String userId) {
        return balances.getOrDefault(userId, new HashMap<>());
    }
    
    public void settleUp(String debtor, String creditor, double amount) {
        Map<String, Double> debtorBalances = balances.get(debtor);
        if (debtorBalances != null && debtorBalances.containsKey(creditor)) {
            double currentDebt = debtorBalances.get(creditor);
            if (amount >= currentDebt) {
                debtorBalances.remove(creditor);
                System.out.println(debtor + " settled up with " + creditor + " for $" + currentDebt);
            } else {
                debtorBalances.put(creditor, currentDebt - amount);
                System.out.println(debtor + " partially settled with " + creditor + " for $" + amount);
            }
        } else {
            System.out.println("No debt found between " + debtor + " and " + creditor);
        }
    }
    
    public void showAllBalances() {
        System.out.println("\n=== All Balances ===");
        for (Map.Entry<String, Map<String, Double>> entry : balances.entrySet()) {
            String debtor = entry.getKey();
            Map<String, Double> debts = entry.getValue();
            
            if (!debts.isEmpty()) {
                for (Map.Entry<String, Double> debt : debts.entrySet()) {
                    System.out.println(debtor + " owes " + debt.getKey() + " $" + 
                                     String.format("%.2f", debt.getValue()));
                }
            }
        }
    }
}

// Main Splitwise application
class SplitwiseApp {
    private Map<String, User> users;
    private List<Expense> expenses;
    private BalanceManager balanceManager;
    
    public SplitwiseApp() {
        this.users = new HashMap<>();
        this.expenses = new ArrayList<>();
        this.balanceManager = new BalanceManager();
    }
    
    public void addUser(User user) {
        users.put(user.getUserId(), user);
        System.out.println("User added: " + user);
    }
    
    public void addExpense(ExpenseType type, String paidBy, double amount, 
                          String description, List<String> participants, 
                          Map<String, Double> splitDetails) {
        if (!users.containsKey(paidBy)) {
            System.out.println("User " + paidBy + " not found");
            return;
        }
        
        for (String participant : participants) {
            if (!users.containsKey(participant)) {
                System.out.println("User " + participant + " not found");
                return;
            }
        }
        
        Expense expense = ExpenseFactory.createExpense(type, paidBy, amount, description, participants, splitDetails);
        expense.calculateSplits();
        expenses.add(expense);
        balanceManager.addExpense(expense);
        
        System.out.println("Expense added: " + description + " - $" + amount + " paid by " + paidBy);
    }
    
    public void showBalanceForUser(String userId) {
        if (!users.containsKey(userId)) {
            System.out.println("User " + userId + " not found");
            return;
        }
        
        Map<String, Double> balance = balanceManager.getBalanceForUser(userId);
        User user = users.get(userId);
        
        System.out.println("\n=== Balance for " + user.getName() + " ===");
        if (balance.isEmpty()) {
            System.out.println("No balances");
        } else {
            for (Map.Entry<String, Double> entry : balance.entrySet()) {
                String otherUser = users.get(entry.getKey()).getName();
                System.out.println(user.getName() + " owes " + otherUser + " $" + 
                                 String.format("%.2f", entry.getValue()));
            }
        }
    }
    
    public void showAllBalances() {
        balanceManager.showAllBalances();
    }
    
    public void settleUp(String debtor, String creditor, double amount) {
        balanceManager.settleUp(debtor, creditor, amount);
    }
    
    public void showExpenseHistory() {
        System.out.println("\n=== Expense History ===");
        for (Expense expense : expenses) {
            System.out.println("Expense: " + expense.getDescription() + 
                             " - $" + expense.getAmount() + 
                             " paid by " + users.get(expense.getPaidBy()).getName());
        }
    }
}

// Main class for testing
public class SplitwiseAppMain {
    public static void main(String[] args) {
        SplitwiseApp app = new SplitwiseApp();
        
        // Add users
        app.addUser(new User("u1", "Alice", "alice@example.com"));
        app.addUser(new User("u2", "Bob", "bob@example.com"));
        app.addUser(new User("u3", "Charlie", "charlie@example.com"));
        
        // Add equal expense
        List<String> participants1 = Arrays.asList("u1", "u2", "u3");
        app.addExpense(ExpenseType.EQUAL, "u1", 300.0, "Dinner", participants1, new HashMap<>());
        
        // Add exact expense
        Map<String, Double> exactSplit = new HashMap<>();
        exactSplit.put("u2", 100.0);
        exactSplit.put("u3", 200.0);
        List<String> participants2 = Arrays.asList("u1", "u2", "u3");
        app.addExpense(ExpenseType.EXACT, "u2", 300.0, "Movie tickets", participants2, exactSplit);
        
        // Add percentage expense
        Map<String, Double> percentageSplit = new HashMap<>();
        percentageSplit.put("u1", 50.0);
        percentageSplit.put("u2", 30.0);
        percentageSplit.put("u3", 20.0);
        List<String> participants3 = Arrays.asList("u1", "u2", "u3");
        app.addExpense(ExpenseType.PERCENTAGE, "u3", 200.0, "Groceries", participants3, percentageSplit);
        
        // Show balances
        app.showAllBalances();
        
        // Show individual balance
        app.showBalanceForUser("u1");
        
        // Settle up
        app.settleUp("u2", "u1", 50.0);
        
        // Show updated balances
        app.showAllBalances();
        
        // Show expense history
        app.showExpenseHistory();
    }
}
