package com.vire.code.gateway.filter;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.constants.AuthConstants;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.LicenseErrorType;
import com.vire.code.base.i18n.I18nMessageService;
import com.vire.code.constants.SystemConstant;
import com.vire.code.entity.vo.Result;
import com.vire.code.gateway.service.IAuthService;
import com.vire.code.gateway.service.IPermissionService;
import com.vire.code.interceptor.UserInterceptor;
import com.vire.code.utils.JsonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.vire.code.base.constants.AuthConstants.needChangeStatusCodeToUnAuthorized;

/**
 * 请求url权限校验
 *
 * @author keepl
 */
@Configuration
@RefreshScope
public class AccessGatewayFilter implements GlobalFilter {
    private final Logger LOG = LoggerFactory.getLogger(AccessGatewayFilter.class);

    @Value("${gate.ignore.users.permission:false}")
    private Boolean isPermission;

    @Value("${gate.ignore.users.loginVerify:true}")
    private Boolean loginVerify;

    /**
     * 由user-service模块提供签权的feign客户端
     */
    @Autowired
    private IAuthService authService;

    @Autowired
    private IPermissionService permissionService;

    @Autowired
    private I18nMessageService i18nMessageService;

    /**
     * 1.首先网关检查token是否有效，无效直接返回401，不调用签权服务
     * 2.调用签权服务器看是否对该请求有权限，有权限进入下一个filter，没有权限返回401
     *
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String method = request.getMethodValue();
        String url = request.getPath().value();
        LOG.debug("url:{},method:{},headers:{}", url, method, request.getHeaders());

        // 不需要网关签权的url(登录...)
        if (authService.ignoreAuthentication(url)) {
            return chain.filter(exchange);
        }

        ServerHttpRequest.Builder builder = request.mutate();
        // 增加请求的类型, 标识请求来自外部
        builder.header(CommonConstants.REQUEST_TYPE_HEADER, CommonConstants.REQUEST_TYPE_OUTER);

        // 不鉴权,只校验token有效性
        String token = this.getAuthToken(request);
        LOG.debug("TOKEN有效性校验，当前请求地址：url:{},method:{},headers:{}", url, method, request.getHeaders());
        if (Objects.isNull(token) && loginVerify) {
            return unauthorized(exchange, AuthConstants.NO_TOKEN, "token不存在");
        }
        Long userId;
        if (Objects.nonNull(token)) {
            //转发的请求都加上服务间认证token
            builder.header(UserInterceptor.X_CLIENT_TOKEN, token);

            // token解析出用户
            Result<Long> result = authService.verifyToken(token);
            if (Objects.isNull(result)) {
                return unauthorized(exchange, AuthConstants.INVALID_TOKEN, "token失效");
            }
            if (result.isFail()) {
                return unauthorized(exchange, result.getCode(), result.getMsg());
            }
            userId = result.getData();
        } else {
            userId = 0L;
        }
        builder.header(UserInterceptor.X_CLIENT_TOKEN_USER, userId.toString());
        LOG.debug("TOKEN有效性校验通过，当前请求地址：url:{},method:{},headers:{}, userId:{}", url, method, request.getHeaders(), userId);

        // 特殊的接口不用校验
        String getResourcesUrl = "/userInfo/getResources";
        String genSerialNumberUrl = "/license/genSerialNumber";
        String activeUrl = "/license/active";
        String userLog = "/userLog/log";
        List<String> noVerifyLicenseUrls = Arrays.asList(getResourcesUrl, genSerialNumberUrl, activeUrl, userLog);
        boolean find = noVerifyLicenseUrls.stream().anyMatch(ignoreUrl -> url.startsWith(StringUtils.trim(ignoreUrl)));
        if (userId != 0 && !find) {
            // 进行授权的校验
            Result<?> licenseResult = authService.verifyLicense(userId);
            if (Objects.isNull(licenseResult)) {
                return unauthorized(exchange, LicenseErrorType.NO_LICENSE.getCode(), LicenseErrorType.NO_LICENSE.getMsg());
            }
            if (licenseResult.isFail()) {
                return unauthorized(exchange, licenseResult.getCode(), licenseResult.getMsg());
            }
        }

        if (isPermission) {
            //调用鉴权服务看用户是否有权限，若有权限进入下一个filter
            boolean permission = permissionService.permission(token, url, method);
            if (permission) {
                return chain.filter(exchange.mutate().request(builder.build()).build());
            } else {
                return unauthorized(exchange, AuthConstants.PERMISSION_DENIED, "无访问权限");
            }
        } else {
            LOG.debug("系统关闭了鉴权，当前请求地址：url:{},method:{},headers:{}", url, method, request.getHeaders());
        }
        return chain.filter(exchange.mutate().request(builder.build()).build());

    }

    /**
     * 网关拒绝，返回401
     *
     * @param
     */
    private Mono<Void> unauthorized(ServerWebExchange serverWebExchange, Integer code, String message) {
        ServerHttpResponse response = serverWebExchange.getResponse();
        response.getHeaders().add("content-type", SystemConstant.CONTENT_TYPE);
        Result result = Result.fail(code, message);
        i18nMessageService.translateResult(result, serverWebExchange.getLocaleContext().getLocale());
        if (needChangeStatusCodeToUnAuthorized(code)) {
            serverWebExchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        }
        DataBuffer buffer = response.bufferFactory().wrap(JsonUtils.toJson(result).getBytes());
        return response.writeWith(Flux.just(buffer));
    }

    /**
     * 获取token
     *
     * @param request
     * @return
     */
    private String getAuthToken(ServerHttpRequest request) {
        String token;
        String authentication = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isNotEmpty(authentication)) {
            token = authentication.replace("Bearer ", "");
        } else {
            token = request.getHeaders().getFirst(UserInterceptor.X_CLIENT_TOKEN);
        }
        if (StringUtils.isBlank(token)) {
            List<String> tmpList = request.getQueryParams().get(UserInterceptor.X_CLIENT_TOKEN);
            if (CollectionUtil.isNotEmpty(tmpList)) {
                token = tmpList.get(0);
            }
        }
        return token;
    }
}
