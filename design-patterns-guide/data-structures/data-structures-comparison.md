# Data Structures Comparison Guide

## 🎯 Quick Decision Matrix

| Use Case | Primary Choice | Alternative | Why |
|----------|----------------|-------------|-----|
| Fast lookup by key | HashMap | TreeMap | O(1) vs O(log n) |
| Sorted key-value pairs | TreeMap | HashMap + sort | Natural ordering |
| Unique elements | HashSet | TreeSet | O(1) vs O(log n) |
| Sorted unique elements | TreeSet | HashSet + sort | Natural ordering |
| Thread-safe map | ConcurrentHashMap | Collections.synchronizedMap | Better performance |
| Thread-safe list | CopyOnWriteArrayList | Collections.synchronizedList | Read-heavy workloads |
| LIFO operations | Stack | ArrayDeque | Stack is legacy |
| FIFO operations | ArrayDeque | LinkedList | Better performance |
| Priority queue | PriorityQueue | TreeSet | Simpler API |

## 📊 Detailed Comparisons

### 1. Map Implementations

#### HashMap vs TreeMap vs ConcurrentHashMap

```java
// HashMap - Most common choice
Map<String, Integer> hashMap = new HashMap<>();
// ✅ O(1) average lookup
// ✅ No ordering
// ❌ Not thread-safe
// ❌ Null keys/values allowed

// TreeMap - When you need ordering
Map<String, Integer> treeMap = new TreeMap<>();
// ✅ O(log n) lookup
// ✅ Sorted by keys
// ❌ Not thread-safe
// ❌ No null keys

// ConcurrentHashMap - Thread-safe
Map<String, Integer> concurrentMap = new ConcurrentHashMap<>();
// ✅ O(1) average lookup
// ✅ Thread-safe
// ✅ Better than synchronized HashMap
// ❌ No null keys/values
```

**When to use:**
- **HashMap**: Default choice for most scenarios
- **TreeMap**: When you need sorted keys or range queries
- **ConcurrentHashMap**: Multi-threaded applications

#### LinkedHashMap vs HashMap

```java
// LinkedHashMap - Maintains insertion order
Map<String, Integer> linkedMap = new LinkedHashMap<>();
// ✅ O(1) lookup
// ✅ Maintains insertion order
// ✅ Can be configured as LRU cache

// Example: LRU Cache
Map<String, Integer> lruCache = new LinkedHashMap<String, Integer>(16, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
        return size() > 100; // Keep only 100 entries
    }
};
```

### 2. Set Implementations

#### HashSet vs TreeSet vs LinkedHashSet

```java
// HashSet - Most common
Set<String> hashSet = new HashSet<>();
// ✅ O(1) average operations
// ✅ No ordering
// ❌ Not thread-safe

// TreeSet - Sorted set
Set<String> treeSet = new TreeSet<>();
// ✅ O(log n) operations
// ✅ Sorted order
// ✅ Range operations (headSet, tailSet, subSet)
// ❌ Not thread-safe

// LinkedHashSet - Maintains insertion order
Set<String> linkedSet = new LinkedHashSet<>();
// ✅ O(1) average operations
// ✅ Maintains insertion order
// ❌ Not thread-safe

// Example: Range queries with TreeSet
TreeSet<Integer> numbers = new TreeSet<>();
numbers.addAll(Arrays.asList(1, 3, 5, 7, 9, 11, 13, 15));

// Get all numbers less than 10
Set<Integer> lessThan10 = numbers.headSet(10); // [1, 3, 5, 7, 9]

// Get all numbers between 5 and 12
Set<Integer> between5And12 = numbers.subSet(5, 12); // [5, 7, 9, 11]
```

### 3. List Implementations

#### ArrayList vs LinkedList vs Vector

```java
// ArrayList - Most common
List<String> arrayList = new ArrayList<>();
// ✅ O(1) random access
// ✅ Cache-friendly
// ✅ Good for read-heavy workloads
// ❌ O(n) insertion/deletion in middle

// LinkedList - For frequent insertions/deletions
List<String> linkedList = new LinkedList<>();
// ✅ O(1) insertion/deletion at ends
// ✅ O(1) insertion/deletion if you have the node
// ❌ O(n) random access
// ❌ Not cache-friendly

// Vector - Thread-safe but legacy
List<String> vector = new Vector<>();
// ✅ Thread-safe
// ❌ Synchronized on every operation (slow)
// ❌ Legacy - use CopyOnWriteArrayList instead
```

