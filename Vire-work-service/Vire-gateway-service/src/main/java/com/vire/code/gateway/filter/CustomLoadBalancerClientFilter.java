package com.vire.code.gateway.filter;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.config.GlobalConst;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.gateway.config.LoadBalancerProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.LoadBalancerClientFilter;
import org.springframework.cloud.gateway.support.DelegatingServiceInstance;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/15 18:01
 */
@Configuration
public class CustomLoadBalancerClientFilter extends LoadBalancerClientFilter {
    private static final Log log = LogFactory.getLog(CustomLoadBalancerClientFilter.class);

    private static final Map<String, ServiceInstance> randomIdMapServiceInstance = new ConcurrentHashMap<>();

    private final LoadBalancerProperties properties;

    @Autowired
    public CustomLoadBalancerClientFilter(LoadBalancerClient loadBalancer, LoadBalancerProperties properties) {
        super(loadBalancer, properties);
        this.properties = properties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        URI url = (URI) exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
        String schemePrefix = (String) exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_SCHEME_PREFIX_ATTR);
        if (url != null && ("lb".equals(url.getScheme()) || "lb".equals(schemePrefix))) {
            ServerWebExchangeUtils.addOriginalRequestUrl(exchange, url);
            if (log.isTraceEnabled()) {
                log.trace("LoadBalancerClientFilter url before: " + url);
            }

            ServiceInstance instance = null;
            String requestRandomId = getRequestRandomId(exchange);
            if (Objects.nonNull(requestRandomId)) {
                synchronized (CustomLoadBalancerClientFilter.class) {
                    ServiceInstance serviceInstance = randomIdMapServiceInstance.get(requestRandomId);
                    if (Objects.nonNull(serviceInstance)) {
                        instance = serviceInstance;
                    }
                }
            }

            // 若未记录指定的服务实例，则使用负载均衡
            if (Objects.isNull(instance)) {
                instance = this.choose(exchange);
            }

            if (instance == null) {
                throw NotFoundException.create(this.properties.isUse404(), "Unable to find instance for " + url.getHost());
            } else {
                URI uri = exchange.getRequest().getURI();
                String overrideScheme = instance.isSecure() ? "https" : "http";
                if (schemePrefix != null) {
                    overrideScheme = url.getScheme();
                }

                URI requestUrl = this.loadBalancer.reconstructURI(new DelegatingServiceInstance(instance, overrideScheme), uri);
                if (log.isTraceEnabled()) {
                    log.trace("LoadBalancerClientFilter url chosen: " + requestUrl);
                }

                final ServiceInstance targetInstance = instance;
                exchange.getAttributes().put(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR, requestUrl);
                // 增加判断, 查看返回值中是否有特殊的请求头
                return chain.filter(exchange).then(Mono.defer(() -> {
                    // 增加判断, 查看返回值中是否有特殊的请求头
                    if (!HttpStatus.OK.equals(exchange.getResponse().getStatusCode())) {
                        if (Objects.nonNull(requestRandomId)) {
                            randomIdMapServiceInstance.remove(requestRandomId);
                        }
                    }
                    String responseRandomId = getResponseRandomId(exchange);
                    if (Objects.nonNull(responseRandomId)) {
                        synchronized (CustomLoadBalancerClientFilter.class) {
                            randomIdMapServiceInstance.put(responseRandomId, targetInstance);
                        }
                    }
                    return Mono.empty();
                }));
            }
        } else {
            return chain.filter(exchange);
        }
    }

    private String getRequestRandomId(ServerWebExchange exchange) {
        List<String> randomIdList = exchange.getRequest().getHeaders().get(GlobalConst.ROUTE_RANDOM_ID);
        if (randomIdList != null && CollectionUtil.isNotEmpty(randomIdList)) {
            return randomIdList.get(0);
        }

        for (String paraName : GlobalConst.ROUTE_RANDOM_ID_QUERYS) {
            List<String> tmpList = exchange.getRequest().getQueryParams().get(paraName);
            if (tmpList != null && CollectionUtil.isNotEmpty(tmpList)) {
                return tmpList.get(0);
            }
        }
        return null;
    }

    private String getResponseRandomId(ServerWebExchange exchange) {
        List<String> randomIdList = exchange.getResponse().getHeaders().get(GlobalConst.ROUTE_RANDOM_ID);
        if (randomIdList != null && CollectionUtil.isNotEmpty(randomIdList)) {
            return randomIdList.get(0);
        }
        return null;
    }
}
