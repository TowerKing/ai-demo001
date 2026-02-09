package com.example.demo.config;

import org.apache.ibatis.plugin.Interceptor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SqlInterceptorProperties.class)
public class MyBatisConfig {

    @Bean
    Interceptor myBatisSqlInterceptor(SqlInterceptorProperties properties) {
        return new MyBatisSqlInterceptor(properties);
    }
}
