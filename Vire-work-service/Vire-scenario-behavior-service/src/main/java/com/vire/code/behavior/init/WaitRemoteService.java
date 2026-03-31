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

package com.vire.code.behavior.init;

import com.vire.code.base.feign.AbstractWaitRemoteService;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.stereotype.Component;

@Component
public class WaitRemoteService extends AbstractWaitRemoteService {

    public WaitRemoteService(DiscoveryClient discoveryClient, LoadBalancerClient loadBalancerClient) {
        super(discoveryClient, loadBalancerClient);
    }

    @Override
    public String[] getDependencies() {
        return new String[]{"minio-service"};
    }

}
