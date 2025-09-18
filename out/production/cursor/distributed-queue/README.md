# In-Memory Distributed Queue System

A Kafka-like in-memory distributed queue system built in Java with multi-threading support, publish-subscribe pattern, and consumer groups.

## Features

- **Multi-topic support** - Create and manage multiple topics
- **Multi-producer support** - Multiple producers can publish to any topic
- **Multi-consumer support** - Multiple consumers can subscribe to topics
- **Consumer groups** - Optional consumer group functionality for load balancing
- **Thread-safe operations** - Concurrent producers and consumers
- **Broadcast messaging** - All consumers receive all messages (unless using consumer groups)
- **Real-time processing** - Asynchronous message processing

## Architecture

### Core Components

1. **Message** - Represents a message with content, topic, producer, and timestamp
2. **Topic** - Manages message queue and consumer subscriptions
3. **Producer** - Publishes messages to topics asynchronously
4. **Consumer** - Subscribes to topics and consumes messages
5. **QueueSystem** - Central coordinator managing all topics and operations

### Key Features

- **Thread Safety**: Uses `ConcurrentHashMap`, `CopyOnWriteArrayList`, and `LinkedBlockingQueue`
- **Asynchronous Processing**: Producers and consumers run in separate threads
- **Broadcast Messaging**: Each consumer group receives all messages
- **Flexible Subscriptions**: Consumers can subscribe to multiple topics

## Usage

Compile and run the driver:

```bash
javac *.java
java DistributedQueueDriver
```

### Sample Output

```
=== Distributed Queue System Test Scenario ===

Creating topics...
Created topic1 and topic2

Creating producers...
Created producer1 and producer2

Creating consumers...
Created consumer1, consumer2, consumer3, consumer4, consumer5

Setting up subscriptions...
All consumers subscribed to topic1
Consumers 1, 3, 4 subscribed to topic2

Publishing messages...

producer1 published 'Message 1' to topic1
consumer3 received Message 1
consumer5 received Message 1
consumer1 received Message 1
consumer4 received Message 1
consumer2 received Message 1
producer1 published 'Message 2' to topic1
consumer3 received Message 2
consumer1 received Message 2
consumer2 received Message 2
consumer5 received Message 2
consumer4 received Message 2
producer2 published 'Message 3' to topic1
consumer3 received Message 3
consumer1 received Message 3
consumer2 received Message 3
consumer5 received Message 3
consumer4 received Message 3
producer1 published 'Message 4' to topic2
consumer3 received Message 4
consumer1 received Message 4
consumer4 received Message 4
producer2 published 'Message 5' to topic2
consumer3 received Message 5
consumer4 received Message 5
consumer1 received Message 5

All messages published. Waiting for consumers to process...

Queue System Statistics:
Topics: 2
  topic1 - Messages: 3, Consumer Groups: 5
  topic2 - Messages: 2, Consumer Groups: 3

Shutting down...
Test completed!
```

## Design Patterns Used

1. **Publish-Subscribe Pattern** - Core messaging pattern where producers publish to topics and consumers subscribe
   - Producers publish messages without knowing who will consume them
   - Consumers receive messages without knowing who produced them

2. **Observer Pattern** - Consumers observe topics for new messages
   - Topics notify consumers when new messages arrive
   - Loose coupling between producers and consumers

3. **Producer-Consumer Pattern** - Asynchronous message processing
   - Producers generate messages in separate threads
   - Consumers process messages in separate threads
   - BlockingQueue provides thread-safe communication

4. **Factory Pattern** - Object creation and management
   - QueueSystem acts as factory for creating topics, producers, and consumers
   - Centralized object creation and configuration

5. **Command Pattern** - Message processing operations
   - Each message represents a command that consumers execute
   - Encapsulates message processing logic

6. **Strategy Pattern** - Different consumption strategies
   - Broadcast strategy: All consumers receive all messages
   - Consumer group strategy: Load balancing across groups

7. **Singleton Pattern** - QueueSystem as central coordinator
   - Single instance manages all topics and operations
   - Global access point for the entire system

8. **Template Method Pattern** - Consistent message processing flow
   - Standard flow: publish → queue → consume → process
   - Consistent error handling and logging

9. **Registry Pattern** - Topic and consumer management
   - Central registry of all topics and their consumers
   - Dynamic subscription and unsubscription

10. **Thread Pool Pattern** - Resource management
    - ExecutorService manages thread pools for producers and consumers
    - Efficient resource utilization and cleanup

## Thread Safety

The implementation ensures thread safety through:
- **ConcurrentHashMap** for topic and consumer group management
- **CopyOnWriteArrayList** for published messages list
- **LinkedBlockingQueue** for message queuing
- **AtomicBoolean** for consumer state management
- **Synchronized access** to shared data structures

## Consumer Groups

The system supports consumer groups for load balancing:
- Each consumer belongs to a group
- Messages are distributed among consumers in the same group
- Different groups receive all messages (broadcast behavior)
- Enables both broadcast and load-balanced consumption patterns

## Error Handling

- Graceful handling of missing topics
- Thread interruption support
- Exception logging for debugging
- Proper resource cleanup on shutdown

## Scalability Considerations

- **Memory efficient**: Messages are stored once and referenced by consumers
- **Thread efficient**: Uses thread pools instead of creating new threads
- **Lock-free operations**: Minimizes contention with concurrent data structures
- **Asynchronous processing**: Non-blocking message publishing and consumption
