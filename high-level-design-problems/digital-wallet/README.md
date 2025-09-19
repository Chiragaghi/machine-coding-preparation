# Digital Wallet Design

## Problem Statement
Design a comprehensive digital wallet system that supports multiple wallet types (prepaid, postpaid, gift cards), handles money transfers, manages balances, and provides real-time transaction processing with high security and availability.

## Requirements
- **Scale**: 100M+ users, 50M+ transactions/day
- **Latency**: < 1 second for wallet operations
- **Availability**: 99.99% uptime
- **Security**: End-to-end encryption, fraud detection
- **Features**: Multiple wallet types, P2P transfers, bill payments, rewards

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Applications                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Mobile    │  │    Web      │  │   POS       │            │
│  │    App      │  │   Portal    │  │   Terminal  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Wallet Service                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Balance   │  │ Transaction │  │   Transfer  │            │
│  │  Manager    │  │  Processor  │  │   Manager   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Rewards   │  │   KYC       │  │   Fraud     │            │
│  │  Manager    │  │  Manager    │  │  Detection  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Message Queue (Kafka)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ Transaction │  │   Balance   │  │   Transfer  │            │
│  │   Events    │  │   Events    │  │   Events    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Layer                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ PostgreSQL  │  │    Redis    │  │   MongoDB   │            │
│  │ (Wallets)   │  │   (Cache)   │  │ (Analytics)│            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Services                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Banks     │  │   Payment   │  │   KYC       │            │
│  │   (IMPS)    │  │  Gateways   │  │ Providers   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. Balance Manager
- **Purpose**: Manage wallet balances
- **Features**:
  - Real-time balance updates
  - Multi-currency support
  - Balance locking for transactions
  - Balance history tracking

### 2. Transaction Processor
- **Purpose**: Handle wallet transactions
- **Features**:
  - Transaction validation
  - Balance checks
  - Transaction logging
  - Rollback mechanisms

### 3. Transfer Manager
- **Purpose**: Handle money transfers
- **Features**:
  - P2P transfers
  - Bank transfers
  - Merchant payments
  - Transfer limits

### 4. Rewards Manager
- **Purpose**: Manage loyalty and rewards
- **Features**:
  - Points accumulation
  - Cashback processing
  - Promotional campaigns
  - Redemption tracking

## Database Design

### Wallets Table
```sql
wallets (
    id, user_id, wallet_type, balance, currency,
    status, created_at, updated_at
)
```

### Transactions Table
```sql
transactions (
    id, wallet_id, type, amount, currency,
    status, description, created_at, updated_at
)
```

### Transfers Table
```sql
transfers (
    id, from_wallet_id, to_wallet_id, amount,
    currency, status, created_at, updated_at
)
```

### Rewards Table
```sql
rewards (
    id, user_id, points, type, description,
    expiry_date, created_at, updated_at
)
```

## Key Design Decisions

### 1. Balance Management
**Choice**: Event sourcing with eventual consistency
- **Event Sourcing**: Complete transaction history
- **Eventual Consistency**: Better performance
- **Trade-off**: Complexity vs Performance

### 2. Transaction Processing
**Choice**: Two-phase commit with compensation
- **ACID Properties**: Data consistency
- **Compensation**: Handle failures
- **Trade-off**: Performance vs Consistency

### 3. Fraud Detection
**Choice**: Real-time ML-based detection
- **Real-time**: Immediate risk assessment
- **ML Models**: Pattern recognition
- **Rule Engine**: Custom business rules
- **Trade-off**: Accuracy vs Latency

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Wallets**: 100M × 200 bytes = 20GB
- **Transactions**: 50M × 1KB = 50GB/day
- **Transfers**: 10M × 500 bytes = 5GB/day
- **Rewards**: 50M × 300 bytes = 15GB
- **Total**: ~90GB/day, 2.7TB/month

### Throughput Requirements
- **Transactions per second**: 50K
- **Peak multiplier**: 10x = 500K TPS
- **Required workers**: 500K × 0.1s = 50K workers
- **With redundancy**: 150K workers

### Network Requirements
- **Request size**: 1KB
- **Response size**: 500 bytes
- **Peak bandwidth**: 500K × 1.5KB = 750MB/s

## Trade-offs

### 1. Consistency vs Performance
**Eventual Consistency** (Chosen):
- ✅ Higher performance
- ✅ Better availability
- ❌ Temporary inconsistencies

### 2. Synchronous vs Asynchronous
**Hybrid Approach** (Chosen):
- ✅ Fast user response
- ✅ Reliable processing
- ❌ Increased complexity

### 3. Security vs Usability
**Security First** (Chosen):
- ✅ Fraud prevention
- ✅ Data protection
- ❌ Additional friction

## Scalability Strategies

### 1. Horizontal Scaling
- **Microservices**: Independent scaling
- **Database**: Sharding by user_id
- **Cache**: Redis cluster
- **Load Balancing**: Multiple regions

### 2. Caching Strategy
- **L1**: Application cache (1 second)
- **L2**: Redis cache (1 minute)
- **L3**: CDN for static content
- **Invalidation**: Event-driven

### 3. Database Optimization
- **Sharding**: By user_id
- **Indexing**: Optimized queries
- **Partitioning**: Time-based
- **Archiving**: Old transactions

## Security Considerations

### 1. Data Protection
- **Encryption**: AES-256 for sensitive data
- **Tokenization**: Replace sensitive data
- **Key Management**: HSM-based
- **Audit Logging**: Complete trails

### 2. Authentication & Authorization
- **Multi-factor Auth**: SMS, OTP, biometric
- **Session Management**: Secure tokens
- **API Security**: Rate limiting
- **Access Control**: Role-based

### 3. Fraud Prevention
- **ML Models**: Risk scoring
- **Device Tracking**: Fingerprinting
- **Behavioral Analysis**: Pattern detection
- **Real-time Monitoring**: Anomaly detection

## Interview Questions & Answers

### Q: How do you handle wallet balance consistency?
**A**: 
1. **Event Sourcing**: Complete transaction history
2. **Two-phase Commit**: Ensure atomicity
3. **Compensation**: Handle failures gracefully
4. **Audit Trail**: Complete transaction logs
5. **Reconciliation**: Regular balance checks

### Q: How do you prevent double-spending?
**A**:
1. **Balance Locking**: Lock balance during transaction
2. **Idempotency**: Unique transaction IDs
3. **Atomic Operations**: Database transactions
4. **Real-time Validation**: Check balance before processing
5. **Audit Logging**: Complete transaction trails

### Q: How do you handle wallet transfers?
**A**:
1. **Validation**: Check sender balance and limits
2. **Atomic Transfer**: Use database transactions
3. **Notification**: Real-time updates to both parties
4. **Audit Trail**: Complete transfer history
5. **Fraud Detection**: Risk assessment for transfers

## Cost Estimation
- **Compute**: $4,000/month (microservices)
- **Database**: $2,500/month (PostgreSQL + Redis)
- **Storage**: $1,000/month (transaction data)
- **External APIs**: $2,000/month (banking APIs)
- **Security**: $1,200/month (fraud detection)
- **Total**: ~$10,700/month
