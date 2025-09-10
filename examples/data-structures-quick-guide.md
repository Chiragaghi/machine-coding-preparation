# Data Structures Quick Guide

## 🎯 Quick Decision Matrix

| Use Case | Primary Choice | Alternative | Time Complexity | Why Choose Primary |
|----------|----------------|-------------|-----------------|-------------------|
| Fast lookup by key | HashMap | TreeMap | O(1) vs O(log n) | Faster for most cases |
| Sorted key-value pairs | TreeMap | HashMap + sort | O(log n) | Natural ordering |
| Unique elements | HashSet | TreeSet | O(1) vs O(log n) | Faster for most cases |
| Sorted unique elements | TreeSet | HashSet + sort | O(log n) | Natural ordering |
| Thread-safe map | ConcurrentHashMap | Collections.synchronizedMap | O(1) | Better performance |
| Thread-safe list | CopyOnWriteArrayList | Collections.synchronizedList | O(n) | Read-heavy workloads |
| LIFO operations | ArrayDeque | Stack | O(1) | Stack is legacy |
| FIFO operations | ArrayDeque | LinkedList | O(1) | Better performance |
| Priority queue | PriorityQueue | TreeSet | O(log n) | Simpler API |
| Range queries | TreeSet | HashSet + filter | O(log n) | Built-in support |

## 📊 Collection Types Overview

### Maps
```java
// HashMap - Default choice
Map<String, User> users = new HashMap<>();
// ✅ O(1) average lookup
// ✅ No ordering
// ❌ Not thread-safe

// TreeMap - When you need ordering
Map<String, User> sortedUsers = new TreeMap<>();
// ✅ O(log n) lookup
// ✅ Sorted by keys
// ❌ Slower than HashMap

// LinkedHashMap - Maintains insertion order
Map<String, User> orderedUsers = new LinkedHashMap<>();
// ✅ O(1) lookup
// ✅ Maintains insertion order
// ✅ Can be used as LRU cache

// ConcurrentHashMap - Thread-safe
Map<String, User> threadSafeUsers = new ConcurrentHashMap<>();
// ✅ O(1) average lookup
// ✅ Thread-safe
// ❌ No null keys/values
```

### Sets
```java
// HashSet - Default choice
Set<String> uniqueNames = new HashSet<>();
// ✅ O(1) average operations
// ✅ No ordering
// ❌ Not thread-safe

// TreeSet - Sorted set
Set<String> sortedNames = new TreeSet<>();
// ✅ O(log n) operations
// ✅ Sorted order
// ✅ Range operations (headSet, tailSet, subSet)

// LinkedHashSet - Maintains insertion order
Set<String> orderedNames = new LinkedHashSet<>();
// ✅ O(1) average operations
// ✅ Maintains insertion order
```

### Lists
```java
// ArrayList - Default choice
List<String> items = new ArrayList<>();
// ✅ O(1) random access
// ✅ Cache-friendly
// ✅ Good for read-heavy workloads
// ❌ O(n) insertion/deletion in middle

// LinkedList - For frequent insertions/deletions
List<String> linkedItems = new LinkedList<>();
// ✅ O(1) insertion/deletion at ends
// ✅ O(1) insertion/deletion if you have the node
// ❌ O(n) random access
// ❌ Not cache-friendly

// Vector - Avoid (legacy)
List<String> vectorItems = new Vector<>();
// ❌ Synchronized on every operation (slow)
// ❌ Legacy - use CopyOnWriteArrayList instead
```

### Queues
```java
// ArrayDeque - Best for stack/queue operations
Deque<String> deque = new ArrayDeque<>();
// ✅ O(1) operations at both ends
// ✅ Can be used as both stack and queue
// ❌ No random access

// PriorityQueue - Heap implementation
Queue<Task> taskQueue = new PriorityQueue<>();
// ✅ O(log n) insertion/deletion
// ✅ Natural ordering or custom comparator
// ❌ No random access

// LinkedList - Implements both List and Deque
Deque<String> linkedDeque = new LinkedList<>();
// ✅ O(1) operations at both ends
// ✅ Implements both List and Deque interfaces
// ❌ Slower than ArrayDeque
```

## 🚀 Machine Coding Scenarios

### 1. User Management System
```java
// Fast user lookup by ID
Map<String, User> users = new HashMap<>();

// Sorted user list by name
Map<String, User> sortedUsers = new TreeMap<>();

// Active user sessions (thread-safe)
Map<String, Session> activeSessions = new ConcurrentHashMap<>();

// Unique user emails
Set<String> userEmails = new HashSet<>();

// User activity log (maintains order)
List<Activity> activityLog = new ArrayList<>();
```

### 2. Caching System
```java
// LRU Cache implementation
public class LRUCache<K, V> {
    private final int capacity;
    private final Map<K, V> cache;
    
    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new LinkedHashMap<K, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }
}
```

### 3. Task Scheduler
```java
// Priority-based task scheduling
Queue<Task> taskQueue = new PriorityQueue<>((t1, t2) -> 
    Integer.compare(t1.getPriority(), t2.getPriority()));

// Round-robin scheduling
Queue<Process> processQueue = new ArrayDeque<>();

// Task dependencies (graph representation)
Map<String, Set<String>> dependencies = new HashMap<>();
```

### 4. Search and Filtering
```java
// Fast text search
Map<String, Set<String>> invertedIndex = new HashMap<>();

// Range queries
TreeSet<Integer> priceRange = new TreeSet<>();

// Fuzzy matching
Set<String> candidates = new HashSet<>();
```

