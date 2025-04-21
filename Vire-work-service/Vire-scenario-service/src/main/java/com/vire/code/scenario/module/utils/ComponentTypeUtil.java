package com.vire.code.scenario.module.utils;

import com.vire.code.scenario.module.enums.SubmodulesEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 16:29
 */
public class ComponentTypeUtil {

    public static final String PROCESSOR_TYPE = "processorType";
    private static final String TYPE_SUFFIX = "Type";

    private static final List<String> SIGNATURES_SET = Arrays.asList(
            "radarSignature", "acousticSignature", "infraredSignature", "opticalSignature", "opticalReflectivity");

    public static String guessIntegrationComponentType(String enginePath) {
        if (enginePath.startsWith(SubmodulesEnum.MOVER.getMsg())) {
            return String.join("", SubmodulesEnum.MOVER.getCode(), TYPE_SUFFIX);
        } else if (enginePath.startsWith(SubmodulesEnum.SENSOR.getMsg())) {
            return String.join("", SubmodulesEnum.SENSOR.getCode(), TYPE_SUFFIX);
        } else if (enginePath.startsWith(SubmodulesEnum.PROCESSOR.getMsg())) {
            return String.join("", SubmodulesEnum.PROCESSOR.getCode(), TYPE_SUFFIX);
        } else if (enginePath.startsWith(SubmodulesEnum.WEAPON.getMsg())) {
            return String.join("", SubmodulesEnum.WEAPON.getCode(), TYPE_SUFFIX);
        } else if (enginePath.startsWith(SubmodulesEnum.COMM.getMsg())) {
            return String.join("", SubmodulesEnum.COMM.getCode(), TYPE_SUFFIX);
        } else {
            return String.join("", SubmodulesEnum.OTHER.getCode(), TYPE_SUFFIX);
        }
    }

    public static String getComponentTypeName(String componentType) {
        if (StringUtils.isBlank(componentType)) {
            return componentType;
        }

        if (componentType.endsWith("Type")) {
            return componentType.substring(0, componentType.length() - 4);
        }

        // 目标特性的时候
        if (SIGNATURES_SET.contains(componentType)) {
            return "signatures";
        }

        return componentType;
    }

    public static boolean isSignature(String componentType) {
        // 目标特性的时候
        if (SIGNATURES_SET.contains(componentType)) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isOtherComponent(String moduleType) {
        boolean notOtherComponent = SubmodulesEnum.MOVER.getCode().equals(moduleType)
                || SubmodulesEnum.SENSOR.getCode().equals(moduleType)
                || SubmodulesEnum.PROCESSOR.getCode().equals(moduleType)
                || SubmodulesEnum.WEAPON.getCode().equals(moduleType)
                || SubmodulesEnum.COMM.getCode().equals(moduleType);
        return !notOtherComponent;
    }
}
