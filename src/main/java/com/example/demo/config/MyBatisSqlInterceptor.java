package com.example.demo.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.Properties;

@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class MyBatisSqlInterceptor implements Interceptor {
    private static final Logger log = LoggerFactory.getLogger(MyBatisSqlInterceptor.class);

    private final SqlInterceptorProperties properties;

    public MyBatisSqlInterceptor(SqlInterceptorProperties properties) {
        this.properties = properties;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");
        if (mappedStatement == null) {
            return invocation.proceed();
        }

        String mapperId = mappedStatement.getId();
        if (!mapperId.equals(properties.getTargetMapperId())) {
            return invocation.proceed();
        }

        BoundSql boundSql = statementHandler.getBoundSql();
        String originalSql = boundSql.getSql();
        String extraCondition = properties.getExtraCondition();
        String modifiedSql = appendCondition(originalSql, extraCondition);

        log.info("MyBatis interceptor before SQL: {}", originalSql);
        log.info("MyBatis interceptor after SQL: {}", modifiedSql);

        metaObject.setValue("delegate.boundSql.sql", modifiedSql);
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }

    private String appendCondition(String originalSql, String extraCondition) {
        if (extraCondition == null || extraCondition.isBlank()) {
            return originalSql;
        }
        String trimmed = originalSql.trim();
        String lower = trimmed.toLowerCase();
        if (lower.contains(" where ")) {
            return trimmed + " AND " + extraCondition;
        }
        return trimmed + " WHERE " + extraCondition;
    }
}
