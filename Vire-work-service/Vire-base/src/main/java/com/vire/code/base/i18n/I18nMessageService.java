package com.vire.code.base.i18n;

import com.vire.code.entity.vo.Result;
import org.springframework.context.MessageSource;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * 统一处理接口返回消息的国际化。
 */
public class I18nMessageService {

    private static final String ERROR_CODE_PREFIX = "error.";
    private static final Locale RUSSIAN = new Locale("ru", "RU");
    private static final Map<String, String> DYNAMIC_MESSAGE_KEYS;

    static {
        Map<String, String> messageKeys = new LinkedHashMap<>();
        messageKeys.put("训练评估导出失败: ", "dynamic.trainingEvaluationExportFailed");
        messageKeys.put("训练评估导入失败: ", "dynamic.trainingEvaluationImportFailed");
        messageKeys.put("不支持的训练评估导入包版本: ", "dynamic.unsupportedEvaluationArchiveVersion");
        messageKeys.put("导入包缺少回放文件ID: ", "dynamic.archiveMissingReplayFileId");
        messageKeys.put("导入包文件大小校验失败: ", "dynamic.archiveFileSizeCheckFailed");
        messageKeys.put("导入包文件校验失败: ", "dynamic.archiveFileCheckFailed");
        messageKeys.put("导入包缺少文件: ", "dynamic.archiveMissingFile");
        messageKeys.put("导入的评估模板缺少元数据: ", "dynamic.templateMissingMetadata");
        messageKeys.put("恢复训练评估回放记录失败: ", "dynamic.restoreReplayFailed");
        messageKeys.put("静态分析失败：", "dynamic.staticAnalysisFailed");
        messageKeys.put("转换txt失败：", "dynamic.txtConversionFailed");
        messageKeys.put("格式错误：", "dynamic.invalidFormat");
        messageKeys.put("找不到节点：", "dynamic.nodeNotFound");
        messageKeys.put("文件上传异常", "dynamic.fileUploadFailed");
        messageKeys.put("删除minio文件失败: ", "dynamic.minioDeleteFailed");
        DYNAMIC_MESSAGE_KEYS = Collections.unmodifiableMap(messageKeys);
    }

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

            translatedMessage = translateDynamicMessage(message, targetLocale);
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

    private String translateDynamicMessage(String message, Locale locale) {
        for (Map.Entry<String, String> entry : DYNAMIC_MESSAGE_KEYS.entrySet()) {
            String sourcePrefix = entry.getKey();
            if (!message.startsWith(sourcePrefix)) {
                continue;
            }

            String translatedPrefix = messageSource.getMessage(entry.getValue(), null, null, locale);
            if (translatedPrefix == null) {
                return null;
            }

            String dynamicValue = message.substring(sourcePrefix.length());
            String translatedDynamicValue = messageSource.getMessage(dynamicValue, null, dynamicValue, locale);
            String separator = dynamicValue.isEmpty() || translatedPrefix.endsWith(" ") ? "" : " ";
            return translatedPrefix + separator + translatedDynamicValue;
        }
        return null;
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
