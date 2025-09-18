# Trending Topics / Feed Service

## Problem Statement
Design a real-time trending topics and personalized feed service that can process millions of posts, calculate trending scores, and deliver personalized content to users with low latency.

## Requirements
- **Scale**: 100M+ posts, 10M+ users
- **Latency**: < 200ms for feed generation
- **Throughput**: 1M+ posts/day, 100K+ feed requests/day
- **Features**: Trending algorithms, personalization, real-time updates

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
                    │   Feed Service          │
                    │  ┌─────────────────┐   │
                    │  │  Trending       │   │
                    │  │  Algorithm      │   │
                    │  │  Personalization│   │
                    │  │  Caching        │   │
                    │  └─────────────────┘   │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Data Pipeline         │
                    │   (Kafka + Spark)       │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Data Storage          │
                    │  ┌─────┐ ┌─────┐ ┌─────┐│
                    │  │PostgreSQL│ │Redis│ │ES││
                    │  │(Metadata)│ │(Cache)│ │(Search)││
                    │  └─────┘ └─────┘ └─────┘│
                    └─────────────────────────┘
```

## Core Components

### 1. Feed Service
- **Trending Algorithm**: Calculate trending scores
- **Personalization**: User-specific content ranking
- **Caching**: Cache popular feeds
- **Real-time Updates**: Push new content

### 2. Data Pipeline
- **Event Processing**: Real-time post processing
- **Score Calculation**: Trending score computation
- **Aggregation**: User behavior aggregation
- **Data Validation**: Ensure data quality

### 3. Content Storage
- **Post Metadata**: PostgreSQL
- **Content Cache**: Redis
- **Search Index**: Elasticsearch
- **Media Storage**: S3/CDN

## Database Design

### Posts Table
```sql
posts (
    id, user_id, content, media_urls,
    created_at, updated_at, is_deleted
)
```

### User Interactions Table
```sql
user_interactions (
    user_id, post_id, interaction_type,
    created_at, metadata
)
```

### Trending Scores Table
```sql
trending_scores (
    post_id, score, category, 
    calculated_at, time_window
)
```

### User Feeds Table
```sql
user_feeds (
    user_id, post_id, score, 
    calculated_at, expires_at
)
```

## Key Design Decisions

### 1. Trending Algorithm
**Choice**: Time-weighted scoring with engagement metrics
- **Formula**: Score = (Likes × 1 + Comments × 2 + Shares × 3) / Time_decay
- **Time Decay**: Exponential decay over time
- **Categories**: Separate trending by topic

### 2. Personalization Strategy
**Choice**: Collaborative Filtering + Content-based
- **User Similarity**: Find similar users
- **Content Features**: Analyze post content
- **Hybrid Approach**: Combine both methods
- **Real-time Updates**: Update preferences continuously

### 3. Caching Strategy
**Choice**: Multi-level caching
- **L1**: Application cache (1 minute)
- **L2**: Redis cache (1 hour)
- **L3**: CDN for static content
- **Invalidation**: Event-driven cache invalidation

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Posts**: 100M × 2KB = 200GB
- **Interactions**: 1B × 100 bytes = 100GB
- **Trending Scores**: 10M × 50 bytes = 500MB
- **User Feeds**: 10M users × 100 posts × 100 bytes = 100GB
- **Total**: ~400GB

### Throughput Requirements
- **Posts per day**: 1M
- **Feed requests per day**: 100K
- **Peak requests per second**: 1000
- **Average feed size**: 50 posts
- **Required workers**: 100 (for processing)

### Network Requirements
- **Feed request**: 1KB
- **Feed response**: 50 posts × 2KB = 100KB
- **Peak bandwidth**: 1000 × 101KB = 101MB/s

## Trade-offs

### 1. Real-time vs Batch Processing
**Hybrid Approach** (Chosen):
- ✅ Real-time for trending
- ✅ Batch for personalization
- ❌ Increased complexity

### 2. Consistency vs Performance
**Eventual Consistency** (Chosen):
- ✅ Better performance
- ✅ Higher availability
- ❌ Temporary inconsistencies

### 3. Caching Strategy
**Multi-level Caching** (Chosen):
- ✅ Reduced latency
- ✅ Better scalability
- ❌ Cache invalidation complexity

## Scalability Strategies

### 1. Horizontal Scaling
- **Feed Service**: Multiple instances
- **Data Processing**: Auto-scaling workers
- **Database**: Read replicas

### 2. Sharding Strategy
- **By User ID**: User-specific data
- **By Post ID**: Post-specific data
- **By Time**: Time-based partitioning

### 3. Caching Strategy
- **Popular Feeds**: Cache trending content
- **User Feeds**: Cache personalized feeds
- **Static Content**: CDN distribution

## Interview Questions & Answers

### Q: How do you calculate trending scores?
**A**: 
1. **Engagement Metrics**: Likes, comments, shares
2. **Time Decay**: Recent posts weighted higher
3. **Velocity**: Rate of engagement increase
4. **Categories**: Separate trending by topic
5. **Normalization**: Scale scores to 0-100

### Q: How do you handle personalization at scale?
**A**:
1. **User Profiling**: Build user interest profiles
2. **Content Analysis**: Analyze post content and topics
3. **Collaborative Filtering**: Find similar users
4. **Real-time Updates**: Update preferences continuously
5. **A/B Testing**: Test different algorithms

### Q: How do you ensure feed freshness?
**A**:
1. **Real-time Processing**: Process new posts immediately
2. **Cache Invalidation**: Invalidate stale cache entries
3. **Push Notifications**: Notify users of new content
4. **Refresh Strategy**: Periodic feed refresh
5. **Monitoring**: Track feed freshness metrics

## Cost Estimation
- **Database**: $400/month (PostgreSQL + Redis)
- **Search**: $200/month (Elasticsearch)
- **Compute**: $600/month (processing)
- **Storage**: $300/month (content + CDN)
- **Total**: ~$1,500/month
