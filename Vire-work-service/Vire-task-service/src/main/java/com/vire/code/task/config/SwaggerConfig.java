package com.vire.code.task.config;

import com.vire.code.interceptor.UserInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.builders.RequestParameterBuilder;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.schema.ScalarType;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.ParameterType;
import springfox.documentation.service.RequestParameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Swagger 配置
 *
 * @author vire
 * @date 2021/3/11 0011 17:00
 */
@Configuration
@EnableOpenApi
public class SwaggerConfig {

    /**
     * swagger的docket相关配置
     *
     * @return
     */
    @Bean
    public Docket docket() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .enable(Boolean.TRUE).select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.task.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/task-service")
                .globalRequestParameters(requestParameterList());
    }

    /**
     * swagger的apiInfo相关配置
     *
     * @return
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("任务服务接口文档")
                .description("接口文档信息")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    /**
     * token 请求参数
     *
     * @return java.util.List<springfox.documentation.service.RequestParameter>
     * @author vire
     * @date 2021/3/11 0011 17:08
     */
    private List<RequestParameter> requestParameterList() {
        RequestParameter headParameter = new RequestParameterBuilder()
                .in(ParameterType.HEADER)
                .name(UserInterceptor.X_CLIENT_TOKEN)
                .query(q->q.model(m->m.scalarModel(ScalarType.STRING)))
                .required(Boolean.FALSE)
                .build();
        return Stream.of(headParameter).collect(Collectors.toList());
    }
}
