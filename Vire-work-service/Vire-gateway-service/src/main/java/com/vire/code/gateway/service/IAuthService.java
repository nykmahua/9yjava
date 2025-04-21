package com.vire.code.gateway.service;


import com.vire.code.entity.vo.Result;

/**
 * @author vire
 */
public interface IAuthService {
    /**
     * 调用签权服务，判断用户是否有权限
     *
     * @param authentication
     * @param url
     * @param method
     * @return Result
     */
    Result authenticate(String authentication, String url, String method);

    /**
     * 判断url是否在忽略的范围内
     * 只要是配置中的开头，即返回true
     *
     * @param url
     * @return
     */
    boolean ignoreAuthentication(String url);

    /**
     * 查看签权服务器返回结果，有权限返回true
     *
     * @param authResult
     * @return
     */
    boolean hasPermission(Result authResult);

    /**
     * 调用签权服务，判断用户是否有权限
     *
     * @param authentication
     * @param url
     * @param method
     * @return true/false
     */
    boolean hasPermission(String authentication, String url, String method);

    /**
     * 是否无效authentication
     *
     * @param authentication
     * @return
     */
    boolean invalidJwtAccessToken(String authentication);

    /**
     * 校验token有效性
     *
     * @param token token
     * @return com.vire.code.entity.vo.Result<java.lang.Boolean>
     * @author vire
     * @date 2022/11/24 10:39
     */
    Result<Long> verifyToken(String token);

    Result<?> verifyLicense(Long userId);

}
