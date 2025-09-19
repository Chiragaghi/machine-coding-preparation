# Payment Methods Design

## Problem Statement
Design a flexible payment methods management system that supports multiple payment types (cards, UPI, wallets, BNPL), handles tokenization, manages customer preferences, and ensures secure payment processing across different channels.

## Requirements
- **Scale**: 50M+ payment methods, 1M+ users
- **Latency**: < 500ms for payment method operations
- **Availability**: 99.9% uptime
- **Security**: PCI DSS compliance, tokenization
- **Features**: Multiple payment types, recurring payments, fraud detection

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
│                    Payment Methods Service                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Card      │  │    UPI      │  │   Wallet    │            │
│  │  Manager    │  │  Manager    │  │  Manager    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   BNPL      │  │  Tokenization│  │   Fraud     │            │
│  │  Manager    │  │   Service    │  │  Detection  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Layer                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ PostgreSQL  │  │    Redis    │  │   Vault     │            │
│  │ (Metadata)  │  │   (Cache)   │  │ (Secrets)   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Services                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Card      │  │    UPI      │  │   Wallet    │            │
│  │ Networks    │  │  Networks   │  │  Providers  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. Card Manager
- **Purpose**: Handle credit/debit card operations
- **Features**:
  - Card tokenization
  - Expiry management
  - CVV validation
  - Card verification

### 2. UPI Manager
- **Purpose**: Manage UPI payment methods
- **Features**:
  - VPA management
  - QR code generation
  - UPI ID validation
  - Bank account linking

### 3. Wallet Manager
- **Purpose**: Handle digital wallet payments
- **Features**:
  - Wallet balance checks
  - Transaction limits
  - Wallet linking
  - Balance updates

### 4. BNPL Manager
- **Purpose**: Buy Now Pay Later functionality
- **Features**:
  - Credit limit management
  - Payment scheduling
  - Risk assessment
  - Collection management

## Database Design

### Payment Methods Table
```sql
payment_methods (
    id, customer_id, type, token, is_default,
    metadata, expiry_date, status, created_at
)
```

### Card Details Table
```sql
card_details (
    id, payment_method_id, last_four_digits,
    card_type, issuer, expiry_month, expiry_year
)
```

### UPI Details Table
```sql
upi_details (
    id, payment_method_id, vpa, bank_name,
    account_type, is_verified
)
```

### Wallet Details Table
```sql
wallet_details (
    id, payment_method_id, wallet_provider,
    wallet_id, balance, currency
)
```

## Key Design Decisions

### 1. Tokenization Strategy
**Choice**: External tokenization service
- **Security**: Sensitive data never stored
- **Compliance**: PCI DSS requirements
- **Flexibility**: Multiple token providers
- **Trade-off**: External dependency

### 2. Payment Method Storage
**Choice**: Encrypted metadata storage
- **Security**: Encrypted sensitive data
- **Performance**: Fast retrieval
- **Compliance**: PCI DSS compliant
- **Trade-off**: Encryption overhead

### 3. Fraud Detection
**Choice**: Real-time + ML-based
- **Real-time**: Immediate risk assessment
- **ML Models**: Pattern recognition
- **Rule Engine**: Custom business rules
- **Trade-off**: Complexity vs Accuracy

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Payment Methods**: 50M × 500 bytes = 25GB
- **Card Details**: 30M × 200 bytes = 6GB
- **UPI Details**: 15M × 150 bytes = 2.25GB
- **Wallet Details**: 5M × 300 bytes = 1.5GB
- **Total**: ~35GB

### Throughput Requirements
- **Operations per second**: 10K
- **Peak multiplier**: 5x = 50K OPS
- **Required workers**: 50K × 0.05s = 2.5K workers
- **With redundancy**: 7.5K workers

### Network Requirements
- **Request size**: 1KB
- **Response size**: 500 bytes
- **Peak bandwidth**: 50K × 1.5KB = 75MB/s

## Trade-offs

### 1. Security vs Performance
**Security First** (Chosen):
- ✅ PCI DSS compliance
- ✅ Data protection
- ❌ Higher latency

### 2. Centralized vs Distributed
**Hybrid Approach** (Chosen):
- ✅ Centralized management
- ✅ Distributed processing
- ❌ Increased complexity

### 3. Real-time vs Batch
**Real-time** (Chosen):
- ✅ Immediate response
- ✅ Better UX
- ❌ Higher resource usage

## Scalability Strategies

### 1. Horizontal Scaling
- **Microservices**: Independent scaling
- **Database**: Read replicas, sharding
- **Cache**: Redis cluster
- **Load Balancing**: Multiple regions

### 2. Caching Strategy
- **L1**: Application cache (30 seconds)
- **L2**: Redis cache (5 minutes)
- **L3**: CDN for static content
- **Invalidation**: Event-driven

### 3. Database Optimization
- **Sharding**: By customer_id
- **Indexing**: Optimized queries
- **Partitioning**: Time-based
- **Archiving**: Old payment methods

## Security Considerations

### 1. Data Protection
- **Encryption**: AES-256 for sensitive data
- **Tokenization**: Replace sensitive data
- **PCI DSS**: Compliance requirements
- **Key Management**: HSM-based

### 2. Access Control
- **Authentication**: Multi-factor auth
- **Authorization**: Role-based access
- **API Security**: Rate limiting
- **Audit Logging**: Complete trails

### 3. Fraud Prevention
- **ML Models**: Risk scoring
- **Device Tracking**: Fingerprinting
- **Behavioral Analysis**: Pattern detection
- **Real-time Monitoring**: Anomaly detection

## Interview Questions & Answers

### Q: How do you handle payment method tokenization?
**A**: 
1. **External Service**: Use PCI-compliant tokenization
2. **Token Storage**: Store tokens, not sensitive data
3. **Token Lifecycle**: Manage creation, usage, deletion
4. **Encryption**: Encrypt tokens in transit and at rest
5. **Audit Trail**: Log all token operations

### Q: How do you support multiple payment types?
**A**:
1. **Strategy Pattern**: Different handlers for each type
2. **Factory Pattern**: Create appropriate handlers
3. **Common Interface**: Unified API for all types
4. **Plugin Architecture**: Easy addition of new types
5. **Configuration**: Type-specific settings

### Q: How do you ensure payment method security?
**A**:
1. **Tokenization**: Never store sensitive data
2. **Encryption**: Encrypt all data at rest
3. **Access Control**: Strict authentication
4. **Audit Logging**: Complete operation trails
5. **Fraud Detection**: Real-time risk assessment

## Cost Estimation
- **Compute**: $2,000/month (microservices)
- **Database**: $1,500/month (PostgreSQL + Redis)
- **Storage**: $500/month (encrypted data)
- **Tokenization**: $1,000/month (external service)
- **Security**: $800/month (compliance tools)
- **Total**: ~$5,800/month
