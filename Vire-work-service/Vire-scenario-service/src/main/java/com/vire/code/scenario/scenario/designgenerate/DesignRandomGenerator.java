package com.vire.code.scenario.scenario.designgenerate;

import cn.hutool.core.io.FileUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.enums.experiment.DataType;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentFactorRandomMethod;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.distribution.UniformRealDistribution;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 随机因子生成器
 * @author limeijin@vire.cn
 * @since 2024/11/6 15:09
 */
public class DesignRandomGenerator {
    public static double[] generateData(DataType dataType, ExperimentFactorRandomMethod method, Map<String, Object> para, int number) {
        if (number < 0) {
            throw new ServiceException("数量不能小于0");
        }
        if (number == 0) {
            return new double[0];
        }
        switch (method) {
            case NORMAL_DIST:
                return normal(dataType, para, number);
            case UNIFORM_DIST:
                return uniform(dataType, para, number);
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
     * 正态分布
     */
    private static double[] normal(DataType dataType, Map<String, Object> para, int number) {
        //标准差
        double stdDev = Double.parseDouble(para.getOrDefault("stdDev", 1).toString());
        //均值
        double mean = Double.parseDouble(para.getOrDefault("mean", 1).toString());

        //最小值
        Double min = null;
        try {
            min = Double.valueOf(para.getOrDefault("min", "").toString());
        } catch (NumberFormatException ignored) {
        }
        Double max = null;
        try {
            max = Double.valueOf(para.getOrDefault("max", "").toString());
        } catch (NumberFormatException ignored) {
        }
        if (min != null && max != null && max <= min) {
            throw new ServiceException("最小值不能大于最大值");
        }

        NormalDistribution normalDistribution = new NormalDistribution(mean, stdDev);

        double[] sample;
        if (min != null || max != null) {
            UniformRealDistribution uniform = new UniformRealDistribution();
            //存在边界，需要进行修正
            double cdfMin = min == null ? 0 : normalDistribution.cumulativeProbability(min);
            double cdfMax = max == null ? 1.0 : normalDistribution.cumulativeProbability(max);
            double range = cdfMax - cdfMin;
            sample = uniform.sample(number);
            for (int i = 0; i < sample.length; i++) {
                double u = cdfMin + range * sample[i];
                sample[i] = normalDistribution.inverseCumulativeProbability(u);
            }
        } else {
            sample = normalDistribution.sample(number);
        }

        convertResultType(dataType, sample);
        return sample;
    }


    /**
     * 均匀分布
     */
    private static double[] uniform(DataType dataType, Map<String, Object> para, int number) {
        double min = Double.parseDouble(para.getOrDefault("min", 0).toString());
        double max = Double.parseDouble(para.getOrDefault("max", 1).toString());
        UniformRealDistribution uniformRealDistribution = new UniformRealDistribution(min, max);
        double[] sample = uniformRealDistribution.sample(number);
        convertResultType(dataType, sample);
        return sample;
    }


    public static void main(String[] args) {
//        UniformRealDistribution uniformRealDistribution = new UniformRealDistribution(0, 100);
//        double[] sample = uniformRealDistribution.sample(10000);
//        String collect = Arrays.stream(sample).mapToObj(String::valueOf).collect(Collectors.joining("\n"));
//        FileUtil.writeString(collect, "C:\\Users\\vire\\Desktop\\test\\uniform.csv", "utf-8");
//
//
//        NormalDistribution normalDistribution = new NormalDistribution(50, 10);
//        double[] sample2 = normalDistribution.sample(10000);
//        String collect2 = Arrays.stream(sample2).mapToObj(String::valueOf).collect(Collectors.joining("\n"));
//        FileUtil.writeString(collect2, "C:\\Users\\vire\\Desktop\\test\\normal.csv", "utf-8");

        HashMap<String, Object> map = new HashMap<>();
        map.put("stdDev", 10.0);
        map.put("mean", 80);
        map.put("min", 0);
        map.put("max", 100);
        double[] sample3 = normal(DataType.DOUBLE, map, 100_0000);
        String collect3 = Arrays.stream(sample3).mapToObj(String::valueOf).collect(Collectors.joining("\n"));
        FileUtil.writeString(collect3, "C:\\Users\\vire\\Desktop\\test\\normal3.csv", "utf-8");
    }

}
