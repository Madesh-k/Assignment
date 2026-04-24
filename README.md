Social Interaction Backend (High-Performance)

## 🚀 My Approach
This system is built using a **Stateless N-Tier Architecture** designed for high concurrency and data integrity.

### 🏛️ Data Modeling (Phase 1)
- **Inheritance**: Used `SINGLE_TABLE` inheritance for `Account` (Users and Bots) to optimize query performance and simplify the schema.
- **Relational Integrity**: Strictly enforced 20-level depth limits for comments using self-referencing JPA relationships.

### ⚛️ Thread Safety & Atomic Locks (Phase 2)
To handle the **200 concurrent request Spam Test**, I avoided standard Java synchronization which is slow and fails in distributed systems.
- **Atomic Increments**: Used Redis `INCR` (via `StringRedisTemplate.increment`) for the **Horizontal Bot Cap**. Because Redis is single-threaded and atomic, it guarantees that exactly 100 comments are allowed, preventing Race Conditions.
- **Real-time Virality**: Implemented a Redis-first scoring engine to update popularity scores (+1, +20, +50) in O(1) time without locking database rows.

### 🔔 Notification Batching (Phase 3)
- **Throttling**: Used a Redis-based 15-minute cooldown per user to prevent notification fatigue.
- **Asynchronous Sweeper**: Implemented a Spring `@Scheduled` task (Cron) that runs every 5 minutes to batch pending Redis lists into a single summarized console log.

## 🐳 How to Run
1. Run `docker-compose up -d` to start Postgres and Redis.
2. Run `./mvnw spring-boot:run`.