# A/B Testing / Experimentation System

## Problem Statement
Design a scalable A/B testing platform that can run thousands of experiments simultaneously, assign users to variants, and provide statistical significance analysis while maintaining data integrity.

## Requirements
- **Scale**: 10K+ experiments, 100M+ users
- **Latency**: < 50ms for variant assignment
- **Throughput**: 1M+ assignments/second
- **Features**: Multi-armed bandits, statistical analysis, experiment management

## High-Level Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web App       │    │   Mobile App    │    │   Admin Panel   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                       │
          └──────────────────────┼───────────────────────┘
                                 │
                                 ▼
                    ┌─────────────────────────┐
                    │   Experiment Service    │
                    │  ┌─────────────────┐   │
                    │  │  Variant        │   │
                    │  │  Assignment     │   │
                    │  │  Statistical    │   │
                    │  │  Analysis       │   │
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
                    │   Analytics Service     │
                    │  ┌─────────────────┐   │
                    │  │  Metrics        │   │
                    │  │  Calculation    │   │
                    │  │  Significance   │   │
                    │  │  Testing        │   │
                    │  └─────────────────┘   │
                    └─────────────────────────┘
```

## Core Components

### 1. Experiment Service
- **Variant Assignment**: Consistent user assignment
- **Experiment Management**: CRUD operations
- **Traffic Splitting**: Percentage-based routing
- **Configuration**: Feature flags and parameters

### 2. Data Pipeline
- **Event Collection**: User interactions and metrics
- **Data Processing**: Real-time and batch processing
- **Data Storage**: Time-series database
- **Data Validation**: Ensure data quality

### 3. Analytics Service
- **Metrics Calculation**: Conversion rates, engagement
- **Statistical Analysis**: Confidence intervals, p-values
- **Significance Testing**: A/B test results
- **Reporting**: Dashboards and alerts

## Database Design

### Experiments Table
```sql
experiments (
    id, name, description, status,
    start_date, end_date, traffic_percentage,
    created_at, updated_at
)
```

### Variants Table
```sql
variants (
    id, experiment_id, name, traffic_percentage,
    configuration, is_control, created_at
)
```

### Assignments Table
```sql
assignments (
    user_id, experiment_id, variant_id,
    assigned_at, expires_at
)
```

### Events Table
```sql
events (
    id, user_id, experiment_id, variant_id,
    event_type, event_data, timestamp
)
```

## Key Design Decisions

### 1. User Assignment Strategy
**Choice**: Consistent Hashing + User ID
- **Consistent Hashing**: Ensure stable assignments
- **User ID**: Deterministic assignment
- **Trade-off**: Consistency vs Randomization

### 2. Data Storage
**Choice**: PostgreSQL + Time-series DB
- **PostgreSQL**: Experiment metadata
- **Time-series DB**: Event data (InfluxDB)
- **Trade-off**: Query performance vs Storage cost

### 3. Statistical Analysis
**Choice**: Real-time + Batch Processing
- **Real-time**: Basic metrics
- **Batch**: Complex statistical analysis
- **Trade-off**: Latency vs Accuracy

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Experiments**: 10K × 1KB = 10MB
- **Assignments**: 100M × 100 bytes = 10GB
- **Events**: 1B × 500 bytes = 500GB
- **Total**: ~510GB

### Throughput Requirements
- **Assignments per second**: 1M
- **Events per second**: 10M
- **Peak traffic**: 10x multiplier
- **Required workers**: 100 (for processing)

### Network Requirements
- **Assignment request**: 100 bytes
- **Assignment response**: 200 bytes
- **Event data**: 500 bytes
- **Peak bandwidth**: 1M × 300 bytes = 300MB/s

## Trade-offs

### 1. Assignment Consistency
**Consistent Hashing** (Chosen):
- ✅ Stable assignments
- ✅ Easy to implement
- ❌ Potential bias

### 2. Data Processing
**Stream + Batch** (Chosen):
- ✅ Real-time insights
- ✅ Accurate analysis
- ❌ Increased complexity

### 3. Experiment Isolation
**Namespace Isolation** (Chosen):
- ✅ Prevent interference
- ✅ Easy management
- ❌ Resource overhead

## Scalability Strategies

### 1. Horizontal Scaling
- **Assignment Service**: Multiple instances
- **Data Processing**: Auto-scaling workers
- **Analytics**: Distributed computation

### 2. Caching Strategy
- **Experiment Config**: Cache in Redis
- **User Assignments**: Cache recent assignments
- **Metrics**: Cache calculated metrics

### 3. Data Partitioning
- **By User ID**: Even distribution
- **By Experiment ID**: Experiment isolation
- **By Time**: Time-based partitioning

## Interview Questions & Answers

### Q: How do you ensure statistical significance?
**A**: 
1. **Sample Size**: Calculate minimum sample size
2. **Randomization**: Random user assignment
3. **Control Groups**: Proper control group setup
4. **Statistical Tests**: Chi-square, t-tests
5. **Confidence Intervals**: 95% confidence level

### Q: How do you handle multiple experiments per user?
**A**:
1. **Namespace Isolation**: Separate experiment spaces
2. **Priority System**: Higher priority experiments win
3. **Exclusion Rules**: Prevent conflicting experiments
4. **Traffic Splitting**: Allocate traffic across experiments
5. **Monitoring**: Track experiment interactions

### Q: How do you prevent experiment bias?
**A**:
1. **Random Assignment**: True randomization
2. **Stratified Sampling**: Balance user segments
3. **Blind Testing**: Hide experiment details
4. **Control Groups**: Proper control setup
5. **Statistical Validation**: Validate results

## Cost Estimation
- **Database**: $300/month (PostgreSQL + InfluxDB)
- **Compute**: $400/month (processing)
- **Storage**: $200/month (event data)
- **Analytics**: $150/month (tools)
- **Total**: ~$1,050/month
