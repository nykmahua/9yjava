package com.vire.code.base.config;

import com.vire.code.base.constants.AuthConstants;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.interceptor.UserInterceptor;
import com.vire.code.utils.StringUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;

import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/26 9:59
 */
public class FeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        // 通过feign调用的, 增加请求头, 标识内部请求
        requestTemplate.header(CommonConstants.REQUEST_TYPE_HEADER, CommonConstants.REQUEST_TYPE_INNER);
        Long currentUserId = LoginUtil.currentUserId();
        if (Objects.nonNull(currentUserId)) {
            requestTemplate.header(AuthConstants.X_CLIENT_TOKEN_USER, currentUserId.toString());
        }
        // 增加traceId
        String traceId = MDC.get(CommonConstants.TRACE_ID_KEY);
        if (StringUtils.isNotBlank(traceId)) {
            requestTemplate.header(CommonConstants.TRACE_ID_KEY, traceId);
        }
    }
}
