
import java.util.*;

/**
 * Driver class for the Key-Value Store
 * Handles input parsing and output formatting
 */
public class KeyValueStoreDriver {
    private final KeyValueStore store;
    private final Scanner scanner;
    
    public KeyValueStoreDriver() {
        this.store = new KeyValueStore();
        this.scanner = new Scanner(System.in);
    }
    
    public void run() {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            
            if (line.equals("exit")) {
                break;
            }
            
            try {
                processCommand(line);
            } catch (Exception e) {
                System.out.println("Data Type Error");
            }
        }
        
        scanner.close();
    }
    
    private void processCommand(String line) throws Exception {
        String[] parts = line.split("\\s+");
        String command = parts[0];
        
        switch (command) {
            case "get":
                handleGet(parts);
                break;
            case "put":
                handlePut(parts);
                break;
            case "delete":
                handleDelete(parts);
                break;
            case "search":
                handleSearch(parts);
                break;
            case "keys":
                handleKeys();
                break;
            default:
                // Unknown command, ignore
                break;
        }
    }
    
    private void handleGet(String[] parts) {
        if (parts.length < 2) {
            return;
        }
        
        String key = parts[1];
        ValueObject value = store.get(key);
        
        if (value == null) {
            System.out.println("No entry found for " + key);
        } else {
            System.out.println(value.toString());
        }
    }
    
    private void handlePut(String[] parts) throws Exception {
        if (parts.length < 4 || parts.length % 2 != 0) {
            return; // Invalid number of arguments
        }
        
        String key = parts[1];
        List<KeyValueStore.Pair<String, String>> attributePairs = new ArrayList<>();
        
        for (int i = 2; i < parts.length; i += 2) {
            if (i + 1 < parts.length) {
                attributePairs.add(new KeyValueStore.Pair<>(parts[i], parts[i + 1]));
            }
        }
        
        store.put(key, attributePairs);
    }
    
    private void handleDelete(String[] parts) {
        if (parts.length < 2) {
            return;
        }
        
        String key = parts[1];
        store.delete(key);
    }
    
    private void handleSearch(String[] parts) {
        if (parts.length < 3) {
            return;
        }
        
        String attributeKey = parts[1];
        String attributeValue = parts[2];
        List<String> keys = store.search(attributeKey, attributeValue);
        
        if (keys.isEmpty()) {
            System.out.println();
        } else {
            System.out.println(String.join(",", keys));
        }
    }
    
    private void handleKeys() {
        List<String> keys = store.keys();
        
        if (keys.isEmpty()) {
            System.out.println();
        } else {
            System.out.println(String.join(",", keys));
        }
    }
    
    public static void main(String[] args) {
        KeyValueStoreDriver driver = new KeyValueStoreDriver();
        driver.run();
    }
}
