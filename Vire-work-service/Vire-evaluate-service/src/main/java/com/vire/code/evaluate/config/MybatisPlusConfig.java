package com.vire.code.evaluate.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

/**
 * 分页插件配置
 *
 * @author limeijin@vire.cn
 * @since 2024/8/6 16:12
 */
@Configuration
public class MybatisPlusConfig {
    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        //添加分页插件
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor();
        if (Objects.equals(driverClassName, "dm.jdbc.driver.DmDriver")) {
            paginationInnerInterceptor.setDbType(DbType.DM);
        } else if (driverClassName.toLowerCase().contains("mysql")) {
            paginationInnerInterceptor.setDbType(DbType.MYSQL);
        }
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        return interceptor;
    }

}
