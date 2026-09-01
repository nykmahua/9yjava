package com.vire.code.base.i18n;

import com.vire.code.entity.vo.Result;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 在 MVC 接口写出响应前统一翻译 Result 中的 msg。
 */
@RestControllerAdvice
public class I18nResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private final I18nMessageService i18nMessageService;

    public I18nResponseBodyAdvice(I18nMessageService i18nMessageService) {
        this.i18nMessageService = i18nMessageService;
    }

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  org.springframework.http.server.ServerHttpRequest request,
                                  org.springframework.http.server.ServerHttpResponse response) {
        if (body instanceof Result) {
            i18nMessageService.translateResult((Result<?>) body, LocaleContextHolder.getLocale());
        }
        return body;
    }
}
