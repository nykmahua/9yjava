package com.vire.code.base.i18n;

import com.vire.code.entity.vo.Result;
import org.springframework.context.MessageSource;

import java.util.Locale;
import java.util.Objects;

/**
 * 统一处理接口返回消息的国际化。
 */
public class I18nMessageService {

    private static final String ERROR_CODE_PREFIX = "error.";
    private static final Locale RUSSIAN = new Locale("ru", "RU");

    private final MessageSource messageSource;

    public I18nMessageService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * 优先按照原始消息精确翻译，避免多个业务场景共用同一个 code 时出现误翻译；
     * 原始消息未配置时，再尝试使用 error.{code} 查找。
     */
    public String translate(Integer code, String message, Locale locale) {
        Locale targetLocale = normalizeLocale(locale);

        if (message != null && !message.trim().isEmpty()) {
            String translatedMessage = messageSource.getMessage(message, null, null, targetLocale);
            if (translatedMessage != null) {
                return translatedMessage;
            }
        }

        if (code != null) {
            String translatedMessage = messageSource.getMessage(
                    ERROR_CODE_PREFIX + code, null, null, targetLocale);
            if (translatedMessage != null) {
                return translatedMessage;
            }
        }

        return message;
    }

    public void translateResult(Result<?> result, Locale locale) {
        if (result == null) {
            return;
        }

        String translatedMessage = translate(result.getCode(), result.getMsg(), locale);
        if (!Objects.equals(result.getMsg(), translatedMessage)) {
            result.setMsg(translatedMessage);
        }
    }

    private Locale normalizeLocale(Locale locale) {
        if (locale != null && Locale.ENGLISH.getLanguage().equalsIgnoreCase(locale.getLanguage())) {
            return Locale.US;
        }
        if (locale != null && RUSSIAN.getLanguage().equalsIgnoreCase(locale.getLanguage())) {
            return RUSSIAN;
        }
        return Locale.SIMPLIFIED_CHINESE;
    }
}
