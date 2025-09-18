# Notification/Webhook Dispatcher System

## Problem Statement
Design a scalable notification and webhook dispatcher system that can handle millions of notifications per day, supporting multiple channels (email, SMS, push notifications, webhooks) with high reliability and low latency.

## Requirements

### Functional Requirements
- Send notifications via multiple channels (email, SMS, push, webhooks)
- Support different notification types (transactional, marketing, alerts)
- Retry failed notifications with exponential backoff
- Support notification templates and personalization
- Track delivery status and analytics
- Support webhook subscriptions and event publishing

### Non-Functional Requirements
- **Scalability**: Handle 10M+ notifications/day
- **Reliability**: 99.9% delivery success rate
- **Latency**: < 5 seconds for 95th percentile
- **Throughput**: 10K+ notifications/second
- **Availability**: 99.99% uptime

## High-Level Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Client Apps   │    │   Admin Panel    │    │  Third-party    │
│                 │    │                  │    │   Services      │
└─────────┬───────┘    └─────────┬────────┘    └─────────┬───────┘
          │                      │                       │
          │                      │                       │
          ▼                      ▼                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway / Load Balancer                 │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Notification Service                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Email     │  │    SMS      │  │    Push     │            │
│  │  Handler    │  │   Handler   │  │   Handler   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │  Webhook    │  │  Template   │  │  Analytics  │            │
│  │  Handler    │  │  Engine     │  │   Service   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Message Queue (Kafka)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Email     │  │    SMS      │  │    Push     │            │
│  │   Topic     │  │   Topic     │  │   Topic     │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Worker Services                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   Email     │  │    SMS      │  │    Push     │            │
│  │  Workers    │  │   Workers   │  │   Workers   │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Services                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │   SendGrid  │  │   Twilio    │  │   FCM/APNS  │            │
│  │   (Email)   │  │    (SMS)    │  │   (Push)    │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. API Gateway
- **Purpose**: Single entry point, authentication, rate limiting
- **Technology**: AWS API Gateway or Kong
- **Features**: Request validation, authentication, rate limiting

### 2. Notification Service
- **Purpose**: Core business logic, request processing
- **Responsibilities**:
  - Validate notification requests
  - Apply templates and personalization
  - Route to appropriate channels
  - Generate analytics events

### 3. Message Queue (Kafka)
- **Purpose**: Decouple producers from consumers, ensure reliability
- **Topics**:
  - `email-notifications`
  - `sms-notifications`
  - `push-notifications`
  - `webhook-events`
- **Partitioning**: By user_id for ordering

### 4. Worker Services
- **Purpose**: Process notifications asynchronously
- **Features**:
  - Retry logic with exponential backoff
  - Dead letter queues for failed messages
  - Circuit breakers for external services

### 5. Template Engine
- **Purpose**: Personalize notifications
- **Features**:
  - Variable substitution
  - Conditional logic
  - Multi-language support

### 6. Analytics Service
- **Purpose**: Track delivery metrics
- **Metrics**:
  - Delivery success rate
  - Click-through rates
  - Bounce rates
  - Response times

## Database Design

### Notifications Table
```sql
CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    channel VARCHAR(20) NOT NULL, -- email, sms, push, webhook
    template_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL, -- pending, sent, failed, delivered
    payload JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    sent_at TIMESTAMP,
    delivered_at TIMESTAMP,
    retry_count INTEGER DEFAULT 0,
    error_message TEXT
);
```

### Templates Table
```sql
CREATE TABLE templates (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(200),
    body TEXT NOT NULL,
    variables JSONB,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

### Webhook Subscriptions Table
```sql
CREATE TABLE webhook_subscriptions (
    id UUID PRIMARY KEY,
    client_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    webhook_url VARCHAR(500) NOT NULL,
    secret_key VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);
```

## API Design

### Send Notification
```http
POST /api/v1/notifications
Content-Type: application/json

{
    "user_id": "user123",
    "channel": "email",
    "template_id": "welcome_email",
    "variables": {
        "name": "John Doe",
        "verification_link": "https://app.com/verify?token=abc123"
    }
}
```

### Webhook Subscription
```http
POST /api/v1/webhooks/subscribe
Content-Type: application/json

