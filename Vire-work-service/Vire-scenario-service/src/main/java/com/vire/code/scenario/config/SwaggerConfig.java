package com.vire.code.scenario.config;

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

    @Bean
    public Docket docket() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(scenarioApiInfo())
                .groupName("想定编辑")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.scenario.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket2() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(moduleApiInfo())
                .groupName("模型管理")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.module.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket3() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(commonApiInfo())
                .groupName("通用功能")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.common.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket4() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(reviewerApiInfo())
                .groupName("回放功能")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.reviewer.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket5() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(versionApiInfo())
                .groupName("版本管理服务")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.version.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket6() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(pluginApiInfo())
                .groupName("插件服务")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.plugin.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    @Bean
    public Docket docket7() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(experimentApiInfo())
                .groupName("实验服务")
                .enable(Boolean.TRUE)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.vire.code.scenario.experiment.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/scenario-service")
                .globalRequestParameters(requestParameterList());
    }

    private ApiInfo scenarioApiInfo() {
        return new ApiInfoBuilder().title("想定编辑接口文档").description("想定编辑接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo moduleApiInfo() {
        return new ApiInfoBuilder().title("模型管理接口文档").description("模型管理接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo commonApiInfo() {
        return new ApiInfoBuilder().title("公共功能接口文档").description("公共功能接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo reviewerApiInfo() {
        return new ApiInfoBuilder().title("回放功能接口文档").description("回放功能接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo versionApiInfo() {
        return new ApiInfoBuilder().title("版本管理服务接口文档").description("版本管理服务接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo pluginApiInfo() {
        return new ApiInfoBuilder().title("插件服务接口文档").description("插件服务接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }

    private ApiInfo experimentApiInfo() {
        return new ApiInfoBuilder().title("实验服务接口文档").description("实验服务接口文档")
                .contact(new Contact("作者", "www.vire.cn", ""))
                .version("1.0")
                .build();
    }


    private List<RequestParameter> requestParameterList() {
        RequestParameter headParameter = new RequestParameterBuilder()
                .in(ParameterType.HEADER)
                .name(UserInterceptor.X_CLIENT_TOKEN)
                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
                .required(Boolean.FALSE)
                .build();
        return Stream.of(headParameter).collect(Collectors.toList());
    }
}
