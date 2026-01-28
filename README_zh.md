# Disruptor Spring Boot Starter Examples

[English](README.md)

本项目是 [disruptor-spring-boot-starter](https://github.com/ChildrenGreens/disruptor-spring-boot-starter) 的示例集合，帮助开发者快速了解和掌握该组件的各种功能和用法。

## 项目结构

```
disruptor-spring-boot-starter-examples/
├── basic-example/              # 基础示例
├── multi-ring-example/         # 多环配置示例
├── work-mode-example/          # 工作模式示例
├── batch-example/              # 批处理示例
├── exception-handler-example/  # 异常处理示例
├── wait-strategy-example/      # 等待策略示例
├── observability-example/      # 可观测性示例
└── graceful-shutdown-example/  # 优雅关闭示例
```

## 环境要求

- JDK 17+
- Maven 3.6+
- Spring Boot 3.2+

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/ChildrenGreens/disruptor-spring-boot-starter-examples.git
cd disruptor-spring-boot-starter-examples
```

### 2. 编译项目

```bash
mvn clean install
```

### 3. 运行示例

每个示例都是独立的 Spring Boot 应用，可以单独运行：

```bash
# 运行基础示例
cd basic-example
mvn spring-boot:run
```

## 示例说明

### 1. basic-example - 基础示例 (端口: 8081)

演示最基本的事件发布和订阅功能。

**功能点：**
- 使用 `DisruptorTemplate` 发布事件
- 使用 `@DisruptorSubscriber` 订阅事件

**测试接口：**
```bash
# 创建订单
curl -X POST "http://localhost:8081/orders?productName=iPhone&amount=9999"

# 批量创建订单
curl -X POST "http://localhost:8081/orders/batch?count=10"
```

---

### 2. multi-ring-example - 多环配置示例 (端口: 8082)

演示如何配置和使用多个 RingBuffer，每个环可以有独立的配置。

**功能点：**
- 配置多个独立的 RingBuffer（订单环、支付环、通知环）
- 不同环使用不同的等待策略和缓冲区大小

**测试接口：**
```bash
# 发布订单事件
curl -X POST "http://localhost:8082/multi-ring/order?amount=100"

# 发布支付事件
curl -X POST "http://localhost:8082/multi-ring/payment?orderId=ORD-001&amount=100&method=WECHAT"

# 发布通知事件
curl -X POST "http://localhost:8082/multi-ring/notification?userId=user1&type=EMAIL&title=订单通知&content=您的订单已发货"

# 完整业务流程
curl -X POST "http://localhost:8082/multi-ring/full-process?productName=MacBook&amount=12999"
```

---

### 3. work-mode-example - 工作模式示例 (端口: 8083)

演示两种消费模式的区别：
- **MODE_HANDLER（广播模式）**：每个订阅者都会收到所有事件
- **MODE_WORKER（竞争消费模式）**：多个工作者竞争消费，每个事件只被一个工作者处理

**测试接口：**
```bash
# 广播模式 - 所有订阅者都会收到事件
curl -X POST "http://localhost:8083/work-mode/broadcast?taskName=测试任务"

# 竞争消费模式 - 只有一个工作者处理
curl -X POST "http://localhost:8083/work-mode/worker?taskType=DATA_PROCESS"

# 批量发布（观察负载均衡效果）
curl -X POST "http://localhost:8083/work-mode/worker/batch?count=10"
```

---

### 4. batch-example - 批处理示例 (端口: 8084)

演示批处理模式，通过批量处理提高性能。

**功能点：**
- 使用 `batch = true` 启用批处理
- 批量写入数据库、批量发送消息
- 对比单条处理和批处理的性能

**测试接口：**
```bash
# 批量发布日志事件（批处理）
curl -X POST "http://localhost:8084/batch/log/batch?count=100"

# 批量发布数据记录（按表分组批处理）
curl -X POST "http://localhost:8084/batch/data/batch?count=50"

# 单条处理（对比）
curl -X POST "http://localhost:8084/batch/single/batch?count=100"
```

---

### 5. exception-handler-example - 异常处理示例 (端口: 8085)

演示不同的异常处理策略。

**策略说明：**
- `LOG_AND_CONTINUE`：记录日志并继续处理下一个事件
- `LOG_AND_HALT`：记录日志并停止处理
- `IGNORE`：忽略异常继续处理
- `CUSTOM`：自定义异常处理器

**测试接口：**
```bash
# 测试 LOG_AND_CONTINUE
curl -X POST "http://localhost:8085/exception/log-continue?shouldFail=true"

# 测试 LOG_AND_HALT
curl -X POST "http://localhost:8085/exception/log-halt?shouldFail=true"

# 测试 IGNORE
curl -X POST "http://localhost:8085/exception/ignore?shouldFail=true"

# 测试自定义处理器
curl -X POST "http://localhost:8085/exception/custom?shouldFail=true"

# 批量测试
curl -X POST "http://localhost:8085/exception/batch-test?ring=log-continue-ring&count=10&failCount=3"
```

---

### 6. wait-strategy-example - 等待策略示例 (端口: 8086)

演示不同等待策略的性能特点。

**策略对比：**
| 策略 | CPU 使用 | 延迟 | 适用场景 |
|------|---------|------|---------|
| BLOCKING | 低 | 高 | CPU 资源有限 |
| YIELDING | 中 | 中 | 高吞吐量 |
| BUSY_SPIN | 高 | 最低 | 超低延迟 |
| SLEEPING | 中 | 中 | 通用场景 |

**测试接口：**
```bash
# 测试单个策略
curl -X POST "http://localhost:8086/wait-strategy/test/blocking?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/yielding?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/busyspin?count=1000"
curl -X POST "http://localhost:8086/wait-strategy/test/sleeping?count=1000"

# 对比测试所有策略
curl -X POST "http://localhost:8086/wait-strategy/compare?count=10000"

# 查看统计
curl "http://localhost:8086/wait-strategy/stats"
```

---

### 7. observability-example - 可观测性示例 (端口: 8087)

演示监控和指标功能，集成 Micrometer 和 Actuator。

**可用指标：**
- `disruptor.ringbuffer.remainingCapacity` - 剩余容量
- `disruptor.ringbuffer.backlog` - 未消费事件数
- `disruptor.publish.count` - 发布事件总数
- `disruptor.custom.*` - 自定义业务指标

**测试接口：**
```bash
# 批量发布事件
curl -X POST "http://localhost:8087/observability/publish/batch?count=100"

# 测试积压监控
curl -X POST "http://localhost:8087/observability/slow/publish?count=50"

# 查看 Disruptor 状态
curl "http://localhost:8087/actuator/disruptor"

# 查看 Prometheus 指标
curl "http://localhost:8087/actuator/prometheus"

# 查看指标列表
curl "http://localhost:8087/actuator/metrics"
```

---

### 8. graceful-shutdown-example - 优雅关闭示例 (端口: 8088)

演示两种关闭策略：
- **DRAIN**：等待所有未处理事件处理完成后再关闭
- **HALT**：立即停止，不等待未处理事件

**测试方法：**
```bash
# 1. 发布事件到 DRAIN 环
curl -X POST "http://localhost:8088/shutdown/drain/publish?count=20"

# 2. 发送 SIGTERM 信号
kill -15 <pid>

# 观察：DRAIN 环会等待所有事件处理完成，HALT 环会立即停止
```

**测试接口：**
```bash
# 发布到 DRAIN 环
curl -X POST "http://localhost:8088/shutdown/drain/publish?count=20"

# 发布到 HALT 环
curl -X POST "http://localhost:8088/shutdown/halt/publish?count=20"

# 同时发布到两个环（对比）
curl -X POST "http://localhost:8088/shutdown/both/publish?count=20"

# 查看帮助
curl "http://localhost:8088/shutdown/help"
```

## 核心配置参考

```yaml
spring:
  disruptor:
    enabled: true
    rings:
      default:
        buffer-size: 1024          # 缓冲区大小（2的幂次方）
        producer-type: MULTI       # SINGLE 或 MULTI
        wait-strategy: BLOCKING    # BLOCKING/YIELDING/BUSY_SPIN/SLEEPING
        exception-handler: LOG_AND_CONTINUE  # 异常处理策略
    shutdown-strategy: DRAIN       # DRAIN 或 HALT
    shutdown-timeout: 30s          # 关闭超时
```

## 核心注解

```java
@DisruptorSubscriber(
    ring = "default",           // 目标 RingBuffer 名称
    mode = Concurrency.MODE_HANDLER,  // MODE_HANDLER 或 MODE_WORKER
    order = 0,                  // 执行顺序
    batch = false,              // 是否启用批处理
    exceptionPolicy = ExceptionPolicy.LOG_AND_CONTINUE  // 异常策略
)
public void onEvent(YourEvent event) {
    // 处理事件
}
```

## 许可证

[Apache License 2.0](LICENSE)

## 相关链接

- [disruptor-spring-boot-starter](https://github.com/ChildrenGreens/disruptor-spring-boot-starter)
- [LMAX Disruptor](https://github.com/LMAX-Exchange/disruptor)
- [Spring Boot](https://spring.io/projects/spring-boot)
