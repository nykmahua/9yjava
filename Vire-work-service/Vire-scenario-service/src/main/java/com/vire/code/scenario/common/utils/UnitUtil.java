package com.vire.code.scenario.common.utils;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.DoubleByReference;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/18 15:11
 */
@Slf4j
public class UnitUtil {

    static {
        Native.register("util_ExportC");
    }


    /**
     * 释放指定指针的资源
     *
     * @param tgtStr 待释放的资源指针
     * @brief 由于需要保证JAVA访问指针时资源可用，需要延长string的生命周期。此函数为JAVA提供显式释放资源方法，避免泄漏
     * @warning 资源释放后，对地址的访问是\em 未定义行为。
     */
    private static native void FreeStr(Pointer tgtStr);

    /**
     * 删除平台类型组件的接口
     *
     * @param unitType 待转换的单位类型名，如 "LENGTH"、"TIME"等，参考UtUnits::UnitType.
     * @param srcUnit  原始单位
     * @param tgtUnit  目标单位
     * @param value    待转换的值，转换后会进行更新
     * @brief 移除指定平台类型下的目标组件。
     * @retval bool 是否正常转换。当返回false时转换不成功，结果不可用
     */
    private static native boolean UnitConvert(String unitType, String srcUnit, String tgtUnit, DoubleByReference value);


    /**
     * 获取单位类型列表
     *
     * @brief 获取单位类型列表。
     * @warning 返回的资源应及时调用\ref FreeStr释放
     * @retval char* 可选单位类型列表，以空格' '分隔
     */
    private static native Pointer GetUnitTypeOpts();

    /**
     * 获取指定单位类型可选单位
     *
     * @param unitType 待转换的单位类型名，如 "LENGTH"、"TIME"等，参考UtUnits::UnitType.
     * @brief 获取可选单位。
     * @warning 返回的资源应及时调用\ref FreeStr释放
     * @retval char* 可选单位列表，以空格' '分隔
     */
    private static native Pointer GetUnitOptsOfType(String unitType);

    /*-----------------------------封装方法----------------------------------*/

    /**
     * 转换为度
     */
    public static Double convertToAngle(String angle) {
        return unitConvertValue(angle, "deg", "ANGLE");
    }

    /**
     * 转换为米
     */
    public static double convertToMeters(String length) {
        return unitConvertValue(length, "m", "LENGTH");
    }

    /**
     * 单位转换
     */
    public static String unitConvert(String srcValue, String tgtUnit, String unitType) {
        double newValue = unitConvertValue(srcValue, tgtUnit, unitType);
        return newValue + " " + tgtUnit;
    }

    /**
     * 单位转换(返回值)
     */
    public static double unitConvertValue(String srcValue, String tgtUnit, String unitType) {
        String[] split = srcValue.split(" ");
        if (split.length != 2) {
            log.error("单位转换值非法:{}", srcValue);
            throw new ServiceException("单位转换值非法");
        }
        double value = Double.parseDouble(split[0]);
        DoubleByReference valueReference = new DoubleByReference(value);
        boolean convert = UnitConvert(unitType, split[1], tgtUnit, valueReference);
        if (!convert) {
            log.error("单位转换失败:srcValue:{},tgtUnit:{},unitType:{}", srcValue, tgtUnit, unitType);
            throw new ServiceException("单位转换失败");
        }
        return NativeUtil.getAndFree(valueReference);
    }

    /**
     * 获取所有单位类型
     */
    public static List<String> getUnitOptsOfType(String unitType) {
        Pointer units = GetUnitOptsOfType(unitType);
        String unitsStr = NativeUtil.getStringAndFree(units);
        return Arrays.stream(unitsStr.split(" ")).collect(Collectors.toList());
    }

    /**
     * 获取类型下的所有单位
     */
    public static List<String> getUnitTypeOpts() {
        Pointer types = GetUnitTypeOpts();
        String typeStr = NativeUtil.getStringAndFree(types);
        return Arrays.stream(typeStr.split(" ")).collect(Collectors.toList());
    }

}
