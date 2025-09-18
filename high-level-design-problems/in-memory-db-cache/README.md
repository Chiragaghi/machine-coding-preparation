# In-Memory DB/Cache/Datastore System

## Problem Statement
Design a distributed in-memory database/cache system that can handle high-throughput, low-latency operations while maintaining data consistency and availability. The system should support various data structures and provide both caching and primary storage capabilities.

## Requirements

### Functional Requirements
- Support multiple data types (strings, hashes, lists, sets, sorted sets)
- Provide atomic operations and transactions
- Support data persistence and replication
- Implement eviction policies (LRU, LFU, TTL)
- Support clustering and sharding
- Provide pub/sub messaging capabilities

### Non-Functional Requirements
- **Latency**: < 1ms for 95th percentile
- **Throughput**: 1M+ operations/second
- **Availability**: 99.99% uptime
- **Consistency**: Strong consistency for critical operations
- **Scalability**: Linear scaling to 100+ nodes
- **Memory**: Efficient memory usage with compression

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Applications                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Web App   │  │  Mobile App │  │  Microservice│            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Load Balancer / Proxy                       │
│                    (HAProxy / NGINX)                           │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Cluster Coordinator                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Shard     │  │   Replica   │  │   Health    │            │
│  │  Manager    │  │  Manager    │  │  Monitor    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Nodes (Shards)                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Shard 1   │  │   Shard 2   │  │   Shard N   │            │
│  │ ┌─────────┐ │  │ ┌─────────┐ │  │ ┌─────────┐ │            │
│  │ │ Primary │ │  │ │ Primary │ │  │ │ Primary │ │            │
│  │ └─────────┘ │  │ └─────────┘ │  │ └─────────┘ │            │
│  │ ┌─────────┐ │  │ ┌─────────┐ │  │ ┌─────────┐ │            │
│  │ │Replica 1│ │  │ │Replica 1│ │  │ │Replica 1│ │            │
│  │ └─────────┘ │  │ └─────────┘ │  │ └─────────┘ │            │
│  │ ┌─────────┐ │  │ ┌─────────┐ │  │ ┌─────────┐ │            │
│  │ │Replica 2│ │  │ │Replica 2│ │  │ │Replica 2│ │            │
│  │ └─────────┘ │  │ └─────────┘ │  │ └─────────┘ │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Persistence Layer                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   AOF Log   │  │   RDB       │  │   WAL       │            │
│  │ (Append Only)│  │ (Snapshot)  │  │ (Write-Ahead)│           │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. Cluster Coordinator
- **Purpose**: Manage cluster topology, sharding, and replication
- **Responsibilities**:
  - Shard assignment and rebalancing
  - Failover detection and recovery
  - Load balancing and routing
  - Cluster membership management

### 2. Data Nodes
- **Purpose**: Store and serve data
- **Components**:
  - **Memory Store**: In-memory data structures
  - **Persistence Engine**: AOF/RDB/WAL
  - **Replication Manager**: Handle master-slave replication
  - **Eviction Manager**: Implement eviction policies

### 3. Client Library
- **Purpose**: Provide easy-to-use API for clients
- **Features**:
  - Connection pooling
  - Automatic failover
  - Load balancing
  - Circuit breakers

### 4. Monitoring and Management
- **Purpose**: Monitor cluster health and performance
- **Metrics**:
  - Memory usage
  - Hit/miss ratios
  - Operations per second
  - Latency percentiles

## Data Structures

### 1. String Store
```java
public class StringStore {
    private Map<String, StringValue> data;
    
    public class StringValue {
        private String value;
        private long ttl;
        private long lastAccessed;
        private int accessCount;
    }
}
```

### 2. Hash Store
```java
public class HashStore {
    private Map<String, Map<String, String>> data;
    
    public void hset(String key, String field, String value) {
        data.computeIfAbsent(key, k -> new HashMap<>()).put(field, value);
    }
}
```

### 3. List Store
```java
public class ListStore {
    private Map<String, LinkedList<String>> data;
    
    public void lpush(String key, String value) {
        data.computeIfAbsent(key, k -> new LinkedList<>()).addFirst(value);
    }
}
```

### 4. Set Store
```java
public class SetStore {
    private Map<String, Set<String>> data;
    
    public void sadd(String key, String member) {
        data.computeIfAbsent(key, k -> new HashSet<>()).add(member);
    }
}
```

### 5. Sorted Set Store
```java
public class SortedSetStore {
    private Map<String, TreeMap<Double, Set<String>>> data;
    
    public void zadd(String key, double score, String member) {
        data.computeIfAbsent(key, k -> new TreeMap<>())
            .computeIfAbsent(score, s -> new HashSet<>()).add(member);
    }
}
```

## Sharding Strategy

