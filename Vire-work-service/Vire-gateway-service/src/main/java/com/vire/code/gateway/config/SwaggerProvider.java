package com.vire.code.gateway.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import springfox.documentation.swagger.web.SwaggerResource;
import springfox.documentation.swagger.web.SwaggerResourcesProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vire
 */
@Component
@Primary
public class SwaggerProvider implements SwaggerResourcesProvider {
    private static final Logger log = LoggerFactory.getLogger(SwaggerProvider.class);

    private static final String API_URI = "/v3/api-docs";

    @Autowired
    private RouteLocator routeLocator;

    @Value("${spring.application.name}")
    private String appName;

    @Autowired
    private SwaggerConfig swaggerConfig;

    /**
     * swagger的网关相关配置
     * @return
     */
    @Override
    public List<SwaggerResource> get() {
        List<SwaggerResource> resources = swaggerConfig.getResource();

//        Map<String, URI> routesMap = Maps.newHashMap();
        // 获取网关中配置的路由
//        final String wsScheme = "ws";
//        final String wsUriHead = "ws://";
//        routeLocator.getRoutes().filter(route -> route.getUri().getHost() != null)
//                .filter(route -> !appName.equals(route.getUri().getHost())
//                        // 过滤WS协议转发
//                        && !wsScheme.equals(route.getUri().getScheme())
//                        && !StringUtils.contains(route.getUri().toString(), wsUriHead))
//                .subscribe(route -> routesMap.put(route.getUri().getHost(), route.getUri()));

//        routesMap.forEach((name, uri) -> {
//            String url = "/" + uri.getHost().replace("", "") + API_URI;
//            SwaggerResource swaggerResource = new SwaggerResource();
//            swaggerResource.setUrl(url);
//            swaggerResource.setLocation(url);
//            swaggerResource.setName(name);
//            swaggerResource.setSwaggerVersion("3.0");
//            resources.add(swaggerResource);
//        });

        log.debug("resources:{}", resources);
        return resources;
    }

    @Component
    @ConfigurationProperties(prefix = "swagger")
    public static class SwaggerConfig {
        private List<SwaggerResource> resource = new ArrayList<>();

        public List<SwaggerResource> getResource() {
            return resource;
        }

        public SwaggerConfig setResource(List<SwaggerResource> resource) {
            this.resource = resource;
            return this;
        }
    }
}