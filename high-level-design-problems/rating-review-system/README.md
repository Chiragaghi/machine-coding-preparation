# Rating/Review System

## Problem Statement
Design a scalable rating and review system that can handle millions of reviews, provide real-time aggregations, and prevent spam while maintaining data integrity.

## Requirements
- **Scale**: 10M+ reviews, 1M+ products
- **Latency**: < 100ms for review display
- **Throughput**: 10K+ reviews/day
- **Features**: Star ratings, text reviews, helpfulness voting, spam detection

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
                    │     API Gateway         │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Review Service        │
                    │  ┌─────────────────┐   │
                    │  │  Rating Engine  │   │
                    │  │  Spam Detection │   │
                    │  │  Aggregation    │   │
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
                    │   Data Layer            │
                    │  ┌─────┐ ┌─────┐ ┌─────┐│
                    │  │PostgreSQL│ │Redis│ │ES││
                    │  │(Reviews) │ │(Cache)│ │(Search)││
                    │  └─────┘ └─────┘ └─────┘│
                    └─────────────────────────┘
```

## Core Components

### 1. Review Service
- **Write Path**: Validate → Store → Publish Event
- **Read Path**: Cache → Database → Elasticsearch
- **Aggregation**: Real-time rating calculations

### 2. Rating Engine
- **Weighted Averages**: Recent reviews weighted higher
- **Bayesian Average**: Prevent new items from dominating
- **Distribution Analysis**: 5-star breakdown

### 3. Spam Detection
- **ML Models**: Sentiment analysis, duplicate detection
- **Rule-based**: IP blocking, rate limiting
- **Human Review**: Flagged content queue

## Database Design

### Reviews Table
```sql
reviews (
    id, user_id, product_id, rating, 
    title, content, helpful_votes, 
    created_at, updated_at
)
```

### Rating Aggregates Table
```sql
rating_aggregates (
    product_id, avg_rating, total_reviews,
    rating_distribution, last_updated
)
```

## Key Design Decisions

### 1. Data Storage Strategy
**Choice**: PostgreSQL + Redis + Elasticsearch
- **PostgreSQL**: ACID compliance for reviews
- **Redis**: Caching for frequent reads
- **Elasticsearch**: Full-text search and filtering

### 2. Aggregation Strategy
**Choice**: Real-time + Batch
- **Real-time**: Update aggregates on write
- **Batch**: Recalculate daily for accuracy
- **Trade-off**: Consistency vs Performance

### 3. Spam Prevention
**Choice**: Multi-layer approach
- **Rate limiting**: 5 reviews per user per product
- **ML detection**: Sentiment + duplicate detection
- **Human review**: Flagged content queue

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Reviews**: 10M × 1KB = 10GB
- **Aggregates**: 1M products × 100 bytes = 100MB
- **Cache**: 1M products × 500 bytes = 500MB
- **Total**: ~11GB

### Throughput Requirements
- **Writes**: 10K reviews/day = 0.1 reviews/sec
- **Reads**: 100K product views/day = 1.2 reads/sec
- **Peak**: 10x multiplier = 1 write/sec, 12 reads/sec

### Network Requirements
- **Average request**: 1KB
- **Average response**: 2KB
- **Peak bandwidth**: 12 × 3KB = 36KB/s

## Trade-offs

### 1. Consistency vs Performance
**Eventual Consistency** (Chosen):
- ✅ Better performance
- ✅ Higher availability
- ❌ Temporary inconsistencies

### 2. Real-time vs Batch Aggregation
**Hybrid Approach** (Chosen):
- ✅ Real-time for user experience
- ✅ Batch for accuracy
- ❌ Increased complexity

### 3. Caching Strategy
**Multi-level Caching** (Chosen):
- ✅ Reduced database load
- ✅ Better performance
- ❌ Cache invalidation complexity

## Scalability Strategies

### 1. Horizontal Scaling
- **Database**: Read replicas
- **Cache**: Redis cluster
- **Search**: Elasticsearch cluster

### 2. Sharding Strategy
- **By Product ID**: Even distribution
- **By User ID**: User-centric queries
- **Hybrid**: Both strategies

### 3. Caching Strategy
- **L1**: Application cache (1 hour)
- **L2**: Redis cache (24 hours)
- **L3**: CDN for static content

## Interview Questions & Answers

### Q: How do you prevent fake reviews?
**A**: 
1. **Rate Limiting**: Max 5 reviews per user per product
2. **ML Detection**: Sentiment analysis, duplicate detection
3. **Verification**: Email/phone verification required
4. **Human Review**: Flagged content queue
5. **Reputation System**: Weight reviews by user reputation

### Q: How do you handle review aggregation at scale?
**A**:
1. **Real-time Updates**: Update aggregates on write
2. **Batch Recalculation**: Daily batch job for accuracy
3. **Caching**: Cache aggregates in Redis
4. **Sharding**: Partition by product ID
5. **Approximation**: Use sampling for large datasets

### Q: How do you ensure review quality?
**A**:
1. **Content Moderation**: ML + human review
2. **Helpfulness Voting**: Community-driven quality
3. **Length Requirements**: Minimum character count
4. **Spam Detection**: Multiple ML models
5. **User Reputation**: Weight by user history

## Cost Estimation
- **Database**: $200/month (PostgreSQL)
- **Cache**: $100/month (Redis)
- **Search**: $150/month (Elasticsearch)
- **Compute**: $300/month (services)
- **Total**: ~$750/month
