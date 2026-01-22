package com.vire.code.base.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScriptUtils {

    private static final Pattern CONFIG_PATTERN = Pattern.compile("\\$([^<$]+)(?:<([^>]*)>)?\\$");

    private static final Pattern FIELD_PATTERN = Pattern.compile("\\$(.*?)([<$])");

    /**
     * 替换脚本参数
     * @param script 脚本
     * @param params 参数
     * @return
     */
    public static String replaceParams(String script, Map<String, String> params) {
        StringBuilder result = new StringBuilder();
        String[] lines = script.split("\\n");
        for (String line : lines) {
            Matcher matcher = CONFIG_PATTERN.matcher(line);
            boolean isLineKept = true; // 是否保留当前行
            String processedLine = line;
            while (matcher.find()) {
                String propName = matcher.group(1);

                String newValue = params.getOrDefault(propName,null);

                if (newValue == null || newValue.isEmpty() || "<>".equals(newValue)) {
                    isLineKept = false;
                    break;
                } else {
                    processedLine = matcher.replaceFirst(newValue);
                    matcher = CONFIG_PATTERN.matcher(processedLine);
                }
            }
            if (isLineKept) {
                result.append(processedLine).append(System.lineSeparator());
            }
        }
        if (result.length() > 0) {
            result.deleteCharAt(result.length() - 1);
        }
        return result.toString();
    }

    /**
     * 获取参数脚本行数据
     * @param script 脚本
     * @param targetFields 参数
     * @return 参数脚本
     */
    public static String getScript(String script, Set<String> targetFields) {
        if (StrUtils.isBlank(script)) {
            return script;
        }
        Map<String,String> fieldToLine = new HashMap<>();
        String[] lines = script.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            Matcher matcher = FIELD_PATTERN.matcher(line);
            // 遍历当前行的所有字段
            while (matcher.find()) {
                String field = matcher.group(1);
                if (targetFields.contains(field) && !fieldToLine.containsKey(field)) {
                    line = StrUtils.trimEnd(line);
                    fieldToLine.put(field,line);
                    sb.append(line).append(System.lineSeparator());
                }
            }
        }
        return sb.toString();
    }
}
