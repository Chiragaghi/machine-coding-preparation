# Payment Gateway Design

## Problem Statement
Design a scalable payment gateway system that can handle millions of transactions per day, support multiple payment methods, ensure security and compliance, and provide real-time transaction processing with high availability.

## Requirements
- **Scale**: 10M+ transactions/day, 100K+ TPS
- **Latency**: < 2 seconds for 95th percentile
- **Availability**: 99.99% uptime
- **Security**: PCI DSS compliance, fraud detection
- **Features**: Multiple payment methods, refunds, settlements, reporting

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
│                    Payment Gateway Service                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ Transaction │  │   Payment   │  │   Fraud     │            │
│  │  Processor  │  │   Router    │  │  Detection  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Refund    │  │  Settlement │  │  Reporting  │            │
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

### 1. Transaction Processor
- **Purpose**: Handle transaction lifecycle
- **Responsibilities**:
  - Transaction validation
  - Payment method routing
  - Status management
  - Idempotency handling

### 2. Payment Router
- **Purpose**: Route payments to appropriate processors
- **Features**:
  - Load balancing across processors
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
    payment_method, status, processor_id, processor_transaction_id,
    created_at, updated_at, settled_at
)
```

### Payment Methods Table
```sql
payment_methods (
    id, customer_id, type, token, is_default,
    expiry_date, created_at, updated_at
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

### 1. Payment Processing Strategy
**Choice**: Asynchronous with synchronous response
- **Synchronous**: Immediate response for user experience
- **Asynchronous**: Background processing for reliability
- **Trade-off**: Complexity vs User Experience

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
- **Transactions**: 10M × 1KB = 10GB/day
- **Payment Methods**: 50M × 500 bytes = 25GB
- **Settlements**: 1M × 2KB = 2GB/day
- **Total**: ~37GB/day, 1.1TB/month

### Throughput Requirements
- **Transactions per second**: 100K
- **Peak multiplier**: 10x = 1M TPS
- **Required workers**: 1M × 0.1s = 100K workers
- **With redundancy**: 300K workers

### Network Requirements
- **Request size**: 2KB
- **Response size**: 1KB
- **Peak bandwidth**: 1M × 3KB = 3GB/s

## Trade-offs

### 1. Consistency vs Availability
**Eventual Consistency** (Chosen):
- ✅ Higher availability
- ✅ Better performance
- ❌ Temporary inconsistencies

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
- **Database**: Read replicas, sharding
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

### Q: How do you ensure payment security?
**A**: 
1. **Encryption**: AES-256 for data at rest and in transit
2. **Tokenization**: Replace sensitive data with tokens
3. **PCI DSS**: Compliance with security standards
4. **Fraud Detection**: ML-based risk scoring
5. **Audit Logging**: Complete transaction trails

### Q: How do you handle payment failures?
**A**:
1. **Retry Logic**: Exponential backoff with max retries
2. **Circuit Breakers**: Prevent cascade failures
3. **Fallback Processors**: Alternative payment routes
4. **Dead Letter Queue**: Store failed transactions
5. **Manual Review**: Flag suspicious transactions

### Q: How do you scale to 1 billion transactions?
**A**:
1. **Microservices**: Independent scaling
2. **Database Sharding**: Partition by merchant_id
3. **Caching**: Multi-level caching strategy
4. **CDN**: Global content distribution
5. **Edge Computing**: Process closer to users

## Cost Estimation
- **Compute**: $5,000/month (microservices)
- **Database**: $2,000/month (PostgreSQL + Redis)
- **Storage**: $1,000/month (transaction data)
- **External APIs**: $3,000/month (processor fees)
- **Security**: $1,500/month (compliance tools)
- **Total**: ~$12,500/month
