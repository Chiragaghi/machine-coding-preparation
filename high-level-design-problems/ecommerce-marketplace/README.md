# E-commerce/Zepto-like Marketplace System

## Problem Statement
Design a fast grocery delivery marketplace similar to Zepto that can handle high-volume orders, real-time inventory management, and ultra-fast delivery (15-30 minutes) while maintaining data consistency and providing excellent user experience.

## Requirements

### Functional Requirements
- User registration and authentication
- Product catalog with search and filtering
- Shopping cart and checkout
- Real-time inventory management
- Order processing and tracking
- Payment processing
- Delivery scheduling and tracking
- Vendor/seller management
- Review and rating system

### Non-Functional Requirements
- **Latency**: < 200ms for 95th percentile
- **Throughput**: 100K+ orders/day
- **Availability**: 99.9% uptime
- **Consistency**: Strong consistency for inventory
- **Scalability**: Handle 10x traffic spikes
- **Delivery Time**: 15-30 minutes average

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Applications                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Mobile    │  │   Web App   │  │  Vendor App │            │
│  │    App      │  │             │  │             │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway / CDN                           │
│                    (CloudFlare / AWS)                          │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Microservices Layer                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │    User     │  │   Product   │  │   Order     │            │
│  │  Service    │  │   Service   │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │  Inventory  │  │  Payment    │  │  Delivery   │            │
│  │   Service   │  │   Service   │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │  Search     │  │  Review     │  │  Analytics  │            │
│  │   Service   │  │   Service   │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Message Queue (Kafka)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Order     │  │  Inventory  │  │  Delivery   │            │
│  │   Events    │  │   Events    │  │   Events    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Layer                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ PostgreSQL  │  │    Redis    │  │ ElasticSearch│            │
│  │ (Primary DB)│  │   (Cache)   │  │  (Search)   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   MongoDB   │  │   S3/CDN    │  │   SQS       │            │
│  │ (Analytics) │  │ (Media)     │  │ (Queues)    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Services                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Stripe    │  │   Twilio    │  │   Google    │            │
│  │ (Payments)  │  │   (SMS)     │  │  Maps API   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Microservices

### 1. User Service
- **Purpose**: Handle user authentication and profile management
- **Responsibilities**:
  - User registration/login
  - Profile management
  - Address management
  - Authentication tokens

### 2. Product Service
- **Purpose**: Manage product catalog and inventory
- **Responsibilities**:
  - Product CRUD operations
  - Category management
  - Inventory tracking
  - Product search

### 3. Order Service
- **Purpose**: Handle order lifecycle
- **Responsibilities**:
  - Order creation and processing
  - Order status updates
  - Order history
  - Order cancellation

### 4. Inventory Service
- **Purpose**: Real-time inventory management
- **Responsibilities**:
  - Stock tracking
  - Reservation management
  - Low stock alerts
  - Inventory updates

### 5. Payment Service
- **Purpose**: Handle payment processing
- **Responsibilities**:
  - Payment processing
  - Refund handling
  - Payment methods
  - Transaction history

### 6. Delivery Service
- **Purpose**: Manage delivery operations
- **Responsibilities**:
  - Delivery scheduling
  - Driver assignment
  - Route optimization
  - Delivery tracking

## Database Design

### 1. Users Table
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

