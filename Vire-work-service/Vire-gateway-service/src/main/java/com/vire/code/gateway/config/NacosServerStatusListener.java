package com.vire.code.gateway.config;

import com.alibaba.cloud.nacos.ConditionalOnNacosDiscoveryEnabled;
import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.NacosServiceManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.netflix.loadbalancer.ILoadBalancer;
import com.netflix.loadbalancer.Server;
import com.netflix.loadbalancer.ZoneAwareLoadBalancer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.config.GatewayProperties;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.openfeign.ribbon.CachingSpringLoadBalancerFactory;
import org.springframework.cloud.openfeign.ribbon.FeignLoadBalancer;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/4 11:20
 */
@Component
@ConditionalOnNacosDiscoveryEnabled
public class NacosServerStatusListener {

    private static final Logger log = LoggerFactory.getLogger(NacosServerStatusListener.class);

    @Autowired
    private CachingSpringLoadBalancerFactory cachingSpringLoadBalancerFactory;

    @Autowired
    private NacosDiscoveryProperties nacosDiscoveryProperties;

    @Autowired
    private NacosServiceManager nacosServiceManager;

    @Autowired
    private GatewayProperties gatewayProperties;

    @PostConstruct
    public void init() {
        try {
            NamingService namingService = nacosServiceManager.getNamingService(nacosDiscoveryProperties.getNacosProperties());
            gatewayProperties.getRoutes().stream()
                    .map(RouteDefinition::getId).forEach(service -> {
                        try {
                            namingService.subscribe(service, nacosDiscoveryProperties.getGroup(), event -> {
                                FeignLoadBalancer feignLoadBalancer = cachingSpringLoadBalancerFactory.create(service);
                                if (feignLoadBalancer != null) {
                                    ILoadBalancer iLoadBalancer = feignLoadBalancer.getLoadBalancer();
                                    if (iLoadBalancer instanceof ZoneAwareLoadBalancer) {
                                        ZoneAwareLoadBalancer loadBalancer = (ZoneAwareLoadBalancer) iLoadBalancer;
                                        loadBalancer.updateListOfServers();
                                        List<Server> allServers = loadBalancer.getAllServers();
                                        log.info("刷新ribbon服务实例成功, 当前服务:{}, 当前服务列表:{}",
                                                service, JSON.toJSONString(allServers));
                                    }
                                }
                            });
                            log.info("订阅{}服务成功", service);
                        } catch (NacosException e) {
                            log.error("订阅nacos服务失败", e);
                        }
                    });
        } catch (Exception e) {
            log.error("获取nacos服务信息失败", e);
        }
    }
}
