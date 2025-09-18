# Job Scheduler System

## Problem Statement
Design a distributed job scheduler that can handle millions of jobs with different priorities, dependencies, and scheduling patterns while ensuring reliability and fault tolerance.

## Requirements
- **Scale**: 10M+ jobs, 100K+ jobs/day
- **Latency**: < 1 second for job execution
- **Reliability**: 99.9% job success rate
- **Features**: Cron expressions, job dependencies, retries, monitoring

## High-Level Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web UI        │    │   API Gateway   │    │   Monitoring    │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                       │
          └──────────────────────┼───────────────────────┘
                                 │
                                 ▼
                    ┌─────────────────────────┐
                    │   Scheduler Service     │
                    │  ┌─────────────────┐   │
                    │  │  Cron Parser    │   │
                    │  │  Job Queue      │   │
                    │  │  Dependency     │   │
                    │  │  Manager        │   │
                    │  └─────────────────┘   │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Message Queue         │
                    │   (Kafka/RabbitMQ)      │
                    └─────────┬───────────────┘
                              │
                              ▼
                    ┌─────────────────────────┐
                    │   Worker Nodes          │
                    │  ┌─────┐ ┌─────┐ ┌─────┐│
                    │  │Worker│ │Worker│ │Worker││
                    │  │  1  │ │  2  │ │  N  ││
                    │  └─────┘ └─────┘ └─────┘│
                    └─────────────────────────┘
```

## Core Components

### 1. Scheduler Service
- **Cron Parser**: Parse cron expressions
- **Job Queue**: Priority-based job queue
- **Dependency Manager**: Handle job dependencies
- **Retry Logic**: Exponential backoff

### 2. Worker Nodes
- **Job Execution**: Run actual jobs
- **Health Checks**: Monitor worker status
- **Resource Management**: CPU/memory limits
- **Result Reporting**: Send execution results

### 3. Database
- **Jobs Table**: Store job definitions
- **Executions Table**: Track job runs
- **Dependencies Table**: Job dependency graph

## Database Design

### Jobs Table
```sql
jobs (
    id, name, description, cron_expression,
    priority, max_retries, timeout_seconds,
    is_active, created_at, updated_at
)
```

### Job Executions Table
```sql
job_executions (
    id, job_id, status, started_at, 
    completed_at, error_message, retry_count
)
```

### Dependencies Table
```sql
job_dependencies (
    id, job_id, depends_on_job_id, 
    condition, created_at
)
```

## Key Design Decisions

### 1. Scheduling Algorithm
**Choice**: Priority Queue + Cron Parser
- **Priority Queue**: Handle job priorities
- **Cron Parser**: Parse scheduling expressions
- **Trade-off**: Complexity vs Flexibility

### 2. Job Distribution
**Choice**: Message Queue + Worker Pool
- **Message Queue**: Decouple scheduler from workers
- **Worker Pool**: Scale workers independently
- **Trade-off**: Latency vs Scalability

### 3. Fault Tolerance
**Choice**: Retry + Dead Letter Queue
- **Retry Logic**: Exponential backoff
- **Dead Letter Queue**: Store failed jobs
- **Health Checks**: Monitor worker status

## Back-of-the-Envelope Calculations

### Storage Requirements
- **Jobs**: 100K × 1KB = 100MB
- **Executions**: 10M × 500 bytes = 5GB
- **Dependencies**: 50K × 100 bytes = 5MB
- **Total**: ~5.1GB

### Throughput Requirements
- **Jobs per day**: 100K
- **Peak jobs per second**: 10
- **Average job duration**: 30 seconds
- **Required workers**: 10 × 30 = 300 workers

### Network Requirements
- **Job size**: 1KB
- **Result size**: 500 bytes
- **Peak bandwidth**: 10 × 1.5KB = 15KB/s

## Trade-offs

### 1. Centralized vs Distributed
**Distributed** (Chosen):
- ✅ Better scalability
- ✅ Fault tolerance
- ❌ Increased complexity

### 2. Push vs Pull Model
**Push Model** (Chosen):
- ✅ Lower latency
- ✅ Better resource utilization
- ❌ More complex coordination

### 3. Database vs Message Queue
**Hybrid** (Chosen):
- ✅ Database for persistence
- ✅ Message queue for distribution
- ❌ Data consistency challenges

## Scalability Strategies

### 1. Horizontal Scaling
- **Workers**: Auto-scale based on queue depth
- **Schedulers**: Multiple scheduler instances
- **Database**: Read replicas

### 2. Partitioning
- **By Job Type**: Different queues for different job types
- **By Priority**: Separate queues for different priorities
- **By Tenant**: Multi-tenant isolation

### 3. Caching
- **Job Definitions**: Cache frequently accessed jobs
- **Dependencies**: Cache dependency graphs
- **Results**: Cache job results

## Interview Questions & Answers

### Q: How do you handle job dependencies?
**A**: 
1. **DAG Representation**: Use directed acyclic graph
2. **Topological Sort**: Determine execution order
3. **Event-driven**: Trigger dependent jobs on completion
4. **Cycle Detection**: Prevent circular dependencies
5. **Timeout Handling**: Handle stuck dependencies

### Q: How do you ensure job execution reliability?
**A**:
1. **Idempotency**: Jobs should be idempotent
2. **Retry Logic**: Exponential backoff with max retries
3. **Dead Letter Queue**: Store permanently failed jobs
4. **Health Checks**: Monitor worker status
5. **Checkpointing**: Save progress for long-running jobs

### Q: How do you handle high-priority jobs?
**A**:
1. **Priority Queues**: Separate queues by priority
2. **Preemption**: Pause low-priority jobs
3. **Resource Allocation**: Dedicate resources to high-priority
4. **Monitoring**: Alert on high-priority job failures
5. **Escalation**: Escalate to on-call for critical jobs

## Cost Estimation
- **Database**: $200/month (PostgreSQL)
- **Message Queue**: $150/month (Kafka)
- **Compute**: $500/month (workers)
- **Monitoring**: $100/month (tools)
- **Total**: ~$950/month
