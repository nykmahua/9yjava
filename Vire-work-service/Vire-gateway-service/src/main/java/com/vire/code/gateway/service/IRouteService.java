package com.vire.code.gateway.service;

import org.springframework.cloud.gateway.route.RouteDefinition;

import java.util.Collection;

/**
 * 路由
 *
 * @author keepl
 */
public interface IRouteService {

    /**
     * 初始化加载路由信息
     */
    public void loadRouteDefinition();

    /**
     * 获取所有有效路由的RouteDefinition
     *
     * @return
     */
    Collection<RouteDefinition> getRouteDefinitions();

    /**
     * 保存新路由到缓存
     *
     * @param routeDefinition
     * @return
     */
    boolean save(RouteDefinition routeDefinition);

    /**
     * 移除缓存中的路由
     *
     * @param routeId
     * @return
     */
    boolean delete(String routeId);
}
