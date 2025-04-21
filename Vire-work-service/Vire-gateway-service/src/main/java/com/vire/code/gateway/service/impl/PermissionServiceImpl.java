package com.vire.code.gateway.service.impl;

import com.vire.code.gateway.service.IAuthService;
import com.vire.code.gateway.service.IPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 验证用户是否有权限
 *
 * @author keepl
 */
@Service
public class PermissionServiceImpl implements IPermissionService {

    /**
     * 由authentication-client模块提供签权的feign客户端
     */
    @Autowired
    private IAuthService authService;

    @Override
    // @Cached(name = "gateway_auth::", key = "#authentication+#method+#url",
    //         cacheType = CacheType.LOCAL, expire = 10, timeUnit = TimeUnit.SECONDS, localLimit = 10000)
    public boolean permission(String authentication, String url, String method) {
        // TODO 根据鉴权服务查询缓存中的登录token
        return authService.hasPermission(authentication, url, method);
    }
}
