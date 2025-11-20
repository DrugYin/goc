package com.creative.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

/**
 * 参数校验配置
 * @author LiChongWei
 * @date 2025/11/20
 * @description 启用方法级别的参数校验
 */
@Configuration
public class ValidationConfig {

    /**
     * 启用方法级别的参数校验
     */
    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        return new MethodValidationPostProcessor();
    }
}