### 2. Products Table
```sql
CREATE TABLE products (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category_id UUID REFERENCES categories(id),
    vendor_id UUID REFERENCES vendors(id),
    price DECIMAL(10,2) NOT NULL,
    unit VARCHAR(50) NOT NULL, -- kg, piece, liter
    image_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

### 3. Inventory Table
```sql
CREATE TABLE inventory (
    id UUID PRIMARY KEY,
    product_id UUID REFERENCES products(id),
    warehouse_id UUID REFERENCES warehouses(id),
    available_quantity INTEGER NOT NULL,
    reserved_quantity INTEGER DEFAULT 0,
    min_stock_level INTEGER DEFAULT 0,
    last_updated TIMESTAMP DEFAULT NOW()
);
```

### 4. Orders Table
```sql
CREATE TABLE orders (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    status VARCHAR(20) NOT NULL, -- pending, confirmed, preparing, out_for_delivery, delivered, cancelled
    total_amount DECIMAL(10,2) NOT NULL,
    delivery_address JSONB NOT NULL,
    delivery_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

### 5. Order Items Table
```sql
CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID REFERENCES orders(id),
    product_id UUID REFERENCES products(id),
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL
);
```

## Real-time Inventory Management

### 1. Inventory Reservation
```java
@Service
public class InventoryService {
    
    @Transactional
    public boolean reserveInventory(String productId, int quantity) {
        // Check availability
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory.getAvailableQuantity() < quantity) {
            return false;
        }
        
        // Reserve inventory
        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);
        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventoryRepository.save(inventory);
        
        // Publish event
        eventPublisher.publishEvent(new InventoryReservedEvent(productId, quantity));
        return true;
    }
    
    @Transactional
    public void releaseInventory(String productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId);
        inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);
        inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        inventoryRepository.save(inventory);
    }
}
```

### 2. Inventory Updates
```java
@Component
public class InventoryUpdateHandler {
    
    @KafkaListener(topics = "inventory-updates")
    public void handleInventoryUpdate(InventoryUpdateEvent event) {
        // Update cache
        redisTemplate.opsForValue().set(
            "inventory:" + event.getProductId(),
            event.getAvailableQuantity(),
            Duration.ofMinutes(30)
        );
        
        // Update search index
        searchService.updateProductAvailability(
            event.getProductId(),
            event.getAvailableQuantity()
        );
    }
}
```

## Order Processing Flow

### 1. Order Creation
```java
@Service
public class OrderService {
    
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        // 1. Validate user
        User user = userService.getUser(request.getUserId());
        
        // 2. Reserve inventory for all items
        for (OrderItemRequest item : request.getItems()) {
            boolean reserved = inventoryService.reserveInventory(
                item.getProductId(),
                item.getQuantity()
            );
            if (!reserved) {
                throw new InsufficientInventoryException(item.getProductId());
            }
        }
        
        // 3. Calculate total
        BigDecimal total = calculateTotal(request.getItems());
        
        // 4. Create order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(total);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order = orderRepository.save(order);
        
        // 5. Create order items
        for (OrderItemRequest item : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.getProductId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(item.getUnitPrice());
            orderItem.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItemRepository.save(orderItem);
        }
        
        // 6. Publish order created event
        eventPublisher.publishEvent(new OrderCreatedEvent(order.getId()));
        
        return order;
    }
}
```

### 2. Order Processing Pipeline
```java
@Component
public class OrderProcessor {
    
    @KafkaListener(topics = "order-created")
    public void processOrder(OrderCreatedEvent event) {
        Order order = orderService.getOrder(event.getOrderId());
        
        // 1. Process payment
        PaymentResult payment = paymentService.processPayment(order);
        if (!payment.isSuccess()) {
            orderService.updateOrderStatus(order.getId(), OrderStatus.PAYMENT_FAILED);
            return;
        }
        
        // 2. Confirm order
        orderService.updateOrderStatus(order.getId(), OrderStatus.CONFIRMED);
        
        // 3. Assign delivery slot
        DeliverySlot slot = deliveryService.assignDeliverySlot(order);
        orderService.updateDeliveryTime(order.getId(), slot.getDeliveryTime());
        
        // 4. Notify vendor
        notificationService.notifyVendor(order);
        
        // 5. Start preparation
        orderService.updateOrderStatus(order.getId(), OrderStatus.PREPARING);
    }
}
```

## Search and Discovery

### 1. Elasticsearch Integration
```java
@Service
public class SearchService {
    
    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;
    
    public SearchResponse<Product> searchProducts(SearchRequest request) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        // Text search
        if (StringUtils.hasText(request.getQuery())) {
            query.must(QueryBuilders.multiMatchQuery(request.getQuery())
                .field("name", 3.0f)
                .field("description", 1.0f)
                .field("category.name", 2.0f)
                .type(MultiMatchQueryBuilder.Type.BEST_FIELDS));
        }
        
        // Category filter
        if (request.getCategoryId() != null) {
            query.filter(QueryBuilders.termQuery("category.id", request.getCategoryId()));
        }
        
        // Price range
        if (request.getMinPrice() != null) {
            query.filter(QueryBuilders.rangeQuery("price").gte(request.getMinPrice()));
        }
        if (request.getMaxPrice() != null) {
            query.filter(QueryBuilders.rangeQuery("price").lte(request.getMaxPrice()));
        }
        
        // Availability filter
        query.filter(QueryBuilders.termQuery("isAvailable", true));
        
        // Location-based filtering
        if (request.getLatitude() != null && request.getLongitude() != null) {
            query.filter(QueryBuilders.geoDistanceQuery("warehouse.location")
                .point(request.getLatitude(), request.getLongitude())
                .distance("10km"));
        }
        
        SearchQuery searchQuery = new NativeSearchQueryBuilder()
            .withQuery(query)
            .withPageable(PageRequest.of(request.getPage(), request.getSize()))
            .withSort(SortBuilders.fieldSort("_score").order(SortOrder.DESC))
            .build();
        
        return elasticsearchTemplate.query(searchQuery, new SearchResultMapper() {
            @Override
            public <T> AggregatedPage<T> mapResults(SearchResponse response, Class<T> clazz, Pageable pageable) {
                // Map search results to Product objects
                return mapSearchResults(response, clazz, pageable);
            }
        });
    }
}
```

## Delivery Optimization

### 1. Route Optimization
```java
@Service
public class DeliveryOptimizationService {
    
    public List<DeliveryRoute> optimizeRoutes(List<Order> orders) {
        // Group orders by delivery area
        Map<String, List<Order>> ordersByArea = orders.stream()
            .collect(Collectors.groupingBy(this::getDeliveryArea));
        
        List<DeliveryRoute> routes = new ArrayList<>();
        
        for (Map.Entry<String, List<Order>> entry : ordersByArea.entrySet()) {
            String area = entry.getKey();
            List<Order> areaOrders = entry.getValue();
            
            // Use TSP algorithm for route optimization
            DeliveryRoute route = solveTSP(areaOrders);
            routes.add(route);
        }
        
        return routes;
    }
    
    private DeliveryRoute solveTSP(List<Order> orders) {
        // Implement Traveling Salesman Problem algorithm
        // Consider factors like:
        // - Distance between delivery points
        // - Traffic conditions
        // - Delivery time windows
        // - Driver capacity
        return new DeliveryRoute(orders);
    }
}
```

### 2. Real-time Tracking
```java
@Service
public class DeliveryTrackingService {
    
    @KafkaListener(topics = "delivery-location-updates")
    public void updateDeliveryLocation(LocationUpdateEvent event) {
        // Update delivery location in database
        deliveryRepository.updateLocation(event.getDeliveryId(), event.getLatitude(), event.getLongitude());
        
        // Notify customer
        Order order = orderService.getOrderByDeliveryId(event.getDeliveryId());
        notificationService.sendLocationUpdate(order.getUserId(), event.getLatitude(), event.getLongitude());
        
        // Update ETA
        Duration eta = calculateETA(event.getLatitude(), event.getLongitude(), order.getDeliveryAddress());
        deliveryRepository.updateETA(event.getDeliveryId(), eta);
    }
}
```

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Products**: 100K products × 2KB = 200MB
- **Orders per day**: 100K × 1KB = 100MB
- **User data**: 1M users × 500 bytes = 500MB
- **Images**: 100K products × 500KB = 50GB
- **Total storage**: ~55GB

### Throughput Requirements
- **Orders per second**: 100K ÷ 86400 = 1.2 orders/sec
- **Peak orders per second**: 10 orders/sec (10x multiplier)
- **Database writes per second**: 50 (orders + inventory updates)
- **Database reads per second**: 500 (product searches, order lookups)

### Network Requirements
- **Average request size**: 1KB
- **Average response size**: 10KB
- **Peak requests per second**: 1000
- **Peak bandwidth**: 1000 × 11KB = 11MB/s

## Trade-offs

### 1. Consistency vs Availability
**Strong Consistency**:
- ✅ Inventory always accurate
- ❌ Lower availability during failures
- ❌ Higher latency

**Eventual Consistency** (Chosen for non-critical data):
- ✅ Higher availability
- ✅ Better performance
- ❌ Temporary inconsistencies

### 2. Monolithic vs Microservices
**Monolithic**:
- ✅ Simpler deployment
- ✅ Easier debugging
- ❌ Harder to scale
- ❌ Technology lock-in

**Microservices** (Chosen):
- ✅ Independent scaling
- ✅ Technology diversity
- ✅ Fault isolation
- ❌ Increased complexity

### 3. Database Choice
**PostgreSQL** (Chosen):
- ✅ ACID compliance
- ✅ Complex queries
- ✅ JSON support
- ❌ Scaling complexity

**NoSQL** (Alternative):
- ✅ Better horizontal scaling
- ❌ Eventual consistency
- ❌ Limited query capabilities

## Scalability Strategies

### 1. Horizontal Scaling
- **Microservices**: Scale independently
- **Database**: Read replicas
- **Cache**: Redis cluster
- **Search**: Elasticsearch cluster

### 2. Caching Strategy
- **CDN**: Static content (images, CSS, JS)
- **Redis**: Product data, user sessions
- **Application**: Frequently accessed data
- **Database**: Query result caching

### 3. Load Balancing
- **API Gateway**: Route requests
- **Database**: Read/write splitting
- **Microservices**: Round-robin, least connections
- **CDN**: Geographic distribution

## Monitoring and Alerting

### Key Metrics
- **Order success rate**: > 99%
- **Average delivery time**: < 25 minutes
- **API response time**: < 200ms
- **Inventory accuracy**: > 99.9%

### Alerts
- High order failure rate (> 1%)
- Long delivery times (> 30 minutes)
- Low inventory levels
- Payment processing failures

## Security Considerations

### 1. Authentication & Authorization
- **JWT Tokens**: Stateless authentication
- **OAuth 2.0**: Third-party login
- **RBAC**: Role-based access control
- **API Keys**: Service-to-service communication

### 2. Data Protection
- **Encryption**: At rest and in transit
- **PCI DSS**: Payment data compliance
- **GDPR**: User data protection
- **PII Masking**: Log data protection

### 3. API Security
- **Rate Limiting**: Prevent abuse
- **Input Validation**: Prevent injection attacks
- **HTTPS**: Encrypt all communications
- **CORS**: Control cross-origin requests

## Interview Questions and Answers

### Q: How do you handle inventory overselling?
**A**: 
1. **Reservation System**: Reserve inventory during checkout
2. **Atomic Operations**: Use database transactions
3. **Real-time Updates**: Update inventory immediately
4. **Monitoring**: Alert on low stock levels
5. **Fallback**: Cancel orders if inventory unavailable

### Q: How do you optimize delivery routes?
**A**:
1. **Geographic Clustering**: Group nearby orders
2. **TSP Algorithm**: Optimize delivery sequence
3. **Real-time Traffic**: Use traffic data
4. **Driver Capacity**: Consider vehicle size
5. **Time Windows**: Respect delivery slots

### Q: How do you handle peak traffic during flash sales?
**A**:
1. **Auto-scaling**: Scale services automatically
2. **Caching**: Cache product data aggressively
3. **Queue Management**: Use message queues
4. **CDN**: Serve static content from edge
5. **Rate Limiting**: Prevent system overload

## Implementation Timeline

### Phase 1 (8 weeks)
- User and product services
- Basic order processing
- Payment integration
- Simple delivery tracking

### Phase 2 (8 weeks)
- Inventory management
- Search and filtering
- Advanced order processing
- Delivery optimization

### Phase 3 (6 weeks)
- Analytics and reporting
- Performance optimization
- Security hardening
- Monitoring and alerting

## Cost Estimation

### Infrastructure (Monthly)
- **Compute**: $3,000 (microservices)
- **Database**: $1,500 (PostgreSQL + Redis)
- **Storage**: $500 (S3 + images)
- **CDN**: $300 (CloudFlare)
- **Monitoring**: $200 (tools)
- **Total**: ~$5,500/month

### External Services (Monthly)
- **Payment Processing**: $2,000 (2% of transactions)
- **SMS/Notifications**: $500 (Twilio)
- **Maps API**: $300 (Google Maps)
- **Total**: ~$2,800/month

### Total Monthly Cost: ~$8,300
