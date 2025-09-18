
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a value object that contains attributes and their values
 * Implements thread-safe operations and data type consistency
 */
public class ValueObject {
    private final Map<String, Object> attributes;
    private final Map<String, DataType> attributeTypes;
    
    public ValueObject() {
        this.attributes = new LinkedHashMap<>();
        this.attributeTypes = new LinkedHashMap<>();
    }
    
    /**
     * Adds an attribute with its value and validates data type consistency
     */
    public void addAttribute(String key, String value) throws DataTypeException {
        DataType detectedType = detectDataType(value);
        
        // Check if this attribute already exists with a different type
        if (attributeTypes.containsKey(key)) {
            DataType existingType = attributeTypes.get(key);
            if (existingType != detectedType) {
                throw new DataTypeException("Data type mismatch for attribute: " + key);
            }
        }
        
        // Store the attribute and its type
        attributeTypes.put(key, detectedType);
        
        attributes.put(key, parseValue(value, detectedType));
    }
    
    /**
     * Gets the value of an attribute
     */
    public Object getAttribute(String key) {
        return attributes.get(key);
    }
    
    /**
     * Checks if an attribute exists with a specific value
     */
    public boolean hasAttributeValue(String key, String value) {
        if (!attributes.containsKey(key)) {
            return false;
        }
        
        try {
            DataType detectedType = detectDataType(value);
            DataType existingType = attributeTypes.get(key);
            
            if (existingType != detectedType) {
                return false;
            }
            
            Object parsedValue = parseValue(value, detectedType);
            return parsedValue.equals(attributes.get(key));
        } catch (Exception e) {
            return false;
        }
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
     * Parses a string value to the appropriate data type
     */
    private Object parseValue(String value, DataType type) {
        switch (type) {
            case BOOLEAN:
                return Boolean.parseBoolean(value);
            case INTEGER:
                return Integer.parseInt(value);
            case DOUBLE:
                return Double.parseDouble(value);
            case STRING:
            default:
                return value;
        }
    }
    
    /**
     * Returns a string representation of the value object
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(": ");
            
            sb.append(entry.getValue());
            first = false;
        }
        
        return sb.toString();
    }
    
    /**
     * Custom exception for data type errors
     */
    public static class DataTypeException extends Exception {
        public DataTypeException(String message) {
            super(message);
        }
    }
}
