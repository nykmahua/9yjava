package com.vire.code.user;

import com.vire.code.base.config.DefaultMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author liaojc
 * @date 2024/8/23 10:28
 */
@SpringBootApplication(exclude = DefaultMetaObjectHandler.class)
@MapperScan(basePackages = "com.vire.code.user.mapper")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
