# RedisUtil 使用文档

## 概述
`RedisUtil` 是一个基于 Spring Boot 和 RedisTemplate 的 Redis 工具类，提供了丰富的 Redis 操作功能，包括分布式锁、字符串操作、哈希操作、集合操作、列表操作等。

## 快速开始

### 1. 依赖注入
```java
@Autowired
private RedisUtil redisUtil;
```

### 2. 基本使用示例
```java
// 设置缓存
redisUtil.set("user:1", userInfo);

// 获取缓存
UserInfo user = (UserInfo) redisUtil.get("user:1");

// 设置带过期时间的缓存
redisUtil.set("token:123", "abc123", 3600); // 1小时过期
```

## 功能详解

### 1. 分布式锁

#### 获取锁
```java
String lockName = "order_lock_1001";
String requestId = UUID.randomUUID().toString();
int expireTime = 30; // 30秒

boolean locked = redisUtil.getLock(lockName, expireTime, requestId);
if (locked) {
    try {
        // 执行业务逻辑
    } finally {
        redisUtil.releaseLock(lockName, requestId);
    }
}
```

#### 释放锁
```java
redisUtil.releaseLock(lockName, requestId);
```

### 2. 通用操作

#### 设置过期时间
```java
redisUtil.expire("key", 60); // 60秒后过期
```

#### 获取过期时间
```java
Long expireTime = redisUtil.getExpire("key"); // 返回剩余秒数
```

#### 判断键是否存在
```java
boolean exists = redisUtil.hasKey("key");
```

#### 删除键
```java
// 删除单个键
redisUtil.del("key1");

// 删除多个键
redisUtil.del("key1", "key2", "key3");

// 删除集合中的键
List<String> keys = Arrays.asList("key1", "key2");
redisUtil.del(keys);
```

### 3. 字符串操作

#### 设置值
```java
// 永久存储
redisUtil.set("username", "张三");

// 带过期时间
redisUtil.set("token", "abc123", 3600);
```

#### 获取值
```java
Object value = redisUtil.get("username");
```

#### 递增操作
```java
// 递增1
long count = redisUtil.incr("counter", 1);

// 递增指定值
long count = redisUtil.incr("page_view", 10);
```

#### 递减操作
```java
// 递减1
long count = redisUtil.decr("stock", 1);

// 递减指定值
long count = redisUtil.decr("inventory", 5);
```

### 4. 哈希操作

#### 设置哈希值
```java
// 设置单个字段
redisUtil.hset("user:1", "name", "张三");
redisUtil.hset("user:1", "age", 25);

// 设置多个字段
Map<String, Object> userMap = new HashMap<>();
userMap.put("name", "李四");
userMap.put("age", 30);
redisUtil.hmset("user:2", userMap);

// 设置带过期时间的哈希
redisUtil.hmset("user:3", userMap, 3600);
```

#### 获取哈希值
```java
// 获取单个字段
Object name = redisUtil.hget("user:1", "name");

// 获取所有字段
Map<Object, Object> user = redisUtil.hmget("user:1");
```

#### 哈希递增递减
```java
// 哈希递增
double score = redisUtil.hincr("user:1", "score", 10.5);

// 哈希递减
double balance = redisUtil.hdecr("user:1", "balance", 100.0);
```

#### 判断哈希字段是否存在
```java
boolean hasField = redisUtil.hHasKey("user:1", "name");
```

#### 删除哈希字段
```java
redisUtil.hdel("user:1", "name", "age");
```

### 5. 集合操作

#### 添加元素
```java
// 添加单个元素
redisUtil.sSet("tags", "java");

// 添加多个元素
redisUtil.sSet("tags", "java", "spring", "redis");

// 添加带过期时间的元素
redisUtil.sSetAndTime("temp_tags", 3600, "temp1", "temp2");
```

#### 获取集合
```java
Set<Object> tags = redisUtil.sGet("tags");
```

#### 判断元素是否存在
```java
boolean exists = redisUtil.sHasKey("tags", "java");
```

#### 获取集合大小
```java
long size = redisUtil.sGetSetSize("tags");
```

#### 移除元素
```java
long removed = redisUtil.setRemove("tags", "java", "spring");
```

### 6. 列表操作

#### 添加元素
```java
// 从右边添加
redisUtil.lrPush("messages", "message1");

// 从左边添加
redisUtil.llPush("messages", "message0");

// 批量添加
List<Object> messages = Arrays.asList("msg1", "msg2", "msg3");
redisUtil.lrPush("messages", messages);
```

#### 获取元素
```java
// 获取指定范围
List<Object> messages = redisUtil.lGet("messages", 0, -1); // 获取所有

// 获取指定索引元素
Object message = redisUtil.lGetIndex("messages", 0);
```

#### 获取列表大小
```java
long size = redisUtil.lGetListSize("messages");
```

#### 弹出元素
```java
Object message = redisUtil.lrPop("messages"); // 从右边弹出
```

#### 修改元素
```java
redisUtil.lUpdateIndex("messages", 0, "new_message");
```

#### 移除元素
```java
long removed = redisUtil.lRemove("messages", 2, "message1"); // 移除2个message1
```

### 7. 高级功能

#### 发布消息
```java
redisUtil.sendMessage("chat_channel", "Hello World!");
```

#### 模糊查询键
```java
Set<String> keys = redisUtil.keys("user:*"); // 查询所有以user:开头的键
```

#### 限流功能
```java
// 检查是否在限流范围内
boolean allowed = redisUtil.isWithinRateLimit("api:user:1", 60); // 60秒内只能请求一次
```

## 最佳实践

### 1. 键命名规范
```java
// 使用冒号分隔，形成层次结构
String userKey = "user:1:info";
String orderKey = "order:2024:1001";
String cacheKey = "cache:product:list";
```

### 2. 异常处理
```java
try {
    boolean success = redisUtil.set("key", "value");
    if (!success) {
        // 处理设置失败的情况
    }
} catch (Exception e) {
    // 记录日志，降级处理
    log.error("Redis操作失败", e);
}
```

### 3. 连接池配置
确保在 `application.yml` 中配置合适的 Redis 连接池参数：
```yaml
spring:
  redis:
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
        min-idle: 5
        max-wait: 3000ms
```

## 注意事项

1. **数据类型转换**：获取值时需要进行适当的类型转换
2. **空值处理**：`get` 方法可能返回 `null`，需要进行空值判断
3. **分布式锁**：确保使用唯一的 `requestId`，并在业务完成后及时释放锁
4. **内存管理**：合理设置过期时间，避免内存泄漏
5. **性能考虑**：批量操作时使用管道（pipeline）可以提高性能

## 版本信息
- 作者：LiChongWei
- 创建日期：2025/11/13
- 基于：Spring Boot + RedisTemplate