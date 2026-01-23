package com.vire.code.evaluate;


import com.vire.code.base.config.DefaultMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(exclude = DefaultMetaObjectHandler.class)
@MapperScan(basePackages = "com.vire.code.evaluate.mapper")
@EnableFeignClients
public class EvaluateApplication {
    public static void main(String[] args) {
        SpringApplication.run(EvaluateApplication.class, args);
    }

}
