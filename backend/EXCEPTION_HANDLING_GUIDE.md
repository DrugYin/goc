# 全局异常处理使用指南

## 概述

本项目已实现完整的全局异常处理机制，包括：
- 统一异常处理器
- 自定义业务异常
- 参数校验异常处理
- 业务异常工具类

## 核心组件

### 1. 全局异常处理器 (GlobalExceptionHandler)

位置：`com.creative.backend.exception.GlobalExceptionHandler`

功能：统一处理系统中的各种异常，包括：
- 自定义业务异常 (ServerException)
- 参数校验异常 (@Valid, @Validated)
- 系统异常 (NullPointerException, IllegalArgumentException等)
- HTTP异常 (404, 405等)

### 2. 业务异常工具类 (BusinessException)

位置：`com.creative.backend.exception.BusinessException`

提供便捷的异常抛出方法：

```java
// 基本用法
BusinessException.throwException("自定义错误信息");

// 使用错误码
BusinessException.throwException(400L, "参数错误");

// 使用错误码枚举
BusinessException.throwException(GlobalErrorCodeEnum.PROBLEM_NOT_FOUND);

// 条件抛出异常
BusinessException.throwIf(user == null, "用户不存在");

// 空值检查
BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);

// 字符串空值检查
BusinessException.throwIfEmpty(username, "用户名不能为空");
```

### 3. 错误码枚举 (GlobalErrorCodeEnum)

位置：`com.creative.backend.exception.enums.GlobalErrorCodeEnum`

包含常用的错误码定义：
- 成功：200
- 客户端错误：400-499
- 业务错误：1001-5999
- 系统错误：500-599

## 使用示例

### 1. Controller层参数校验

```java
@RestController
@Validated
public class UserController {
    
    @GetMapping("/user/{id}")
    public ResponseResult<UserVO> getUser(
            @PathVariable @NotNull(message = "用户ID不能为空") @Min(value = 1, message = "用户ID必须大于0") Long id) {
        return ResponseResult.success(userService.getUserById(id));
    }
    
    @PostMapping("/user")
    public ResponseResult<Void> createUser(@Valid @RequestBody CreateUserParam param) {
        userService.createUser(param);
        return ResponseResult.success();
    }
}
```

### 2. Service层业务异常处理

```java
@Service
public class UserServiceImpl implements UserService {
    
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        // 使用业务异常工具类
        BusinessException.throwIfNull(user, GlobalErrorCodeEnum.USER_NOT_FOUND);
        return convertToVO(user);
    }
    
    public void createUser(CreateUserParam param) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(param.getUsername());
        BusinessException.throwIf(existUser != null, GlobalErrorCodeEnum.DATA_DUPLICATE);
        
        // 创建用户
        User user = new User();
        // ... 设置属性
        userMapper.insert(user);
    }
}
```

### 3. 参数类校验

```java
@Data
public class CreateUserParam extends PageQuery {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20之间")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20之间")
    private String password;
    
    @Email(message = "邮箱格式不正确")
    private String email;
}
```

## 异常响应格式

所有异常都会被统一处理为以下格式：

```json
{
    "code": 404,
    "data": null,
    "message": "题目不存在"
}
```

## 最佳实践

1. **使用业务异常工具类**：优先使用 `BusinessException` 工具类，避免直接抛出 `ServerException`

2. **合理使用错误码**：使用预定义的错误码枚举，保持错误码的一致性

3. **参数校验**：在Controller层使用 `@Valid` 和 `@Validated` 进行参数校验

4. **业务逻辑校验**：在Service层使用业务异常处理业务逻辑错误

5. **异常信息**：提供清晰、友好的异常信息，便于前端处理和用户理解

## 扩展错误码

如需添加新的错误码，在 `GlobalErrorCodeEnum` 中添加：

```java
// 在枚举中添加新的错误码
USER_LOCKED(1005L, "用户已被锁定"),
TOKEN_EXPIRED(1006L, "令牌已过期");
```