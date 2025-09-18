# Expense Split Service

## Problem Statement
Design a scalable expense splitting service that can handle group expenses, complex splitting logic, and payment settlements while maintaining data consistency and providing real-time updates.

## Requirements
- **Scale**: 1M+ groups, 10M+ users
- **Latency**: < 100ms for expense operations
- **Throughput**: 100K+ expenses/day
- **Features**: Multiple split types, payment tracking, group management

## High-Level Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Mobile App    │    │    Web App      │    │   Admin Panel   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                       │
          └──────────────────────┼───────────────────────┘
                                 │
                                 ▼
                    ┌─────────────────────────┐
                    │   Expense Service       │
                    │  ┌─────────────────┐   │
                    │  │  Split Engine   │   │
                    │  │  Payment        │   │
                    │  │  Tracking       │   │
                    │  │  Notifications  │   │
                    │  └─────────────────┘   │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Message Queue         │
                    │   (Kafka)               │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Data Storage          │
                    │  ┌─────┐ ┌─────┐ ┌─────┐│
                    │  │PostgreSQL│ │Redis│ │S3││
                    │  │(Primary) │ │(Cache)│ │(Receipts)││
                    │  └─────┘ └─────┘ └─────┘│
                    └─────────────────────────┘
```

## Core Components

### 1. Expense Service
- **Split Engine**: Handle different split types
- **Payment Tracking**: Track who paid what
- **Settlement**: Calculate who owes whom
- **Notifications**: Real-time updates

### 2. Split Engine
- **Equal Split**: Divide equally among members
- **Percentage Split**: Custom percentages
- **Exact Amount**: Specific amounts per person
- **Item-wise Split**: Split by individual items

### 3. Payment Service
- **Payment Methods**: Credit card, UPI, wallet
- **Payment Tracking**: Track payment status
- **Refunds**: Handle refunds and adjustments
- **Settlement**: Automated settlements

## Database Design

### Groups Table
```sql
groups (
    id, name, description, created_by,
    created_at, updated_at, is_active
)
```

### Group Members Table
```sql
group_members (
    id, group_id, user_id, role,
    joined_at, is_active
)
```

### Expenses Table
```sql
expenses (
    id, group_id, paid_by, amount,
    description, category, created_at,
    updated_at, is_settled
)
```

### Expense Splits Table
```sql
expense_splits (
    id, expense_id, user_id, amount,
    split_type, created_at
)
```

### Settlements Table
```sql
settlements (
    id, group_id, payer_id, payee_id,
    amount, status, created_at,
    settled_at
)
```

## Key Design Decisions

### 1. Split Algorithm
**Choice**: Flexible split engine with multiple types
- **Equal Split**: Simple division
- **Percentage Split**: Custom percentages
- **Exact Amount**: Specific amounts
- **Item-wise**: Individual item costs

### 2. Settlement Strategy
**Choice**: Automated settlement with manual override
- **Algorithm**: Minimize number of transactions
- **Automation**: Auto-settle when possible
- **Manual**: Allow manual adjustments
- **Notifications**: Real-time updates

### 3. Data Consistency
**Choice**: ACID transactions with eventual consistency
- **Expenses**: Strong consistency
- **Settlements**: Eventual consistency
- **Notifications**: Best effort
- **Trade-off**: Performance vs Consistency

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Groups**: 1M × 1KB = 1GB
- **Expenses**: 10M × 500 bytes = 5GB
- **Splits**: 50M × 100 bytes = 5GB
- **Settlements**: 5M × 200 bytes = 1GB
- **Total**: ~12GB

### Throughput Requirements
- **Expenses per day**: 100K
- **Peak expenses per second**: 10
- **Average expense size**: 5 splits
- **Required workers**: 50 (for processing)

### Network Requirements
- **Expense request**: 1KB
- **Expense response**: 2KB
- **Peak bandwidth**: 10 × 3KB = 30KB/s

## Trade-offs

### 1. Split Complexity
**Flexible Engine** (Chosen):
- ✅ Supports all split types
- ✅ Easy to extend
- ❌ Increased complexity

### 2. Settlement Algorithm
**Minimize Transactions** (Chosen):
- ✅ Fewer transactions
- ✅ Better user experience
- ❌ Complex algorithm

### 3. Real-time Updates
**Event-driven** (Chosen):
- ✅ Real-time notifications
- ✅ Better user experience
- ❌ Increased complexity

## Scalability Strategies

### 1. Horizontal Scaling
- **Expense Service**: Multiple instances
- **Database**: Read replicas
- **Message Queue**: Partitioned topics

### 2. Sharding Strategy
- **By Group ID**: Group-specific data
- **By User ID**: User-specific data
- **By Time**: Time-based partitioning

### 3. Caching Strategy
- **Group Data**: Cache group information
- **User Balances**: Cache user balances
- **Settlements**: Cache settlement calculations

## Interview Questions & Answers

### Q: How do you handle complex split scenarios?
**A**: 
1. **Split Engine**: Flexible engine supporting multiple types
2. **Validation**: Validate split amounts equal total
3. **Edge Cases**: Handle rounding errors and remainders
4. **User Interface**: Clear split configuration
5. **Testing**: Comprehensive test coverage

### Q: How do you ensure data consistency?
**A**:
1. **ACID Transactions**: Use database transactions
2. **Validation**: Validate all split amounts
3. **Rollback**: Rollback on validation failures
4. **Audit Trail**: Log all changes
5. **Reconciliation**: Regular balance reconciliation

### Q: How do you handle payment settlements?
**A**:
1. **Settlement Algorithm**: Minimize number of transactions
2. **Automation**: Auto-settle when possible
3. **Manual Override**: Allow manual adjustments
4. **Notifications**: Notify users of settlements
5. **Tracking**: Track payment status

## Cost Estimation
- **Database**: $300/month (PostgreSQL + Redis)
- **Compute**: $400/month (services)
- **Storage**: $100/month (receipts)
- **Payment Processing**: $500/month (2% of transactions)
- **Total**: ~$1,300/month
