package com.vire.code.scenario.common.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.UUID;

public class IdUtil {

    public static String uuid() {
        UUID uuid = UUID.randomUUID();
        return StringUtils.replace(uuid.toString(), "-", "");
    }

}
