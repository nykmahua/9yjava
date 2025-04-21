
package com.vire.code.base.feign.entity.vo;

import lombok.Data;
import org.springframework.cloud.client.ServiceInstance;

import java.net.URI;
import java.util.Map;

@Data
public class MyDefaultServiceInstance implements ServiceInstance {
    private String scheme;
    private String instanceId;
    private String serviceId;
    private String host;
    private int port;
    private boolean secure;
    private Map<String, String> metadata;

    public MyDefaultServiceInstance() {
    }

    public MyDefaultServiceInstance(String instanceId, String serviceId, String host,
                                    int port, boolean secure, Map<String, String> metadata) {
        this.instanceId = instanceId;
        this.serviceId = serviceId;
        this.host = host;
        this.port = port;
        this.secure = secure;
        this.metadata = metadata;
    }

    @Override
    public URI getUri() {
        String scheme = getScheme() == null ? (secure ? "http" : "https") : getScheme();
        return URI.create(String.format("%s://%s:%d", scheme, host, port));
    }

    @Override
    public String getScheme() {
        return ServiceInstance.super.getScheme();
    }
}