{
    "client_id": "client123",
    "event_type": "user.registered",
    "webhook_url": "https://client.com/webhook",
    "secret_key": "secret123"
}
```

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Notifications per day**: 10M
- **Notification size**: ~1KB (including payload)
- **Daily storage**: 10M × 1KB = 10GB
- **Monthly storage**: 300GB
- **Yearly storage**: 3.6TB

### Throughput Requirements
- **Peak notifications/second**: 10K
- **Average processing time**: 100ms
- **Required workers**: 10K × 0.1s = 1K workers
- **With 3x redundancy**: 3K workers

### Database Load
- **Reads per second**: 50K (for status checks, analytics)
- **Writes per second**: 10K (new notifications)
- **Database connections**: 100 (per worker service)

## Trade-offs

### 1. Synchronous vs Asynchronous Processing
**Synchronous**:
- ✅ Lower latency
- ❌ Higher resource usage
- ❌ Less resilient to failures

**Asynchronous** (Chosen):
- ✅ Better resource utilization
- ✅ More resilient
- ✅ Better scalability
- ❌ Slightly higher latency

### 2. Database Choice
**PostgreSQL** (Chosen):
- ✅ ACID compliance
- ✅ JSON support
- ✅ Good performance
- ❌ Scaling complexity

**NoSQL** (Alternative):
- ✅ Better horizontal scaling
- ❌ Eventual consistency
- ❌ Complex queries

### 3. Message Queue Choice
**Kafka** (Chosen):
- ✅ High throughput
- ✅ Durability
- ✅ Ordering guarantees
- ❌ Complexity

**RabbitMQ** (Alternative):
- ✅ Simpler setup
- ✅ Better for complex routing
- ❌ Lower throughput

## Scalability Strategies

### 1. Horizontal Scaling
- **Workers**: Auto-scale based on queue depth
- **Database**: Read replicas for analytics
- **Cache**: Redis cluster for templates

### 2. Caching Strategy
- **Templates**: Redis cache (TTL: 1 hour)
- **User preferences**: Redis cache (TTL: 24 hours)
- **Rate limits**: Redis with sliding window

### 3. Circuit Breakers
- **External services**: Prevent cascade failures
- **Threshold**: 50% failure rate
- **Timeout**: 30 seconds

## Monitoring and Alerting

### Key Metrics
- **Delivery success rate**: > 99.9%
- **Average latency**: < 5 seconds
- **Queue depth**: < 1000 messages
- **Error rate**: < 0.1%

### Alerts
- High error rate (> 1%)
- Queue depth > 10K messages
- External service failures
- Database connection issues

## Security Considerations

### 1. Authentication
- **API Keys**: For service-to-service communication
- **JWT Tokens**: For user authentication
- **Rate Limiting**: Per API key and user

### 2. Data Protection
- **Encryption**: At rest and in transit
- **PII Handling**: Mask sensitive data in logs
- **GDPR Compliance**: Right to deletion

### 3. Webhook Security
- **HMAC Signatures**: Verify webhook authenticity
- **HTTPS Only**: Encrypt all communications
- **IP Whitelisting**: Restrict webhook sources

## Failure Scenarios and Recovery

### 1. External Service Failure
- **Circuit breaker**: Stop sending to failed service
- **Retry queue**: Store failed notifications
- **Fallback channels**: Use alternative providers

### 2. Database Failure
- **Read replicas**: Serve read requests
- **Queue persistence**: Store in Kafka
- **Graceful degradation**: Reduce functionality

### 3. High Load
- **Auto-scaling**: Add more workers
- **Rate limiting**: Throttle incoming requests
- **Priority queues**: Process critical notifications first

## Interview Questions and Answers

### Q: How would you handle a sudden spike in notifications?
**A**: 
1. **Auto-scaling**: Scale workers based on queue depth
2. **Rate limiting**: Throttle incoming requests
3. **Priority queues**: Process critical notifications first
4. **Caching**: Cache templates and user data
5. **Circuit breakers**: Prevent cascade failures

### Q: How do you ensure webhook delivery?
**A**:
1. **Retry logic**: Exponential backoff (1s, 2s, 4s, 8s...)
2. **Dead letter queue**: Store permanently failed webhooks
3. **Idempotency**: Use unique message IDs
4. **Monitoring**: Track delivery success rates
5. **Manual retry**: Admin interface for failed webhooks

### Q: How would you scale this to 100M notifications/day?
**A**:
1. **Database sharding**: Partition by user_id
2. **Kafka partitioning**: Increase partitions
3. **Microservices**: Split into smaller services
4. **CDN**: Cache static content
5. **Edge computing**: Process notifications closer to users

## Implementation Timeline

### Phase 1 (4 weeks)
- Basic notification service
- Email and SMS channels
- Simple retry logic
- Basic monitoring

### Phase 2 (4 weeks)
- Push notifications
- Template engine
- Webhook support
- Analytics dashboard

### Phase 3 (4 weeks)
- Advanced retry logic
- Circuit breakers
- Auto-scaling
- Performance optimization

### Phase 4 (4 weeks)
- Advanced analytics
- A/B testing
- Multi-language support
- Security hardening

## Cost Estimation

### Infrastructure (Monthly)
- **Database**: $500 (RDS PostgreSQL)
- **Message Queue**: $300 (Kafka cluster)
- **Workers**: $800 (EC2 instances)
- **Cache**: $200 (Redis)
- **Monitoring**: $100 (CloudWatch)
- **Total**: ~$1,900/month

### External Services (Monthly)
- **Email**: $200 (SendGrid)
- **SMS**: $300 (Twilio)
- **Push**: $100 (FCM/APNS)
- **Total**: ~$600/month

### Total Monthly Cost: ~$2,500
