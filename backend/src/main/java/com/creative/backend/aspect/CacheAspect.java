package com.creative.backend.aspect;

import com.creative.backend.annotation.Cache;
import com.creative.backend.annotation.CacheEvict;
import com.creative.backend.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 缓存切面
 * @author LiChongWei
 * @date 2025/11/20
 * @description 处理自定义缓存注解
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "cache", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CacheAspect {

    private final RedisUtil redisUtil;
    private final SpelExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    /**
     * 处理缓存注解
     */
    @Around("@annotation(cache)")
    public Object handleCache(ProceedingJoinPoint joinPoint, Cache cache) throws Throwable {
        String cacheKey = buildCacheKey(joinPoint, cache.key());
        
        // 检查缓存条件
        if (StringUtils.hasText(cache.condition())) {
            if (!evaluateCondition(joinPoint, cache.condition())) {
                return joinPoint.proceed();
            }
        }

        // 尝试从缓存获取
        Object cachedValue = redisUtil.get(cacheKey);
        if (cachedValue != null) {
            log.debug("从缓存中获取数据, key: {}", cacheKey);
            return cachedValue;
        }

        // 执行原方法
        Object result = joinPoint.proceed();

        // 检查排除条件
        if (StringUtils.hasText(cache.unless())) {
            if (evaluateCondition(joinPoint, cache.unless())) {
                return result;
            }
        }

        // 缓存结果
        if (result != null || cache.cacheNull()) {
            if (cache.expire() > 0) {
                redisUtil.set(cacheKey, result, cache.expire());
            } else {
                redisUtil.set(cacheKey, result);
            }
            log.debug("数据已缓存, key: {}", cacheKey);
        }

        return result;
    }

    /**
     * 处理缓存清除注解
     */
    @Around("@annotation(cacheEvict)")
    public Object handleCacheEvict(ProceedingJoinPoint joinPoint, CacheEvict cacheEvict) throws Throwable {
        // 检查清除条件
        if (StringUtils.hasText(cacheEvict.condition())) {
            if (!evaluateCondition(joinPoint, cacheEvict.condition())) {
                return joinPoint.proceed();
            }
        }

        // 方法执行前清除
        if (cacheEvict.beforeInvocation()) {
            evictCache(joinPoint, cacheEvict);
        }

        Object result = joinPoint.proceed();

        // 方法执行后清除
        if (!cacheEvict.beforeInvocation()) {
            evictCache(joinPoint, cacheEvict);
        }

        return result;
    }

    /**
     * 清除缓存
     */
    private void evictCache(ProceedingJoinPoint joinPoint, CacheEvict cacheEvict) {
        try {
            if (cacheEvict.allEntries()) {
                String pattern = cacheEvict.value() + "*";
                Set<String> keys = redisUtil.keys(pattern);
                if (keys != null && !keys.isEmpty()) {
                    redisUtil.del(keys);
                }
                log.debug("清除所有缓存, pattern: {}", pattern);
            } else if (cacheEvict.patterns().length > 0) {
                for (String pattern : cacheEvict.patterns()) {
                    Set<String> keys = redisUtil.keys(pattern);
                    if (keys != null && !keys.isEmpty()) {
                        redisUtil.del(keys);
                    }
                    log.debug("按模式清除缓存, pattern: {}", pattern);
                }
            } else {
                // 清除指定key
                String cacheKey = buildCacheKey(joinPoint, cacheEvict.key());
                redisUtil.del(cacheKey);
                log.debug("清除指定缓存, key: {}", cacheKey);
            }
        } catch (Exception e) {
            log.error("清除缓存失败", e);
        }
    }

    /**
     * 构建缓存key
     */
    private String buildCacheKey(ProceedingJoinPoint joinPoint, String keyExpression) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();

        if (StringUtils.hasText(keyExpression)) {
            // 使用SpEL表达式生成key
            String spelKey = parseSpEL(keyExpression, joinPoint);
            return className + ":" + methodName + ":" + spelKey;
        } else {
            // 使用参数生成默认key
            Object[] args = joinPoint.getArgs();
            StringBuilder keyBuilder = new StringBuilder(className + ":" + methodName);
            if (args.length > 0) {
                keyBuilder.append(":");
                for (Object arg : args) {
                    if (arg != null) {
                        keyBuilder.append(arg.toString()).append(":");
                    }
                }
                keyBuilder.deleteCharAt(keyBuilder.length() - 1); // 删除最后一个冒号
            }
            return keyBuilder.toString();
        }
    }

    /**
     * 解析SpEL表达式
     */
    private String parseSpEL(String spel, ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String[] paramNames = discoverer.getParameterNames(method);
            Object[] args = joinPoint.getArgs();

            EvaluationContext context = new StandardEvaluationContext();
            if (paramNames != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    context.setVariable(paramNames[i], args[i]);
                }
            }

            Expression expression = parser.parseExpression(spel);
            return expression.getValue(context, String.class);
        } catch (Exception e) {
            log.error("解析SpEL表达式失败: {}", spel, e);
            return spel;
        }
    }

    /**
     * 评估条件表达式
     */
    private boolean evaluateCondition(ProceedingJoinPoint joinPoint, String condition) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String[] paramNames = discoverer.getParameterNames(method);
            Object[] args = joinPoint.getArgs();

            EvaluationContext context = new StandardEvaluationContext();
            if (paramNames != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    context.setVariable(paramNames[i], args[i]);
                }
            }

            Expression expression = parser.parseExpression(condition);
            return expression.getValue(context, Boolean.class);
        } catch (Exception e) {
            log.error("评估条件表达式失败: {}", condition, e);
            return true;
        }
    }
}