### 1. Consistent Hashing
```java
public class ConsistentHashing {
    private TreeMap<Long, String> ring = new TreeMap<>();
    private int virtualNodes = 150;
    
    public void addNode(String node) {
        for (int i = 0; i < virtualNodes; i++) {
            String virtualNode = node + ":" + i;
            long hash = hash(virtualNode);
            ring.put(hash, node);
        }
    }
    
    public String getNode(String key) {
        long hash = hash(key);
        Map.Entry<Long, String> entry = ring.ceilingEntry(hash);
        return entry != null ? entry.getValue() : ring.firstEntry().getValue();
    }
}
```

### 2. Shard Rebalancing
- **Trigger**: When adding/removing nodes
- **Strategy**: Move minimum number of keys
- **Process**: 
  1. Calculate new shard assignments
  2. Migrate data in batches
  3. Update routing table
  4. Clean up old data

## Replication Strategy

### 1. Master-Slave Replication
```java
public class ReplicationManager {
    private String masterNode;
    private List<String> slaveNodes;
    private ReplicationLog replicationLog;
    
    public void replicate(String command, String key, Object value) {
        ReplicationEntry entry = new ReplicationEntry(command, key, value);
        replicationLog.append(entry);
        
        // Async replication to slaves
        for (String slave : slaveNodes) {
            asyncReplicate(slave, entry);
        }
    }
}
```

### 2. Failover Process
1. **Detection**: Health check fails
2. **Election**: Select new master from slaves
3. **Promotion**: Promote slave to master
4. **Update**: Update routing table
5. **Sync**: Sync remaining slaves

## Eviction Policies

### 1. LRU (Least Recently Used)
```java
public class LRUEviction {
    private LinkedHashMap<String, Object> cache;
    
    public LRUEviction(int maxSize) {
        this.cache = new LinkedHashMap<String, Object>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                return size() > maxSize;
            }
        };
    }
}
```

### 2. LFU (Least Frequently Used)
```java
public class LFUEviction {
    private Map<String, Integer> accessCount;
    private Map<String, Object> data;
    
    public void evict() {
        String leastUsed = accessCount.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
        
        if (leastUsed != null) {
            data.remove(leastUsed);
            accessCount.remove(leastUsed);
        }
    }
}
```

### 3. TTL (Time To Live)
```java
public class TTLManager {
    private ScheduledExecutorService scheduler;
    private Map<String, Long> ttlMap;
    
    public void setTTL(String key, long ttlSeconds) {
        ttlMap.put(key, System.currentTimeMillis() + (ttlSeconds * 1000));
        scheduler.schedule(() -> expire(key), ttlSeconds, TimeUnit.SECONDS);
    }
}
```

## Persistence Strategies

### 1. AOF (Append Only File)
```java
public class AOFPersistence {
    private FileWriter aofFile;
    
    public void appendCommand(String command) {
        aofFile.write(command + "\n");
        aofFile.flush();
    }
    
    public void replay() {
        // Replay commands on startup
        Files.lines(aofPath).forEach(this::executeCommand);
    }
}
```

### 2. RDB (Redis Database)
```java
public class RDBPersistence {
    public void createSnapshot() {
        Map<String, Object> snapshot = new HashMap<>();
        // Serialize all data
        serializeData(snapshot);
        // Write to disk
        writeToDisk(snapshot);
    }
}
```

### 3. WAL (Write-Ahead Log)
```java
public class WALPersistence {
    private FileWriter walFile;
    
    public void logWrite(String key, Object value) {
        walFile.write("WRITE " + key + " " + value + "\n");
        walFile.flush();
    }
}
```

## API Design

### 1. String Operations
```java
// Set key-value
SET key value [EX seconds] [NX|XX]

// Get value
GET key

// Increment
INCR key
INCRBY key increment
```

### 2. Hash Operations
```java
// Set hash field
HSET key field value

// Get hash field
HGET key field

// Get all hash fields
HGETALL key
```

### 3. List Operations
```java
// Push to list
LPUSH key value
RPUSH key value

// Pop from list
LPOP key
RPOP key

// Get list range
LRANGE key start stop
```

### 4. Set Operations
```java
// Add to set
SADD key member

// Remove from set
SREM key member

// Get set members
SMEMBERS key

// Set intersection
SINTER key1 key2
```

### 5. Sorted Set Operations
```java
// Add to sorted set
ZADD key score member

// Get range by score
ZRANGEBYSCORE key min max

// Get rank
ZRANK key member
```

## Back-of-the-Envelope Calculations

### Memory Requirements
- **Total data**: 100GB
- **Number of keys**: 100M
- **Average key size**: 50 bytes
- **Average value size**: 1KB
- **Overhead**: 20% (indexes, metadata)
- **Total memory**: 100GB × 1.2 = 120GB

