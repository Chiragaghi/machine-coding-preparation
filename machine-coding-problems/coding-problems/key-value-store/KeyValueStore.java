
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory key-value store implementation
 * Uses ConcurrentHashMap for thread safety
 */
public class KeyValueStore {
    private final Map<String, ValueObject> store;
    private final Map<String, DataType> globalAttributeTypes;
    
    public KeyValueStore() {
        this.store = new ConcurrentHashMap<>();
        this.globalAttributeTypes = new ConcurrentHashMap<>();
    }
    
    /**
     * Gets the value object for a given key
     * @param key the key to retrieve
     * @return the value object or null if key doesn't exist
     */
    public ValueObject get(String key) {
        return store.get(key);
    }
    
    /**
     * Puts a key-value pair into the store
     * @param key the key
     * @param attributePairs list of attribute key-value pairs
     * @throws ValueObject.DataTypeException if data type consistency is violated
     */
    public void put(String key, List<Pair<String, String>> attributePairs) throws ValueObject.DataTypeException {
        // First validate all attributes against global types
        for (Pair<String, String> pair : attributePairs) {
            DataType detectedType = detectDataType(pair.getValue());
            String attributeKey = pair.getKey();
            
            if (globalAttributeTypes.containsKey(attributeKey)) {
                DataType existingType = globalAttributeTypes.get(attributeKey);
                if (existingType != detectedType) {
                    throw new ValueObject.DataTypeException("Data type mismatch for attribute: " + attributeKey);
                }
            } else {
                globalAttributeTypes.put(attributeKey, detectedType);
            }
        }
        
        // If validation passes, create the value object
        ValueObject valueObject = new ValueObject();
        for (Pair<String, String> pair : attributePairs) {
            valueObject.addAttribute(pair.getKey(), pair.getValue());
        }
        
        store.put(key, valueObject);
    }
    
    /**
     * Detects the data type of a string value
     */
    private DataType detectDataType(String value) {
        if ("true".equals(value) || "false".equals(value)) {
            return DataType.BOOLEAN;
        }
        
        try {
            Integer.parseInt(value);
            return DataType.INTEGER;
        } catch (NumberFormatException e) {
            // Not an integer, try double
        }
        
        try {
            Double.parseDouble(value);
            return DataType.DOUBLE;
        } catch (NumberFormatException e) {
            // Not a double, treat as string
        }
        
        return DataType.STRING;
    }
    
    /**
     * Deletes a key from the store
     * @param key the key to delete
     */
    public void delete(String key) {
        store.remove(key);
    }
    
    /**
     * Searches for keys that have a specific attribute key-value pair
     * @param attributeKey the attribute key to search for
     * @param attributeValue the attribute value to match
     * @return list of keys that match the criteria, sorted alphabetically
     */
    public List<String> search(String attributeKey, String attributeValue) {
        return store.entrySet().stream()
                .filter(entry -> entry.getValue().hasAttributeValue(attributeKey, attributeValue))
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Returns all keys in the store, sorted alphabetically
     * @return list of all keys
     */
    public List<String> keys() {
        return store.keySet().stream()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Simple Pair class to hold attribute key-value pairs
     */
    public static class Pair<K, V> {
        private final K key;
        private final V value;
        
        public Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }
        
        public K getKey() {
            return key;
        }
        
        public V getValue() {
            return value;
        }
    }
}
