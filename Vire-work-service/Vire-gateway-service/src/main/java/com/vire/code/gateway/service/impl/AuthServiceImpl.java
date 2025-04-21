package com.vire.code.gateway.service.impl;


import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.vire.code.gateway.config.IgnoreAuthenticationConfig;
import com.vire.code.gateway.provider.IAuthorizationProvider;
import com.vire.code.gateway.service.IAuthService;
import com.vire.code.gateway.utils.JwtUtils;
import com.vire.code.entity.vo.Result;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.JsonUtils;
import feign.FeignException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授权
 *
 * @author keepl
 */
@Service
public class AuthServiceImpl implements IAuthService {

    /**
     * 日志
     */
    private static final Log logger = LogFactory.get();

    /**
     * Authorization认证开头是"bearer "
     */
    private static final String BEARER = "Bearer ";

    @Autowired
    private IAuthorizationProvider authProvider;

    /**
     * 不需要网关签权的url配置(/oauth,/open)
     * 默认/oauth开头是不需要的
     */
    @Autowired
    private IgnoreAuthenticationConfig ignoreConfig;

    @Override
    public Result authenticate(String token, String url, String method) {
        Result result = authProvider.auth(token, url, method);
        return result;
    }

    @Override
    public boolean ignoreAuthentication(String url) {
        return ignoreConfig.containUrl(url);
    }

    @Override
    public boolean hasPermission(Result authResult) {
        logger.debug("签权结果:{}", authResult.getData());
        return authResult.isSuccess() && (boolean) authResult.getData();
    }

    @Override
    public boolean hasPermission(String token, String url, String method) {
        // 如果请求未携带token信息, 直接权限
        if (StringUtils.isBlank(token)) {
            logger.error("user token is null");
            return Boolean.FALSE;
        }
        //token是否有效，在网关进行校验，无效/过期等
        if (invalidJwtAccessToken(token)) {
            return Boolean.FALSE;
        }
        //从认证服务获取是否有权限,远程调用
        return hasPermission(authenticate(token, url, method));
    }

    @Override
    public boolean invalidJwtAccessToken(String token) {
        // 是否无效true表示无效
        boolean invalid = JwtUtils.isTokenExpired(token);
        String username = JwtUtils.getUsername(token);
        if (StringUtils.isEmpty(username)) {
            invalid = Boolean.FALSE;
        }
        return invalid;
    }

    /**
     * 校验token有效性
     *
     * @param token token
     * @return com.vire.code.entity.vo.Result<java.lang.Boolean>
     * @author vire
     * @date 2022/11/24 10:39
     */
    @Override
    public Result<Long> verifyToken(String token) {
        Result<Long> result = null;
        try {
            result = this.authProvider.verifyToken(token);
        } catch (FeignException e) {
            String errorResponse = e.contentUTF8();
            if (BaseUtils.isNotEmpty(errorResponse)) {
                try {
                    result = JsonUtils.jsonStrToBean(errorResponse, Result.class);
                } catch (Exception ex) {
                    logger.error(ex, "token校验异常,解析响应体失败:{}", ex.getMessage());
                }
            }
            logger.error(e, "token校验异常:{}", e.getMessage());
        } catch (Exception e) {
            logger.error(e, "鉴权服务请求异常:{}", e.getMessage());
            BaseUtils.throwException("鉴权服务异常");
        }
        return result;
    }

    @Override
    public Result<?> verifyLicense(Long userId) {
        Result<?> result = null;
        try {
            result = this.authProvider.verifyLicense(userId);
        } catch (FeignException e) {
            String errorResponse = e.contentUTF8();
            if (BaseUtils.isNotEmpty(errorResponse)) {
                try {
                    result = JsonUtils.jsonStrToBean(errorResponse, Result.class);
                } catch (Exception ex) {
                    logger.error(ex, "license校验异常,解析响应体失败:{}", ex.getMessage());
                }
            }
            logger.error(e, "license校验异常:{}", e.getMessage());
        } catch (Exception e) {
            logger.error(e, "鉴权服务请求异常:{}", e.getMessage());
            BaseUtils.throwException("鉴权服务异常");
        }
        return result;
    }
}
