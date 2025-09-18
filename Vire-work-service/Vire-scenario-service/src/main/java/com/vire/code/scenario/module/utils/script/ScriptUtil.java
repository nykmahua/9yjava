package com.vire.code.scenario.module.utils.script;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;

import static com.vire.code.scenario.module.utils.script.Constant.*;

public class ScriptUtil {

    public static List<String> extractParams(String template) {
        List<String> params = new ArrayList<>();
        Matcher matcher = PATTERN_PARAM.matcher(template);
        while (matcher.find()) {
            String param = matcher.group(1);
            if (ignored.contains(param)) {
                continue;
            }
            params.add(param);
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

            value = value == null ? defaultValue : value;
            unit = unit == null ? "" : unit;
            paramMap.put(name, value + " " + unit);
        }
        return paramMap;
    }

}
