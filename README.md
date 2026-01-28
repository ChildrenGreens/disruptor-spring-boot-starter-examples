# Disruptor Spring Boot Starter Examples

[中文文档](README_zh.md)

This project is a collection of examples for [disruptor-spring-boot-starter](https://github.com/ChildrenGreens/disruptor-spring-boot-starter), helping developers quickly understand and master various features and usage patterns.

## Project Structure

```
disruptor-spring-boot-starter-examples/
├── basic-example/              # Basic example
├── multi-ring-example/         # Multiple RingBuffer configuration
├── work-mode-example/          # Work mode example
├── batch-example/              # Batch processing example
├── exception-handler-example/  # Exception handling example
├── wait-strategy-example/      # Wait strategy example
├── observability-example/      # Observability example
└── graceful-shutdown-example/  # Graceful shutdown example
```

## Requirements

- JDK 17+
- Maven 3.6+
- Spring Boot 3.2+

## Quick Start

### 1. Clone the Project

```bash
git clone https://github.com/ChildrenGreens/disruptor-spring-boot-starter-examples.git
cd disruptor-spring-boot-starter-examples
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run Examples

Each example is an independent Spring Boot application that can be run separately:

```bash
# Run basic example
cd basic-example
mvn spring-boot:run
```

## Example Descriptions

### 1. basic-example - Basic Example (Port: 8081)

Demonstrates basic event publishing and subscribing functionality.

**Features:**
- Using `DisruptorTemplate` to publish events
- Using `@DisruptorSubscriber` to subscribe to events

**Test Endpoints:**
```bash
# Create order
curl -X POST "http://localhost:8081/orders?productName=iPhone&amount=9999"

# Batch create orders
curl -X POST "http://localhost:8081/orders/batch?count=10"
```

---

### 2. multi-ring-example - Multiple Ring Configuration (Port: 8082)

Demonstrates how to configure and use multiple RingBuffers, each with independent configurations.

**Features:**
- Configure multiple independent RingBuffers (order-ring, payment-ring, notification-ring)
- Different rings using different wait strategies and buffer sizes

**Test Endpoints:**
```bash
# Publish order event
curl -X POST "http://localhost:8082/multi-ring/order?amount=100"

# Publish payment event
curl -X POST "http://localhost:8082/multi-ring/payment?orderId=ORD-001&amount=100&method=WECHAT"

# Publish notification event
curl -X POST "http://localhost:8082/multi-ring/notification?userId=user1&type=EMAIL&title=Order%20Notice&content=Your%20order%20has%20shipped"

# Full business flow
curl -X POST "http://localhost:8082/multi-ring/full-process?productName=MacBook&amount=12999"
```

---

### 3. work-mode-example - Work Mode Example (Port: 8083)

Demonstrates the difference between two consumption modes:
- **MODE_HANDLER (Broadcast mode)**: Every subscriber receives all events
- **MODE_WORKER (Competing consumer mode)**: Multiple workers compete to consume, each event is processed by only one worker

**Test Endpoints:**
```bash
# Broadcast mode - all subscribers receive the event
curl -X POST "http://localhost:8083/work-mode/broadcast?taskName=TestTask"

# Competing consumer mode - only one worker processes
curl -X POST "http://localhost:8083/work-mode/worker?taskType=DATA_PROCESS"

# Batch publish (observe load balancing)
curl -X POST "http://localhost:8083/work-mode/worker/batch?count=10"
```

---

### 4. batch-example - Batch Processing Example (Port: 8084)

Demonstrates batch processing mode to improve performance through bulk processing.

**Features:**
- Using `batch = true` to enable batch processing
- Batch database writes, batch message sending
- Comparing single vs batch processing performance

**Test Endpoints:**
```bash
# Batch publish log events (batch processing)
curl -X POST "http://localhost:8084/batch/log/batch?count=100"

# Batch publish data records (grouped by table)
curl -X POST "http://localhost:8084/batch/data/batch?count=50"

# Single processing (for comparison)
curl -X POST "http://localhost:8084/batch/single/batch?count=100"
```

---

### 5. exception-handler-example - Exception Handling Example (Port: 8085)

Demonstrates different exception handling strategies.

**Strategy Descriptions:**
- `LOG_AND_CONTINUE`: Log and continue processing the next event
- `LOG_AND_HALT`: Log and stop processing
- `IGNORE`: Ignore exception and continue
- `CUSTOM`: Custom exception handler

**Test Endpoints:**
```bash
# Test LOG_AND_CONTINUE
curl -X POST "http://localhost:8085/exception/log-continue?shouldFail=true"

# Test LOG_AND_HALT
curl -X POST "http://localhost:8085/exception/log-halt?shouldFail=true"

# Test IGNORE
curl -X POST "http://localhost:8085/exception/ignore?shouldFail=true"

# Test custom handler
curl -X POST "http://localhost:8085/exception/custom?shouldFail=true"

# Batch test
curl -X POST "http://localhost:8085/exception/batch-test?ring=log-continue-ring&count=10&failCount=3"
```

---

### 6. wait-strategy-example - Wait Strategy Example (Port: 8086)

Demonstrates performance characteristics of different wait strategies.

**Strategy Comparison:**
| Strategy | CPU Usage | Latency | Use Case |
|----------|-----------|---------|----------|
| BLOCKING | Low | High | Limited CPU resources |
| YIELDING | Medium | Medium | High throughput |
| BUSY_SPIN | High | Lowest | Ultra-low latency |
| SLEEPING | Medium | Medium | General purpose |

**Test Endpoints:**
```bash
# Test individual strategy
curl -X POST "http://localhost:8086/wait-strategy/test/blocking?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/yielding?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/busyspin?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/sleeping?count=1000"

# Compare all strategies
curl -X POST "http://localhost:8086/wait-strategy/compare?count=10000"

# View statistics
curl "http://localhost:8086/wait-strategy/stats"
```

---

### 7. observability-example - Observability Example (Port: 8087)

Demonstrates monitoring and metrics functionality, integrated with Micrometer and Actuator.

**Available Metrics:**
- `disruptor.ringbuffer.remainingCapacity` - Remaining capacity
- `disruptor.ringbuffer.backlog` - Unconsumed event count
- `disruptor.publish.count` - Total published events
- `disruptor.custom.*` - Custom business metrics

**Test Endpoints:**
```bash
# Batch publish events
curl -X POST "http://localhost:8087/observability/publish/batch?count=100"

# Test backlog monitoring
curl -X POST "http://localhost:8087/observability/slow/publish?count=50"

# View Disruptor status
curl "http://localhost:8087/actuator/disruptor"

# View Prometheus metrics
curl "http://localhost:8087/actuator/prometheus"

# View metrics list
curl "http://localhost:8087/actuator/metrics"
```

---

### 8. graceful-shutdown-example - Graceful Shutdown Example (Port: 8088)

Demonstrates two shutdown strategies:
- **DRAIN**: Wait for all unprocessed events to complete before shutting down
- **HALT**: Stop immediately without waiting for unprocessed events

**Test Method:**
```bash
# 1. Publish events to DRAIN ring
curl -X POST "http://localhost:8088/shutdown/drain/publish?count=20"

# 2. Send SIGTERM signal
kill -15 <pid>

# Observe: DRAIN ring waits for all events, HALT ring stops immediately
```

**Test Endpoints:**
```bash
# Publish to DRAIN ring
curl -X POST "http://localhost:8088/shutdown/drain/publish?count=20"

# Publish to HALT ring
curl -X POST "http://localhost:8088/shutdown/halt/publish?count=20"

# Publish to both rings (for comparison)
curl -X POST "http://localhost:8088/shutdown/both/publish?count=20"

# View help
curl "http://localhost:8088/shutdown/help"
```

## Core Configuration Reference

```yaml
spring:
  disruptor:
    enabled: true
    rings:
      default:
        buffer-size: 1024          # Buffer size (power of 2)
        producer-type: MULTI       # SINGLE or MULTI
        wait-strategy: BLOCKING    # BLOCKING/YIELDING/BUSY_SPIN/SLEEPING
        exception-handler: LOG_AND_CONTINUE  # Exception handling strategy
    shutdown-strategy: DRAIN       # DRAIN or HALT
    shutdown-timeout: 30s          # Shutdown timeout
```

## Core Annotations

```java
@DisruptorSubscriber(
    ring = "default",           // Target RingBuffer name
    mode = Concurrency.MODE_HANDLER,  // MODE_HANDLER or MODE_WORKER
    order = 0,                  // Execution order
    batch = false,              // Enable batch processing
    exceptionPolicy = ExceptionPolicy.LOG_AND_CONTINUE  // Exception policy
)
public void onEvent(YourEvent event) {
    // Handle event
}
```

## License

[Apache License 2.0](LICENSE)

## Related Links

- [disruptor-spring-boot-starter](https://github.com/ChildrenGreens/disruptor-spring-boot-starter)
- [LMAX Disruptor](https://github.com/LMAX-Exchange/disruptor)
- [Spring Boot](https://spring.io/projects/spring-boot)
