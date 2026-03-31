/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.base.feign;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;

import java.util.Date;


public abstract class AbstractWaitRemoteService implements ApplicationListener<ApplicationPreparedEvent>, Ordered {

    private final Logger logger = LoggerFactory.getLogger(AbstractWaitRemoteService.class);

    private final DiscoveryClient discoveryClient;

    private final LoadBalancerClient client;

    public AbstractWaitRemoteService(DiscoveryClient discoveryClient, LoadBalancerClient loadBalancerClient) {
        this.discoveryClient = discoveryClient;
        this.client = loadBalancerClient;
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public void onApplicationEvent(@NotNull ApplicationPreparedEvent event) {
        String[] dependencies = getDependencies();
        long timeoutSeconds = getTimeoutSeconds();

        Date now = new Date();
        Date timeoutTime = new Date(now.getTime() + timeoutSeconds * 1000);

        for (String dependency : dependencies) {
            while (discoveryClient.getInstances(dependency).isEmpty()
                    || client.choose(dependency) == null) {
                try {
                    logger.info("Waiting for instance {}...", dependency);
                    Thread.sleep(1000);
                    now = new Date();
                    if (now.after(timeoutTime)) {
                        throw new RuntimeException("Timeout waiting for instance " + dependency);
                    }
                } catch (InterruptedException e) {
                    logger.error("interrupted", e);
                }
            }
        }
    }

    public long getTimeoutSeconds() {
        return 60 * 30;
    }

    public abstract String[] getDependencies();

}
