package com.vire.code.base.project;


import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

public enum Project {
    ANY,
    PRODUCT,
    K3S,
    LC;

    public static Optional<Project> find(String name) {
        return Arrays.stream(values()).filter(n -> StringUtils.equalsIgnoreCase(n.name(), name)).findFirst();
    }

}
