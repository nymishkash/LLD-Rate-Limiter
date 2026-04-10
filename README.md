# LLD-Rate-Limiter

Pluggable rate limiting system for external resource usage.

## Build & Run

```bash
cd src
javac com/example/ratelimiter/*.java
java com.example.ratelimiter.App
```

## Design

### Class Diagram

```
<<interface>>
RateLimiter
+ allowRequest(key: String): boolean
        ^
        |
   +-----------+-------------------+
   |                               |
FixedWindowCounter      SlidingWindowCounter

RateLimitConfig
- maxRequests: int
- windowSizeMillis: long

ExternalResourceService
- rateLimiter: RateLimiter
+ handleRequest(clientKey, needsExternalCall): String
```

### Key Design Decisions

1. **RateLimiter interface** — single method `allowRequest(String key)`. Internal services call this before making external calls. New algorithms (Token Bucket, Leaky Bucket, Sliding Log) can be added by implementing this interface without touching business logic.

2. **Key-based limiting** — the `key` parameter lets callers scope rate limiting per customer, tenant, API key, or external provider. The rate limiter is agnostic to what the key represents.

3. **Rate limiting at external call boundary** — `ExternalResourceService.handleRequest()` only consults the rate limiter when `needsExternalCall` is true. Requests that don't need external calls skip rate limiting entirely.

4. **Thread safety** — `FixedWindowCounter` uses `ConcurrentHashMap.compute()` for atomic updates. `SlidingWindowCounter` uses `synchronized` for the weighted calculation across two windows.

### Algorithm Trade-offs

| | Fixed Window Counter | Sliding Window Counter |
|---|---|---|
| **Accuracy** | Can allow up to 2x limit at window boundaries (burst at end of one window + start of next) | Smooths out boundary bursts using weighted average of current + previous window |
| **Memory** | One counter per key per window | Two counters per key (current + previous window) |
| **Complexity** | Simple — single counter reset per window | Slightly more complex — weighted calculation |
| **Use case** | Acceptable when occasional boundary bursts are OK | Better when consistent rate enforcement matters (e.g., paid external APIs) |
