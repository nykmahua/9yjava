package com.vire.code.scenario.module.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScriptUtil {

    private static final Pattern paramPlaceHolderRegex = Pattern.compile("\\$.*?\\$");

    private static final List<String> ignored = Arrays.asList("block_component");

    public static List<String> extractParams(String template) {
        List<String> params = new ArrayList<>();
        Matcher matcher = paramPlaceHolderRegex.matcher(template);
        while (matcher.find()) {
            String param = matcher.group();
            if (ignored.contains(param)) {
                continue;
            }
            param = StringUtils.replace(param, "$", "");
            params.add(param);
        }
        return params;
    }

}