### Throughput Requirements
- **Operations per second**: 1M
- **Average operation time**: 0.1ms
- **Required threads**: 1M × 0.1ms = 100 threads
- **With 3x redundancy**: 300 threads

### Network Requirements
- **Average request size**: 100 bytes
- **Average response size**: 1KB
- **Total bandwidth**: 1M × (100 + 1000) bytes = 1.1GB/s
- **Per node**: 1.1GB/s ÷ 10 nodes = 110MB/s

## Trade-offs

### 1. Consistency vs Availability
**Strong Consistency**:
- ✅ Data is always consistent
- ❌ Lower availability during partitions
- ❌ Higher latency

**Eventual Consistency** (Chosen):
- ✅ Higher availability
- ✅ Better performance
- ❌ Temporary inconsistencies

### 2. Memory vs Disk
**Memory Only**:
- ✅ Ultra-low latency
- ❌ Limited by RAM
- ❌ Data loss on restart

**Memory + Disk** (Chosen):
- ✅ Data persistence
- ✅ Larger capacity
- ❌ Slightly higher latency

### 3. Sharding Strategy
**Range-based Sharding**:
- ✅ Simple implementation
- ❌ Hot spots
- ❌ Difficult rebalancing

**Consistent Hashing** (Chosen):
- ✅ Even distribution
- ✅ Easy rebalancing
- ❌ More complex implementation

## Scalability Strategies

### 1. Horizontal Scaling
- **Add nodes**: Increase cluster size
- **Rebalancing**: Redistribute data
- **Load balancing**: Distribute requests

### 2. Vertical Scaling
- **More RAM**: Increase memory per node
- **Faster CPU**: Better performance
- **SSD storage**: Faster persistence

### 3. Caching Layers
- **L1 Cache**: CPU cache
- **L2 Cache**: Application cache
- **L3 Cache**: Distributed cache

## Monitoring and Alerting

### Key Metrics
- **Memory usage**: < 80%
- **Hit ratio**: > 95%
- **Latency**: < 1ms (95th percentile)
- **Operations per second**: Monitor throughput

### Alerts
- High memory usage (> 90%)
- Low hit ratio (< 90%)
- High latency (> 5ms)
- Node failures

## Security Considerations

### 1. Authentication
- **API Keys**: For service access
- **TLS**: Encrypt all communications
- **IP Whitelisting**: Restrict access

### 2. Data Protection
- **Encryption**: At rest and in transit
- **Access Control**: Role-based permissions
- **Audit Logging**: Track all operations

## Failure Scenarios and Recovery

### 1. Node Failure
- **Detection**: Health checks
- **Failover**: Promote replica
- **Recovery**: Restore from backup

### 2. Network Partition
- **Split-brain**: Prevent writes
- **Reconciliation**: Merge on recovery
- **Consistency**: Eventual consistency

### 3. Data Corruption
- **Checksums**: Verify data integrity
- **Replication**: Restore from replica
- **Backup**: Restore from snapshot

## Interview Questions and Answers

### Q: How do you handle hot keys?
**A**: 
1. **Identify**: Monitor access patterns
2. **Replicate**: Create multiple copies
3. **Load balance**: Distribute requests
4. **Cache**: Add local caching
5. **Sharding**: Split hot data

### Q: How do you ensure data consistency?
**A**:
1. **Replication**: Master-slave replication
2. **Quorum**: Require majority consensus
3. **Versioning**: Use vector clocks
4. **Conflict resolution**: Last-write-wins or CRDTs
5. **Transactions**: ACID properties

### Q: How would you scale to 1 billion keys?
**A**:
1. **Sharding**: Partition across many nodes
2. **Compression**: Reduce memory usage
3. **Tiered storage**: Hot/cold data separation
4. **Caching**: Multi-level caching
5. **Optimization**: Efficient data structures

## Implementation Timeline

### Phase 1 (6 weeks)
- Basic data structures
- Single node implementation
- Persistence layer
- Basic API

### Phase 2 (6 weeks)
- Sharding implementation
- Replication system
- Cluster management
- Monitoring

### Phase 3 (4 weeks)
- Advanced features
- Performance optimization
- Security hardening
- Documentation

## Cost Estimation

### Infrastructure (Monthly)
- **Compute**: $2,000 (10 nodes × $200)
- **Memory**: $1,500 (120GB RAM)
- **Storage**: $300 (SSD storage)
- **Network**: $200 (bandwidth)
- **Monitoring**: $100 (tools)
- **Total**: ~$4,100/month

### Development (One-time)
- **Team**: $200,000 (4 developers × 4 months)
- **Testing**: $50,000 (QA and testing)
- **Total**: ~$250,000

### Total First Year Cost: ~$300,000
