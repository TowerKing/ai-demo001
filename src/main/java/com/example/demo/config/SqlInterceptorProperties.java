package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "demo.sql-interceptor")
public class SqlInterceptorProperties {
    private String targetMapperId;
    private String extraCondition;

    public String getTargetMapperId() {
        return targetMapperId;
    }

    public void setTargetMapperId(String targetMapperId) {
        this.targetMapperId = targetMapperId;
    }

    public String getExtraCondition() {
        return extraCondition;
    }

    public void setExtraCondition(String extraCondition) {
        this.extraCondition = extraCondition;
    }
}
