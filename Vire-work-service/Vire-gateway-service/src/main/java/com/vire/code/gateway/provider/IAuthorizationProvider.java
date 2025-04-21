package com.vire.code.gateway.provider;


import com.vire.code.entity.vo.Result;
import com.vire.code.interceptor.UserInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 获取用户权限信息
 *
 * @author keepl
 */
@Component
@FeignClient(name = "user-service",
        fallback = IAuthorizationProvider.AuthorizationProviderFallback.class)
public interface IAuthorizationProvider {
    /**
     * 调用签权服务，判断用户是否有权限
     *
     * @param token
     * @param url
     * @param method
     * @return <pre>
     * Result:
     * {
     *   code:"000000"
     *   mesg:"请求成功"
     *   data: true/false
     * }
     * </pre>
     */
    @PostMapping(value = "/user/permission")
    Result auth(@RequestHeader(UserInterceptor.X_CLIENT_TOKEN) String token, @RequestParam("url") String url, @RequestParam("method") String method);

    @GetMapping("/userInfo/verifyLicense")
    Result verifyLicense(@RequestParam Long userId);

    /**
     * 校验token有效性
     *
     * @param token token
     * @return com.vire.code.entity.vo.Result<java.lang.Boolean>
     * @author vire
     * @date 2022/11/23 18:03
     */
    @GetMapping(value = "/login/verify-token")
    Result<Long> verifyToken(@RequestHeader(UserInterceptor.X_CLIENT_TOKEN) String token);

    @Component
    class AuthorizationProviderFallback implements IAuthorizationProvider {

        /**
         * 降级统一返回无权限
         *
         * @param token
         * @param url
         * @param method
         * @return <pre>
         * Result:
         * {
         *   code:"-1"
         *   mesg:"系统异常"
         * }
         * </pre>
         */
        @Override
        public Result auth(String token, String url, String method) {
            return Result.fail();
        }

        @Override
        public Result<Long> verifyToken(String token) {
            return Result.fail();
        }

        @Override
        public Result verifyLicense(Long userId) {
            return Result.fail();
        }
    }
}
