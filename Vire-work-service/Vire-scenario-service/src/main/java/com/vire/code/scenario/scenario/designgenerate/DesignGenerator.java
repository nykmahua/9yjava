package com.vire.code.scenario.scenario.designgenerate;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.enums.experiment.DataType;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentFactorMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 因子水平值生成器
 *
 * @author limeijin@vire.cn
 * @since 2024/11/6 15:09
 */
public class DesignGenerator {
    public static double[] generateData(DataType dataType, ExperimentFactorMethod method, Map<String, Object> para) {
        switch (method) {
            case EQUAL_INTERVAL_DESIGN:
                return equalIntervalDesign(dataType, para);
            case UNIFORM_INTERVAL_DESIGN:
                return uniformIntervalDesign(dataType, para);
            case FREE:
                return freeDesign(dataType, para);
            case NONE:
                return new double[0];
            default:
                throw new ServiceException("不支持的设计方法");
        }
    }

    private static void checkResultType(DataType dataType, double[] list) {
        if (list == null || list.length == 0) {
            throw new ServiceException("生成结果为空");
        }
        if (dataType == DataType.INT) {
            for (double v : list) {
                if ((double) ((long) v) != v) {
                    throw new ServiceException("结果错误");
                }
            }
        }
    }

    private static void convertResultType(DataType dataType, double[] list) {
        if (list == null || list.length == 0) {
            throw new ServiceException("生成结果为空");
        }
        if (dataType == DataType.INT) {
            for (int i = 0; i < list.length; i++) {
                list[i] = Math.round(((long) list[i]));
            }
        }
    }

    /**
     * 自由设计
     */
    private static double[] freeDesign(DataType dataType, Map<String, Object> para) {
        if (!para.containsKey("data")) {
            throw new ServiceException("data不能为空");
        }
        String data = JacksonUtil.toJsonStr(para.getOrDefault("data", new double[0]));
        List<Double> value = JacksonUtil.readListValue(data, Double.class);
        double[] array = value.stream().mapToDouble(v -> v).toArray();
        checkResultType(dataType, array);
        return array;
    }


    /**
     * 等间隔相对设计
     */
    private static double[] equalIntervalDesign(DataType dataType, Map<String, Object> para) {
        int count = Integer.parseInt(para.getOrDefault("count", 0).toString());
        double base = Double.parseDouble(para.getOrDefault("base", 0).toString());
        double interval = Double.parseDouble(para.getOrDefault("interval", 0).toString());
        if (count <= 0) {
            throw new ServiceException("水平数必须大于0");
        }
        double[] list = new double[count];
        for (int i = 0; i < count; i++) {
            list[i] = (base + i * interval);
        }
        convertResultType(dataType, list);
        return list;
    }

    /**
     * 等间隔均匀设计
     */
    private static double[] uniformIntervalDesign(DataType dataType, Map<String, Object> para) {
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
        map.put("interval", (max - min) / (Math.max(count - 1, 1)));
        map.put("base", min);
        return equalIntervalDesign(dataType, map);
    }


}
