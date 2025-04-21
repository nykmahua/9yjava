package com.vire.code.scenario.scenario.designgenerate;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.ExperimentFactorMethod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 15:09
 */
public class DesignGenerator {
    public static List<Double> generateData(String dataType, String method, Map<String, Object> para) {
        switch (method) {
            case ExperimentFactorMethod.EQUAL_INTERVAL_DESIGN:
                return equalIntervalDesign(dataType, para);
            case ExperimentFactorMethod.UNIFORM_INTERVAL_DESIGN:
                return uniformIntervalDesign(dataType, para);
            case ExperimentFactorMethod.FREE:
                return freeDesign(dataType, para);
            default:
                throw new ServiceException("未知的设计方法");
        }
    }

    private static void checkResultType(String dataType, List<Double> list) {
        if (list == null || list.isEmpty()) {
            throw new ServiceException("生成结果为空");
        }
        if (dataType.equals("int")) {
            for (Double v : list) {
                if ((double) v.longValue() != v) {
                    throw new ServiceException("结果错误");
                }
            }
        }
    }

    private static void convertResultType(String dataType, List<Double> list) {
        if (list == null || list.isEmpty()) {
            throw new ServiceException("生成结果为空");
        }
        if (dataType.equals("int")) {
            list.replaceAll(v -> (double) v.longValue());
        }
    }

    /**
     * 自由设计
     */
    private static List<Double> freeDesign(String dataType, Map<String, Object> para) {
        String data = JacksonUtil.toJsonStr(para.getOrDefault("data", new double[0]));
        List<Double> value = JacksonUtil.readListValue(data, Double.class);
        checkResultType(dataType, value);
        return value;
    }


    /**
     * 等间隔相对设计
     */
    private static List<Double> equalIntervalDesign(String dataType, Map<String, Object> para) {
        int count = Integer.parseInt(para.getOrDefault("count", 0).toString());
        double base = Double.parseDouble(para.getOrDefault("base", 0).toString());
        double interval = Double.parseDouble(para.getOrDefault("interval", 0).toString());
        if (count <= 0) {
            throw new ServiceException("水平数必须大于0");
        }
        ArrayList<Double> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(base + i * interval);
        }
        convertResultType(dataType, list);
        return list;
    }

    /**
     * 等间隔均匀设计
     */
    private static List<Double> uniformIntervalDesign(String dataType, Map<String, Object> para) {
        double count = Double.parseDouble(para.getOrDefault("count", 0).toString());
        double min = Double.parseDouble(para.getOrDefault("min", 0).toString());
        double max = Double.parseDouble(para.getOrDefault("max", 0).toString());
        if (count <= 0) {
            throw new ServiceException("水平数必须大于0");
        }
        if (min >= max) {
            throw new ServiceException("最小值必须小于最大值");
        }
        HashMap<String, Object> map = new HashMap<>(para);
        map.put("interval", (max - min) / count);
        map.put("base", min);
        return equalIntervalDesign(dataType, map);
    }

}
