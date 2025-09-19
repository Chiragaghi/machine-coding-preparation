# Payment Security Design

## Problem Statement
Design a comprehensive payment security system that protects against fraud, ensures PCI DSS compliance, implements end-to-end encryption, and provides real-time threat detection while maintaining high performance and availability.

## Requirements
- **Scale**: 10M+ transactions/day, 100K+ TPS
- **Latency**: < 50ms for security checks
- **Availability**: 99.99% uptime
- **Security**: PCI DSS Level 1 compliance
- **Features**: Fraud detection, encryption, tokenization, audit logging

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
│                    Security Gateway                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   WAF       │  │   Rate      │  │   SSL       │            │
│  │ (Web App    │  │  Limiting   │  │ Termination │            │
│  │  Firewall)  │  │             │  │             │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Payment Security Service                     │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Fraud     │  │ Encryption  │  │ Tokenization│            │
│  │ Detection   │  │   Service   │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Key       │  │   Audit     │  │   Threat    │            │
│  │ Management  │  │   Logging   │  │ Intelligence│            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Data Layer                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ PostgreSQL  │  │    Redis    │  │   HSM       │            │
│  │ (Audit Logs)│  │   (Cache)   │  │ (Keys)      │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Security Services                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Threat    │  │   Fraud     │  │   Compliance│            │
│  │ Intelligence│  │  Detection  │  │   Services  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. Fraud Detection Engine
- **Purpose**: Real-time fraud prevention
- **Features**:
  - ML-based risk scoring
  - Rule-based filtering
  - Behavioral analysis
  - Device fingerprinting

### 2. Encryption Service
- **Purpose**: End-to-end data protection
- **Features**:
  - AES-256 encryption
  - Key rotation
  - Secure key storage
  - Performance optimization

### 3. Tokenization Service
- **Purpose**: Replace sensitive data with tokens
- **Features**:
  - PCI-compliant tokenization
  - Token lifecycle management
  - Secure token storage
  - Audit trail

### 4. Key Management
- **Purpose**: Secure key lifecycle management
- **Features**:
  - HSM-based key storage
  - Key rotation policies
  - Access control
  - Audit logging

## Database Design

### Security Events Table
```sql
security_events (
    id, event_type, severity, user_id, ip_address,
    device_id, risk_score, created_at, metadata
)
```

### Audit Logs Table
```sql
audit_logs (
    id, user_id, action, resource, ip_address,
    user_agent, created_at, result
)
```

### Encryption Keys Table
```sql
encryption_keys (
    id, key_id, key_type, status, created_at,
    expires_at, metadata
)
```

### Fraud Rules Table
```sql
fraud_rules (
    id, rule_name, rule_type, conditions,
    action, is_active, created_at
)
```

## Key Design Decisions

### 1. Fraud Detection Strategy
**Choice**: ML + Rule-based hybrid approach
- **ML Models**: Pattern recognition
- **Rule Engine**: Custom business rules
- **Real-time**: Immediate risk assessment
- **Trade-off**: Accuracy vs Performance

### 2. Encryption Strategy
**Choice**: AES-256 with key rotation
- **AES-256**: Industry standard
- **Key Rotation**: Regular key updates
- **HSM Storage**: Hardware security
- **Trade-off**: Security vs Performance

### 3. Tokenization Strategy
**Choice**: External PCI-compliant service
- **Security**: Sensitive data never stored
- **Compliance**: PCI DSS requirements
- **Flexibility**: Multiple token providers
- **Trade-off**: External dependency

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Security Events**: 10M × 500 bytes = 5GB/day
- **Audit Logs**: 50M × 1KB = 50GB/day
- **Encryption Keys**: 1K × 1KB = 1MB
- **Fraud Rules**: 10K × 2KB = 20MB
- **Total**: ~55GB/day, 1.65TB/month

### Throughput Requirements
- **Security Checks per second**: 100K
- **Peak multiplier**: 10x = 1M checks/sec
- **Required workers**: 1M × 0.05s = 50K workers
- **With redundancy**: 150K workers

### Network Requirements
- **Request size**: 1KB
- **Response size**: 500 bytes
- **Peak bandwidth**: 1M × 1.5KB = 1.5GB/s

## Trade-offs

### 1. Security vs Performance
**Security First** (Chosen):
- ✅ Maximum security
- ✅ Compliance requirements
- ❌ Higher latency

### 2. Real-time vs Batch
**Real-time** (Chosen):
- ✅ Immediate threat detection
- ✅ Better user experience
- ❌ Higher resource usage

### 3. Centralized vs Distributed
**Hybrid Approach** (Chosen):
- ✅ Centralized policy management
- ✅ Distributed processing
- ❌ Increased complexity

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
- **Sharding**: By user_id
- **Indexing**: Optimized queries
- **Partitioning**: Time-based
- **Archiving**: Old logs

## Security Considerations

### 1. Data Protection
- **Encryption**: AES-256 for all sensitive data
- **Tokenization**: Replace sensitive data
- **PCI DSS**: Compliance requirements
- **Key Management**: HSM-based

### 2. Access Control
- **Authentication**: Multi-factor auth
- **Authorization**: Role-based access
- **API Security**: Rate limiting
- **Audit Logging**: Complete trails

### 3. Threat Detection
- **ML Models**: Risk scoring
- **Rule Engine**: Custom rules
- **Device Tracking**: Fingerprinting
- **Behavioral Analysis**: Pattern detection

## Interview Questions & Answers

### Q: How do you ensure PCI DSS compliance?
**A**: 
1. **Data Encryption**: AES-256 for sensitive data
2. **Tokenization**: Replace sensitive data with tokens
3. **Access Control**: Strict authentication and authorization
4. **Audit Logging**: Complete transaction trails
5. **Regular Audits**: Third-party compliance checks

### Q: How do you detect payment fraud?
**A**:
1. **ML Models**: Real-time risk scoring
2. **Rule Engine**: Custom business rules
3. **Device Tracking**: Fingerprinting and behavior analysis
4. **Velocity Checks**: Transaction frequency monitoring
5. **External Data**: Threat intelligence feeds

### Q: How do you handle security breaches?
**A**:
1. **Incident Response**: Automated alerting and containment
2. **Forensic Analysis**: Complete audit trail analysis
3. **Data Protection**: Immediate encryption and tokenization
4. **Communication**: Stakeholder notification
5. **Recovery**: System restoration and monitoring

## Cost Estimation
- **Compute**: $3,000/month (microservices)
- **Database**: $1,500/month (PostgreSQL + Redis)
- **Storage**: $800/month (audit logs)
- **HSM**: $2,000/month (key management)
- **Security Tools**: $2,500/month (fraud detection)
- **Total**: ~$9,800/month
