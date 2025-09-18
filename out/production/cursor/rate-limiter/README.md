# Rate Limiter System

A comprehensive rate limiting system implemented using the sliding window algorithm. Designed for machine coding interviews with clean architecture and design patterns.

## Features

### Core Functionality
- **Sliding Window Algorithm**: Efficient time-based rate limiting
- **Multi-Client Support**: Independent rate limits per client
- **Configurable Limits**: Customizable request limits and time windows
- **Real-time Statistics**: Track usage and performance metrics
- **Reset Capabilities**: Manual reset for individual clients or all clients

### Advanced Features
- **Thread Safety**: Concurrent data structures for multi-threaded access
- **Memory Efficient**: Automatic cleanup of old requests
- **Flexible Configuration**: Per-client or global rate limiting rules
- **Comprehensive Monitoring**: Detailed statistics and status tracking

## Architecture

### Design Patterns Used

1. **Strategy Pattern**: `RateLimiter` interface allows different algorithms
2. **Builder Pattern**: `RateLimiterConfig.Builder` for easy configuration
3. **Factory Pattern**: `RateLimiterService` creates rate limiters as needed
4. **Command Pattern**: CLI commands for different operations

### Core Classes

- **`Request`**: Represents a client request with timestamp
- **`RateLimitResult`**: Encapsulates rate limiting decision and metadata
- **`RateLimiterConfig`**: Configuration for rate limiting rules
- **`RateLimiter`**: Interface for different rate limiting strategies
- **`SlidingWindowRateLimiter`**: Main implementation using sliding window
- **`RateLimiterService`**: Service managing multiple rate limiters

### Data Structures

- **`Queue<Long>`**: Stores request timestamps for sliding window
- **`ConcurrentHashMap`**: Thread-safe storage for client data
- **`LinkedList`**: Efficient queue operations for timestamp management

## Sliding Window Algorithm

### How It Works
1. **Request Arrival**: New request arrives with timestamp
2. **Window Cleanup**: Remove requests older than window size
3. **Limit Check**: Count remaining requests in current window
4. **Decision**: Allow if under limit, deny if over limit
5. **Update**: Add new request timestamp to window

### Time Complexity
- **Request Processing**: O(k) where k = requests in window
- **Memory Usage**: O(n) where n = max requests per client
- **Cleanup**: O(k) for removing old requests

## Usage

### Compile and Run
```bash
# Compile all classes
javac *.java

# Run interactive mode
java RateLimiterDriver

# Run test suite
java TestRateLimiter
```

### Example Commands
```bash
# Make requests
request user1
request user2 5,30  # 5 requests per 30 seconds

# Check status
status user1

# Configure custom limits
config user1 20 60  # 20 requests per 60 seconds

# View statistics
stats user1
stats  # All clients

# Reset limits
reset user1
reset all
```

## Configuration Examples

### Basic Configuration
```java
RateLimiterConfig config = new RateLimiterConfig.Builder()
    .maxRequests(100)
    .windowSizeSeconds(60)
    .clientId("api-client")
    .build();
```

### Custom Client Configuration
```java
// 10 requests per minute
RateLimiterConfig config = new RateLimiterConfig.Builder()
    .maxRequests(10)
    .windowSizeSeconds(60)
    .build();

// 5 requests per 30 seconds
RateLimiterConfig config = new RateLimiterConfig.Builder()
    .maxRequests(5)
    .windowSizeSeconds(30)
    .build();
```

## API Examples

### Basic Usage
```java
// Create rate limiter
RateLimiterConfig config = new RateLimiterConfig.Builder()
    .maxRequests(10)
    .windowSizeSeconds(60)
    .build();

SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(config);

// Check request
Request request = new Request("client1", "req_123");
RateLimitResult result = rateLimiter.isAllowed(request);

if (result.isAllowed()) {
    // Process request
    System.out.println("Request allowed");
} else {
    // Reject request
    System.out.println("Rate limit exceeded");
}
```

### Service Usage
```java
// Create service with default config
RateLimiterService service = new RateLimiterService(defaultConfig);

// Check request
Request request = new Request("client1", "req_123");
RateLimitResult result = service.isAllowed(request);

// Get status
RateLimitResult status = service.getStatus("client1");

// Reset client
service.reset("client1");
```

## Test Coverage

The test suite covers:
- ✅ Basic rate limiting functionality
- ✅ Multiple client support
- ✅ Custom configurations
- ✅ Sliding window behavior
- ✅ Reset functionality
- ✅ Statistics and monitoring
- ✅ Edge cases and error handling

## Performance Characteristics

- **Memory Efficient**: Only stores timestamps, not full requests
- **Fast Lookup**: O(1) client lookup with HashMap
- **Automatic Cleanup**: Old requests are automatically removed
- **Thread Safe**: Concurrent operations supported
- **Scalable**: Supports thousands of clients

## Real-world Applications

- **API Rate Limiting**: Protect APIs from abuse
- **User Authentication**: Limit login attempts
- **Resource Protection**: Prevent resource exhaustion
- **Load Balancing**: Distribute load evenly
- **Cost Control**: Limit expensive operations

## Extensibility

The system is designed to be easily extensible:
- **New Algorithms**: Implement `RateLimiter` interface
- **Storage Backends**: Replace in-memory storage with Redis/Database
- **Metrics**: Add detailed monitoring and alerting
- **Persistence**: Save rate limit state across restarts
- **Distributed**: Scale across multiple servers

## Machine Coding Interview Tips

1. **Start Simple**: Begin with basic sliding window implementation
2. **Add Features Gradually**: Multi-client, configuration, statistics
3. **Use Design Patterns**: Strategy, Builder, Factory patterns
4. **Handle Edge Cases**: Empty windows, concurrent access, cleanup
5. **Optimize**: Memory usage, time complexity, thread safety
6. **Test Thoroughly**: Unit tests, integration tests, edge cases
