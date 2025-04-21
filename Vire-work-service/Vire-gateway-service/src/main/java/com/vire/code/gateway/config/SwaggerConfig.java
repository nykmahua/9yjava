package com.vire.code.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger 配置
 *
 * @author vire
 * @date 2021/3/11 0011 17:00
 */
@Configuration
@EnableOpenApi
// @EnableKnife4j
public class SwaggerConfig {

    /**
     * swagger的docket相关配置
     * @return
     */
    @Bean
    public Docket docket() {
        return new Docket(DocumentationType.OAS_30).apiInfo(apiInfo()).enable(Boolean.TRUE).select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code"))
                .paths(PathSelectors.any()).build();
    }

    /**
     * swagger的apiInfo相关配置
     * @return
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder().title("仿真系统产品接口文档").description("接口文档信息")
                .contact(new Contact("vire", "www.vire.cn", ""))
                .version("1.0").build();
    }

}