**When to use:**
- **ArrayList**: Default choice, good for most scenarios
- **LinkedList**: Frequent insertions/deletions, implementing stacks/queues
- **Vector**: Avoid - use CopyOnWriteArrayList for thread-safe needs

### 4. Queue Implementations

#### ArrayDeque vs LinkedList vs PriorityQueue

```java
// ArrayDeque - Best for stack/queue operations
Deque<String> arrayDeque = new ArrayDeque<>();
// ✅ O(1) operations at both ends
// ✅ Better performance than LinkedList
// ✅ Can be used as both stack and queue
// ❌ No random access

// LinkedList - Implements both List and Deque
Deque<String> linkedList = new LinkedList<>();
// ✅ O(1) operations at both ends
// ✅ Implements both List and Deque interfaces
// ❌ Slower than ArrayDeque

// PriorityQueue - Heap implementation
Queue<Integer> priorityQueue = new PriorityQueue<>();
// ✅ O(log n) insertion/deletion
// ✅ Natural ordering or custom comparator
// ❌ No random access
// ❌ Not thread-safe

// Example: Priority queue with custom comparator
Queue<Task> taskQueue = new PriorityQueue<>((t1, t2) -> 
    Integer.compare(t1.getPriority(), t2.getPriority()));
```

### 5. Thread-Safe Collections

#### ConcurrentHashMap vs Collections.synchronizedMap

```java
// ConcurrentHashMap - Recommended
Map<String, Integer> concurrentMap = new ConcurrentHashMap<>();
// ✅ Better performance
// ✅ Fine-grained locking
// ✅ Non-blocking reads
// ❌ No null keys/values

// Collections.synchronizedMap - Legacy approach
Map<String, Integer> syncMap = Collections.synchronizedMap(new HashMap<>());
// ✅ Simple to use
// ❌ Synchronized on every operation
// ❌ Poor performance under contention
```

#### CopyOnWriteArrayList vs Collections.synchronizedList

```java
// CopyOnWriteArrayList - For read-heavy workloads
List<String> copyOnWriteList = new CopyOnWriteArrayList<>();
// ✅ No locking for reads
// ✅ Good for read-heavy workloads
// ❌ Expensive writes (copies entire array)
// ❌ Memory overhead

// Collections.synchronizedList - For write-heavy workloads
List<String> syncList = Collections.synchronizedList(new ArrayList<>());
// ✅ Better for write-heavy workloads
// ❌ Synchronized on every operation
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

## 🎯 Quick Selection Guide

### For Machine Coding Rounds:

1. **Default Choices**:
   - `HashMap` for key-value lookups
   - `HashSet` for unique elements
   - `ArrayList` for lists
   - `ArrayDeque` for stacks/queues

2. **When you need ordering**:
   - `TreeMap` for sorted key-value pairs
   - `TreeSet` for sorted unique elements
   - `LinkedHashMap` for insertion order

3. **When you need thread-safety**:
   - `ConcurrentHashMap` for maps
   - `CopyOnWriteArrayList` for read-heavy lists
   - `Collections.synchronizedMap()` for simple cases

4. **When you need priority**:
   - `PriorityQueue` for heap operations
   - `TreeSet` for sorted unique elements

5. **When you need range operations**:
   - `TreeMap` for range queries on keys
   - `TreeSet` for range queries on elements

## 💡 Pro Tips

1. **Always consider the access pattern** - read-heavy vs write-heavy
2. **Use the right tool for the job** - don't over-engineer
3. **Consider memory usage** - LinkedList has overhead
4. **Think about concurrency** - single-threaded vs multi-threaded
5. **Profile if performance matters** - measure, don't guess

## 🔧 Common Patterns

```java
// Pattern 1: Grouping
Map<String, List<Item>> grouped = items.stream()
    .collect(Collectors.groupingBy(Item::getCategory));

// Pattern 2: Counting
Map<String, Long> counts = items.stream()
    .collect(Collectors.groupingBy(Item::getType, Collectors.counting()));

// Pattern 3: Caching with expiration
Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

// Pattern 4: Rate limiting
Map<String, Queue<Long>> requestTimes = new ConcurrentHashMap<>();
```

Remember: **Choose the simplest data structure that meets your requirements!** 🚀
