package com.vire.code.scenario.module.utils.script;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;

import static com.vire.code.scenario.module.utils.script.Constant.PATTERN_PARAM;
import static com.vire.code.scenario.module.utils.script.Constant.ignored;

public class ScriptUtil {

    @Data
    @AllArgsConstructor
    public static class ScriptParam {
        private String name;
        private String defaultValue;
        private String defaultUnit;
    }

    public static List<ScriptParam> extractParams(String template) {
        List<ScriptParam> params = new ArrayList<>();
        Matcher matcher = PATTERN_PARAM.matcher(template);
        while (matcher.find()) {
            String matchedPart = matcher.group(1);
            String name = null;
            String defaultValue = null;
            String defaultUnit = null;
            matchedPart = StringUtils.trim(matchedPart);
            if (matchedPart.contains("<")) {
                int leftArrowIdx = matchedPart.indexOf("<");
                int rightArrowIdx = matchedPart.indexOf(">");
                name = matchedPart.substring(0, leftArrowIdx);

                String valuePart = StringUtils.substring(matchedPart, leftArrowIdx + 1, rightArrowIdx);
                valuePart = StringUtils.trim(valuePart);
                if (valuePart.contains(" ")) {
                    String[] valueParts = StringUtils.split(valuePart, ' ');
                    if (valueParts.length > 0) {
                        defaultValue = valueParts[0];
                    }
                    if (valueParts.length > 1) {
                        defaultUnit = valueParts[valueParts.length - 1];
                    }
                } else {
                    defaultValue = valuePart;
                }
            } else {
                name = matchedPart;
            }
            if (ignored.contains(name) || StringUtils.isBlank(name)) {
                continue;
            }
            params.add(new ScriptParam(name, defaultValue, defaultUnit));
        }
        return params;
    }

    public static <T> Map<String, String> toParamMap(List<T> params,
                                                     Function<T, String> getNameFunc,
                                                     Function<T, String> getValueFunc,
                                                     Function<T, String> getDefaultValueFunc,
                                                     Function<T, String> getUnitFunc) {
        Map<String, String> paramMap = new HashMap<>();
        for (T param : params) {
            String name = getNameFunc.apply(param);
            String value = getValueFunc.apply(param);
            String unit = getUnitFunc.apply(param);
            String defaultValue = getDefaultValueFunc.apply(param);
            if (defaultValue == null) {
                defaultValue = "";
            }

            value = value == null ? defaultValue : value;
            unit = unit == null ? "" : unit;
            paramMap.put(name, value + " " + unit);
        }
        return paramMap;
    }

}
