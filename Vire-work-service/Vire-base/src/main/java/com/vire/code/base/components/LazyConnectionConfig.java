package com.vire.code.base.components;

import org.apache.ibatis.session.TransactionIsolationLevel;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/20 14:04
 */
@Component
public class LazyConnectionConfig implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(@Nullable Object bean, @Nullable String beanName) throws BeansException {
        if (bean instanceof DataSource) {
            LazyConnectionDataSourceProxy lazyConnectionDataSourceProxy = new LazyConnectionDataSourceProxy();
            lazyConnectionDataSourceProxy.setTargetDataSource((DataSource) bean);
            lazyConnectionDataSourceProxy.setDefaultAutoCommit(true);
            lazyConnectionDataSourceProxy.setDefaultTransactionIsolation(TransactionIsolationLevel.READ_COMMITTED.getLevel());
            lazyConnectionDataSourceProxy.afterPropertiesSet();
            return lazyConnectionDataSourceProxy;
        }
        return bean;
    }
}
