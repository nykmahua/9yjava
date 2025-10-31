package com.vire.code.evaluate.utils;

import cn.hutool.core.util.ReUtil;
import com.vire.code.evaluate.consts.OperatorType;
import com.vire.code.evaluate.entity.dto.OperatorInfoDto;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/24 9:52
 */
public class OperatorUtil {

    /**
     * 无效变量名正则
     */
    public static final String invalidNameRegex = "^(?![A-Z-z_$])|\\W";


    public static String getFormula(Map<String, Object> data) {
        return (String) data.getOrDefault("formula", "");
    }

    public static String getScript(Map<String, Object> data) {
        return (String) data.getOrDefault("script", "");
    }

    /**
     * 获取变量和数据项id对应关系
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Map<String, Integer> getNameIdMap(Map<String, Object> data) {
        List<Map> dataVariables = (List<Map>) data.get("dataVariables");
        return dataVariables.stream()
                .collect(Collectors.toMap(m -> (String) m.get("name"),
                        m -> Integer.parseInt(m.get("dataItemId").toString())));
    }


    /**
     * 获取数据项id和变量名对应关系
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Map<Integer, String> getIdNameMap(Map<String, Object> data) {
        List<Map> dataVariables = (List<Map>) data.getOrDefault("dataVariables", new ArrayList<>());
        return dataVariables.stream()
                .collect(Collectors.toMap(m -> Integer.parseInt(m.get("dataItemId").toString()),
                        m -> (String) m.get("name")));
    }

    public static Map<Integer, String> getIdNameMap2(Map<String, Object> data) {
        List<Map> dataVariables = (List<Map>) data.getOrDefault("dataVariables", new ArrayList<>());
        return dataVariables.stream()
                .collect(Collectors.toMap(m -> Integer.parseInt(m.get("dataItemId").toString()),
                        m -> (String) m.get("name")));
    }

    /**
     * 获取所有变量名称
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List<Integer> getItemIds(OperatorInfoDto dto) {
        Integer type = dto.getType();
        IndicatorInfo.DataBinding dataBinding = dto.getDataBinding();
        if (type == OperatorType.SCRIPT || dataBinding != null) {
            if (dataBinding == null) {
                return new ArrayList<>();
            }
            List<IndicatorInfo.DataBinding.Binding> bindings = dataBinding.getBindings();
            if (bindings == null) {
                return new ArrayList<>();
            }
            return bindings.stream().map(IndicatorInfo.DataBinding.Binding::getDataItemId).collect(Collectors.toList());
        } else {
            Map<String, Object> data = dto.getData();
            List<Map> dataVariables = (List<Map>) data.getOrDefault("dataVariables", new ArrayList<>());
            return dataVariables.stream()
                    .map(m -> Integer.parseInt(m.get("dataItemId").toString()))
                    .collect(Collectors.toList());
        }

    }

    /**
     * 获取所有变量名称
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List<String> getVariableNames(Map<String, Object> data) {
        List<Map> dataVariables = (List<Map>) data.getOrDefault("dataVariables", new ArrayList<>());
        return dataVariables.stream()
                .map(m -> (String) m.get("name"))
                .collect(Collectors.toList());
    }

    /**
     * 校验所有变量名称
     */
    public static void validateVariableNames(List<Map<String, Object>> dataVariables) {
        dataVariables.stream()
                .map(m -> (String) m.get("name"))
                .forEach(name -> {
                    boolean invalid = ReUtil.isMatch(invalidNameRegex, name);
                    if (invalid) {
                        throw new EeServiceException("变量名(" + name + ")格式错误");
                    }
                });
    }
}