## ⚡ Performance Characteristics

### Time Complexity Comparison
| Operation | HashMap | TreeMap | HashSet | TreeSet | ArrayList | LinkedList |
|-----------|---------|---------|---------|---------|-----------|------------|
| Insert | O(1) | O(log n) | O(1) | O(log n) | O(1)* | O(1) |
| Delete | O(1) | O(log n) | O(1) | O(log n) | O(n) | O(1) |
| Search | O(1) | O(log n) | O(1) | O(log n) | O(n) | O(n) |
| Random Access | O(1) | O(log n) | N/A | N/A | O(1) | O(n) |

*Amortized for ArrayList

### Space Complexity
- **HashMap/HashSet**: O(n)
- **TreeMap/TreeSet**: O(n)
- **ArrayList**: O(n)
- **LinkedList**: O(n) + overhead for pointers

## 💡 Quick Selection Rules

### 1. Default Choices
- **HashMap** for key-value lookups
- **HashSet** for unique elements
- **ArrayList** for lists
- **ArrayDeque** for stacks/queues

### 2. When you need ordering
- **TreeMap** for sorted key-value pairs
- **TreeSet** for sorted unique elements
- **LinkedHashMap** for insertion order

### 3. When you need thread-safety
- **ConcurrentHashMap** for maps
- **CopyOnWriteArrayList** for read-heavy lists
- **Collections.synchronizedMap()** for simple cases

### 4. When you need priority
- **PriorityQueue** for heap operations
- **TreeSet** for sorted unique elements

### 5. When you need range operations
- **TreeMap** for range queries on keys
- **TreeSet** for range queries on elements

## 🔧 Common Patterns

### 1. Grouping Data
```java
// Group by category
Map<String, List<Item>> grouped = items.stream()
    .collect(Collectors.groupingBy(Item::getCategory));

// Group by multiple fields
Map<String, Map<String, List<Item>>> multiGrouped = items.stream()
    .collect(Collectors.groupingBy(Item::getCategory,
        Collectors.groupingBy(Item::getSubCategory)));
```

### 2. Counting Elements
```java
// Count occurrences
Map<String, Long> counts = items.stream()
    .collect(Collectors.groupingBy(Item::getType, Collectors.counting()));

// Count by condition
long activeCount = items.stream()
    .filter(Item::isActive)
    .count();
```

### 3. Caching with Expiration
```java
// Simple cache with expiration
Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

public class CacheEntry {
    private Object value;
    private long timestamp;
    private long ttl;
    
    public boolean isExpired() {
        return System.currentTimeMillis() - timestamp > ttl;
    }
}
```

### 4. Rate Limiting
```java
// Rate limiting with sliding window
Map<String, Queue<Long>> requestTimes = new ConcurrentHashMap<>();

public boolean isAllowed(String userId, int maxRequests, long windowMs) {
    Queue<Long> times = requestTimes.computeIfAbsent(userId, k -> new ArrayDeque<>());
    long now = System.currentTimeMillis();
    
    // Remove old requests
    while (!times.isEmpty() && times.peek() < now - windowMs) {
        times.poll();
    }
    
    if (times.size() < maxRequests) {
        times.offer(now);
        return true;
    }
    return false;
}
```

## 🎯 Specialized Collections

### 1. EnumMap - For enum keys
```java
Map<DayOfWeek, List<Event>> weeklyEvents = new EnumMap<>(DayOfWeek.class);
```

### 2. WeakHashMap - For weak references
```java
Map<Object, String> weakMap = new WeakHashMap<>();
```

### 3. IdentityHashMap - For identity comparison
```java
Map<Object, String> identityMap = new IdentityHashMap<>();
```

### 4. ConcurrentSkipListMap - Thread-safe sorted map
```java
Map<String, String> concurrentSortedMap = new ConcurrentSkipListMap<>();
```

## ⚠️ Common Mistakes

### 1. Using Wrong Collection
```java
// ❌ Wrong: Using ArrayList for frequent lookups
List<User> users = new ArrayList<>();
// O(n) lookup time

// ✅ Correct: Using HashMap for lookups
Map<String, User> users = new HashMap<>();
// O(1) lookup time
```

### 2. Not Considering Thread Safety
```java
// ❌ Wrong: HashMap in multi-threaded environment
Map<String, String> sharedMap = new HashMap<>();

// ✅ Correct: ConcurrentHashMap for thread safety
Map<String, String> sharedMap = new ConcurrentHashMap<>();
```

### 3. Inefficient Iteration
```java
// ❌ Wrong: Using LinkedList for random access
for (int i = 0; i < linkedList.size(); i++) {
    process(linkedList.get(i)); // O(n) per access
}

// ✅ Correct: Using ArrayList or Iterator
for (String item : arrayList) {
    process(item); // O(1) per access
}
```

## 🚀 Pro Tips

1. **Always consider the access pattern** - read-heavy vs write-heavy
2. **Use the right tool for the job** - don't over-engineer
3. **Consider memory usage** - LinkedList has overhead
4. **Think about concurrency** - single-threaded vs multi-threaded
5. **Profile if performance matters** - measure, don't guess
6. **Use streams for complex operations** - more readable and efficient
7. **Consider immutability** - use Collections.unmodifiableXXX() when possible

Remember: **Choose the simplest data structure that meets your requirements!** 🎯
