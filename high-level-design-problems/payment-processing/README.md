# Payment Processing Design

## Problem Statement
Design a high-performance payment processing system that can handle millions of transactions per second, support multiple payment methods, ensure data consistency, and provide real-time transaction monitoring with high availability and fault tolerance.

## Requirements
- **Scale**: 1M+ TPS, 100M+ transactions/day
- **Latency**: < 100ms for 95th percentile
- **Availability**: 99.99% uptime
- **Consistency**: Strong consistency for critical operations
- **Features**: Multiple payment methods, real-time processing, fraud detection

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Applications                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   E-commerce│  │   Mobile    │  │   POS       │            │
│  │   Website   │  │    App      │  │   Terminal  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway / Load Balancer                 │
│                    (Rate Limiting, Auth, SSL)                  │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Payment Processing Service                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ Transaction │  │   Payment   │  │   Fraud     │            │
│  │  Manager    │  │   Router    │  │  Detection  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Refund    │  │  Settlement │  │  Monitoring │            │
│  │  Manager    │  │   Engine    │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Message Queue (Kafka)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ Transaction │  │   Payment   │  │  Settlement │            │
│  │   Events    │  │   Events    │  │   Events    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Layer                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ PostgreSQL  │  │    Redis    │  │   MongoDB   │            │
│  │ (Transactions)│  │   (Cache)   │  │ (Analytics)│            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Payment Processors                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Stripe    │  │   PayPal    │  │   Square    │            │
│  │   Razorpay  │  │   Adyen     │  │   Braintree│            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. Transaction Manager
- **Purpose**: Handle transaction lifecycle
- **Features**:
  - Transaction validation
  - Status management
  - Idempotency handling
  - Rollback mechanisms

### 2. Payment Router
- **Purpose**: Route payments to processors
- **Features**:
  - Load balancing
  - Failover mechanisms
  - Cost optimization
  - Geographic routing

### 3. Fraud Detection
- **Purpose**: Real-time fraud prevention
- **Features**:
  - ML-based risk scoring
  - Rule-based filtering
  - Velocity checks
  - Device fingerprinting

### 4. Settlement Engine
- **Purpose**: Handle merchant settlements
- **Features**:
  - Batch processing
  - Multi-currency support
  - Tax calculations
  - Reporting

## Database Design

### Transactions Table
```sql
transactions (
    id, merchant_id, customer_id, amount, currency,
    payment_method, status, processor_id, created_at
)
```

### Payment Methods Table
```sql
payment_methods (
    id, customer_id, type, token, is_default,
    expiry_date, created_at
)
```

### Settlements Table
```sql
settlements (
    id, merchant_id, amount, currency, status,
    settlement_date, batch_id, created_at
)
```

## Key Design Decisions

### 1. Processing Strategy
**Choice**: Asynchronous with synchronous response
- **Synchronous**: Immediate response for UX
- **Asynchronous**: Reliable background processing
- **Trade-off**: Complexity vs Performance

### 2. Data Storage
**Choice**: Multi-database approach
- **PostgreSQL**: ACID transactions
- **Redis**: Caching and sessions
- **MongoDB**: Analytics and logs
- **Trade-off**: Consistency vs Performance

### 3. Fraud Detection
**Choice**: Real-time + Batch processing
- **Real-time**: Immediate risk assessment
- **Batch**: Complex ML model training
- **Trade-off**: Accuracy vs Latency

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Transactions**: 100M × 1KB = 100GB/day
- **Payment Methods**: 50M × 500 bytes = 25GB
- **Settlements**: 10M × 2KB = 20GB/day
- **Total**: ~145GB/day, 4.35TB/month

### Throughput Requirements
- **Transactions per second**: 1M
- **Peak multiplier**: 10x = 10M TPS
- **Required workers**: 10M × 0.1s = 1M workers
- **With redundancy**: 3M workers

### Network Requirements
- **Request size**: 2KB
- **Response size**: 1KB
- **Peak bandwidth**: 10M × 3KB = 30GB/s

## Trade-offs

### 1. Consistency vs Performance
**Strong Consistency** (Chosen):
- ✅ Data always consistent
- ✅ ACID properties
- ❌ Higher latency

### 2. Synchronous vs Asynchronous
**Hybrid Approach** (Chosen):
- ✅ Fast user response
- ✅ Reliable processing
- ❌ Increased complexity

### 3. Security vs Performance
**Security First** (Chosen):
- ✅ PCI DSS compliance
- ✅ Fraud prevention
- ❌ Higher latency

## Scalability Strategies

### 1. Horizontal Scaling
- **Microservices**: Independent scaling
- **Database**: Sharding by merchant_id
- **Cache**: Redis cluster
- **Load Balancing**: Multiple regions

### 2. Caching Strategy
- **L1**: Application cache (1 second)
- **L2**: Redis cache (1 minute)
- **L3**: CDN for static content
- **Invalidation**: Event-driven

### 3. Database Optimization
- **Sharding**: By merchant_id
- **Indexing**: Optimized queries
- **Partitioning**: Time-based
- **Archiving**: Old transactions

## Security Considerations

### 1. Data Protection
- **Encryption**: AES-256 at rest and in transit
- **Tokenization**: Sensitive data replacement
- **PCI DSS**: Compliance requirements
- **Key Management**: HSM-based

### 2. Authentication & Authorization
- **API Keys**: Service authentication
- **JWT Tokens**: User sessions
- **OAuth 2.0**: Third-party access
- **Rate Limiting**: Abuse prevention

### 3. Fraud Prevention
- **ML Models**: Real-time scoring
- **Rule Engine**: Custom rules
- **Device Tracking**: Fingerprinting
- **Behavioral Analysis**: Pattern detection

## Interview Questions & Answers

### Q: How do you ensure payment processing reliability?
**A**: 
1. **Idempotency**: Unique transaction IDs
2. **Retry Logic**: Exponential backoff
3. **Circuit Breakers**: Prevent cascade failures
4. **Dead Letter Queue**: Store failed transactions
5. **Monitoring**: Real-time alerts

### Q: How do you handle high transaction volumes?
**A**:
1. **Horizontal Scaling**: Multiple processing nodes
2. **Load Balancing**: Distribute load evenly
3. **Caching**: Reduce database load
4. **Async Processing**: Background processing
5. **Database Sharding**: Partition data

### Q: How do you ensure payment security?
**A**:
1. **Encryption**: AES-256 for data protection
2. **Tokenization**: Replace sensitive data
3. **PCI DSS**: Compliance requirements
4. **Fraud Detection**: ML-based risk scoring
5. **Audit Logging**: Complete transaction trails

## Cost Estimation
- **Compute**: $8,000/month (microservices)
- **Database**: $3,000/month (PostgreSQL + Redis)
- **Storage**: $2,000/month (transaction data)
- **External APIs**: $5,000/month (processor fees)
- **Security**: $2,500/month (compliance tools)
- **Total**: ~$20,500/month
