package com.vire.code.scenario.module.utils.script;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class Constant {

    public static final Pattern PATTERN_PARAM = Pattern.compile("\\$(.*?)\\$");

    public static final Pattern PATTERN_COMPONENT = Pattern.compile(
            "(?<component>\\w+)([\\s\\S]*)end_\\k<component>"
    );

    public static final String BLOCK_COMPONENT = "@components";

    public static final String BLOCK_NAME = "@name";

    public static final String BLOCK_TYPE = "@type";

    public static final List<String> ignored = Arrays.asList(BLOCK_COMPONENT, BLOCK_NAME);

}
