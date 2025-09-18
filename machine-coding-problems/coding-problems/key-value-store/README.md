# In-Memory Key-Value Store

A thread-safe, in-memory key-value store implementation similar to Redis, built in Java.

## Features

- **Thread-safe operations** using ConcurrentHashMap
- **Data type consistency** validation for attributes
- **Flexible value objects** with string, integer, double, and boolean support
- **Search functionality** by attribute key-value pairs
- **Complete CRUD operations** (Create, Read, Update, Delete)

## Supported Data Types

- **String**: Any text value
- **Integer**: Whole numbers (e.g., 30, -5)
- **Double**: Decimal numbers (e.g., 30000.00, 3.14)
- **Boolean**: true/false values

## API Methods

- `get(String key)` - Retrieve value object for a key
- `put(String key, List<Pair<String, String>> attributes)` - Store/update key-value pair
- `delete(String key)` - Remove key from store
- `search(String attributeKey, String attributeValue)` - Find keys by attribute
- `keys()` - Get all keys in sorted order

## Usage

Compile and run the driver:

```bash
javac *.java
java KeyValueStoreDriver
```

### Sample Commands

```
put sde_bootcamp title SDE-Bootcamp price 30000.00 enrolled false estimated_time 30
get sde_bootcamp
keys
put sde_kickstart title SDE-Kickstart price 4000 enrolled true estimated_time 8
search price 30000.00
delete sde_bootcamp
exit
```

### Expected Output

```
title: SDE-Bootcamp, price: 30000.0, enrolled: false, estimated_time: 30
sde_bootcamp
sde_bootcamp
sde_bootcamp,sde_kickstart
sde_bootcamp
sde_kickstart
```

## Design Patterns Used

1. **Value Object Pattern** - `ValueObject` class encapsulates attribute data with behavior
   - Encapsulates related data and operations in a single cohesive unit
   - Provides immutable-like behavior with validation

2. **Factory Method Pattern** - Data type detection and object creation
   - `detectDataType()` method acts as a factory for determining data types
   - `parseValue()` method creates appropriate object instances based on type

3. **Strategy Pattern** - Different parsing strategies for different data types
   - Each data type (STRING, INTEGER, DOUBLE, BOOLEAN) has its own parsing strategy
   - Encapsulated in the `parseValue()` method with switch statement

4. **Template Method Pattern** - Consistent validation and processing flow
   - `addAttribute()` method follows a template: detect type → validate → store
   - Same pattern used in `put()` method: validate all → create object → store

5. **Registry Pattern** - Global data type registry
   - `globalAttributeTypes` maintains a registry of attribute types across the system
   - Ensures consistency across all value objects

6. **Command Pattern** - Command processing in driver class
   - Each command (get, put, delete, search, keys) is processed as a separate command
   - `processCommand()` method acts as command dispatcher

7. **Builder Pattern** - Building complex value objects
   - Value objects are built incrementally by adding attributes one by one
   - Validation occurs during the building process

8. **Observer Pattern** (Implicit) - Global type registry observes attribute types
   - When new attributes are added, the global registry is updated
   - Ensures type consistency across the entire system

## Thread Safety

The implementation uses `ConcurrentHashMap` for thread-safe operations and ensures that:
- Multiple threads can safely read and write to the store
- Data type consistency is maintained across concurrent operations
- No race conditions occur during attribute validation

## Error Handling

- **Data Type Error**: Thrown when attribute data type changes after initial definition
- **Input Validation**: Handles malformed commands gracefully
- **Null Safety**: Proper null checks for missing keys
