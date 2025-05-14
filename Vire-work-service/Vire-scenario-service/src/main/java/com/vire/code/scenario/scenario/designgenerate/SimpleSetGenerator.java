package com.vire.code.scenario.scenario.designgenerate;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.dto.ExperimentDesignFactorFullDto;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentFactorRandomMethod;
import com.vire.code.scenario.scenario.enums.experiment.FactorType;
import com.vire.code.scenario.scenario.enums.experiment.ResponseSurfaceDesignType;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 样本生成器
 *
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:56
 */
@Slf4j
public class SimpleSetGenerator {

    /**
     * 全面设计---全排列
     */
    public static List<Map<String, Double>> full(List<ExperimentDesignFactorFullDto> data) {
        if (data == null || data.size() == 0) {
            throw new ServiceException("因子不能为空");
        }
        List<Map<String, Double>> result = new ArrayList<>();
        Map<String, Double> tmp = new LinkedHashMap<>();
        generateFullData(data, 0, tmp, result);
        return result;
    }

    private static void generateFullData(List<ExperimentDesignFactorFullDto> data, int index, Map<String, Double> tmp, List<Map<String, Double>> result) {
        ExperimentDesignFactorFullDto factor = data.get(index);

        if (factor.getValues() == null) {
            throw new ServiceException("因子(" + factor.getName() + ")水平数不能为空");
        }

        for (int i = 0; i < factor.getValues().length; i++) {
            double value = factor.getValues()[i];
            tmp.put(factor.getName(), value);
            if (index + 1 >= data.size()) {
                result.add(new LinkedHashMap<>(tmp));
            } else {
                generateFullData(data, index + 1, tmp, result);
            }
        }
    }


    /**
     * 大样本随机抽取
     */
    public static List<Map<String, Double>> randomGenerate(List<ExperimentDesignFactorFullDto> data, int count) {
        if (data == null || data.size() == 0) {
            throw new ServiceException("因子不能为空");
        }
        if (count <= 0) {
            throw new ServiceException("随机数量不能小于1");
        }
        List<Map<String, Double>> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(new HashMap<>());
        }
        for (ExperimentDesignFactorFullDto factor : data) {
            double[] generateData;
            if (factor.getType() == FactorType.NORMAL) {
                //普通因子，从中随机抽取一个值
                generateData = new double[count];
                double[] values = factor.getValues();
                for (int i = 0; i < count; i++) {
                    int index = RandomUtil.randomInt(0, values.length - 1);
                    generateData[i] = values[index];
                }
            } else if (factor.getType() == FactorType.RANDOM) {
                //随机因子
                Map<String, Object> params = factor.getMethodParams();
                if (params != null) {
                    ExperimentFactorRandomMethod randomMethod = ExperimentFactorRandomMethod.valueOf(factor.getDesignMethod());
                    generateData = DesignRandomGenerator.generateData(factor.getParamType(), randomMethod, params, count);
                } else {
                    throw new ServiceException(factor.getName() + "没有配置参数");
                }
            } else {
                throw new ServiceException("未知因子类型");
            }
            for (int i = 0; i < count; i++) {
                result.get(i).put(factor.getName(), generateData[i]);
            }
        }

        return result;
    }

    /**
     * 响应曲面实验设计
     */
    public static List<Map<String, Double>> responseSurface(List<ExperimentDesignFactorFullDto> data, Map<String, Object> para) {
        if (data == null || data.size() == 0) {
            throw new ServiceException("因子不能为空");
        }
        String designMethod = MapUtil.getStr(para, "designMethod");
        ResponseSurfaceDesignType designType;
        try {
            designType = ResponseSurfaceDesignType.valueOf(designMethod);
        } catch (Exception e) {
            log.error("响应曲面实验设计类型错误:{}", designMethod);
            throw new ServiceException("响应曲面实验设计类型错误");
        }
        switch (designType) {
            case CENTRAL_COMPOSITE:
                return centralComposite(data, para);
            case BOX_BEHNKEN:
                return boxBehnken(data, para);
            default:
                throw new RuntimeException("未实现");
        }
    }


    /**
     * 中心点复合采样
     */
    private static List<Map<String, Double>> centralComposite(List<ExperimentDesignFactorFullDto> data, Map<String, Object> para) {
        Double alpha = MapUtil.getDouble(para, "alpha", 1.0d);//alpha值（轴向距离）
        Integer centerPoints = MapUtil.getInt(para, "centerPoints");//中心点数量

        int factorSize = data.size();

        List<Map<String, Double>> result = new ArrayList<>();

        //1、生成立方点（全因子2^k）
        int cubePoints = (int) Math.pow(2, factorSize);
        for (int i = 0; i < cubePoints; i++) {
            double[] points = new double[factorSize];
            for (int j = 0; j < factorSize; j++) {
                points[j] = ((i >> j) & 1) == 1 ? 1 : -1;//编码值：1或-1
            }
            result.add(convertToMap(points, data));
        }
        //2、生成轴向点（编码值全0）
        for (int i = 0; i < factorSize; i++) {
            double[] posPoint = new double[factorSize];
            double[] negPoint = new double[factorSize];
            posPoint[i] = alpha;
            negPoint[i] = -alpha;
            result.add(convertToMap(posPoint, data));
            result.add(convertToMap(negPoint, data));
        }
        //3、添加中心点
        double[] center = new double[factorSize];
        for (int i = 0; i < centerPoints; i++) {
            result.add(convertToMap(center, data));
        }

        return result;
    }

    public static Map<String, Double> convertToMap(double[] points, List<ExperimentDesignFactorFullDto> data) {
        double[] actual = new double[points.length];
        for (int i = 0; i < points.length; i++) {
            double max = MapUtil.getDouble(data.get(i).getMethodParams(), "max");
            double min = MapUtil.getDouble(data.get(i).getMethodParams(), "min");
            if (points[i] == 0) {
                actual[i] = (min + max) / 2;//中心点
            } else {
                actual[i] = (min + max) / 2 + points[i] * (max - min);//线性映射
            }
        }
        HashMap<String, Double> map = new HashMap<>();
        for (int i = 0; i < data.size(); i++) {
            map.put(data.get(i).getName(), actual[i]);
        }

        return map;
    }

    /**
     * Box采样
     */
    private static List<Map<String, Double>> boxBehnken(List<ExperimentDesignFactorFullDto> data, Map<String, Object> para) {
        Integer centerPoints = MapUtil.getInt(para, "centerPoints");//中心点数量

        List<Map<String, Double>> result = new ArrayList<>();
        int factorSize = data.size();
        //1、生成两两因子的组合点（±1交替）
        for (int i = 0; i < factorSize; i++) {
            for (int j = 0; j < factorSize; j++) {
                double[][] combinations = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
                for (double[] comb : combinations) {
                    double[] points = new double[factorSize];
                    points[i] = comb[0];
                    points[j] = comb[1];
                    result.add(convertToMap(points, data));
                }
            }
        }

        //2、添加中心点
        double[] center = new double[factorSize];
        for (int i = 0; i < centerPoints; i++) {
            result.add(convertToMap(center, data));
        }

        return result;
    }

    /**
     * 拉丁超方设计LHS
     * 1、将每个变量的取值范围分为均匀的m个区间
     * 2、将每个变量的区间顺序进行随机打散
     * 3、按打散后的顺序从每个变量的每个区间中随机抽取一个值
     *
     * @param data  实验的因子数据
     * @param count 生成的样本集包含的样本个数
     */
    public static List<Map<String, Double>> latinHyperCube(List<ExperimentDesignFactorFullDto> data, int count) {
        if (data == null || data.size() == 0) {
            throw new ServiceException("因子不能为空");
        }
        if (count <= 0) {
            throw new ServiceException("样本数量不能小于1");
        }
        List<Map<String, Double>> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(new HashMap<>());
        }
        for (ExperimentDesignFactorFullDto factor : data) {
            double max = MapUtil.getDouble(factor.getMethodParams(), "max");
            double min = MapUtil.getDouble(factor.getMethodParams(), "min");

            double percent = BigDecimal.valueOf(max - min).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP).doubleValue();

            // 给当前因子取值范围生成多个区域
            int[] randomIndices = RandomUtil.randomInts(count);
            for (int k = 0; k < count; k++) {
                int randomIndex = randomIndices[k];
                if (randomIndex == count - 1) {
                    result.get(k).put(factor.getName(), RandomUtil.randomDouble(max - percent, max));
                } else {
                    result.get(k).put(factor.getName(), RandomUtil.randomDouble(min + randomIndex * percent, min + (randomIndex + 1) * percent));
                }
            }
        }
        return result;
    }

    /**
     * 网格设计
     * 1、将每个变量的取值范围分为均匀的m个区间
     * 2、组成多个格子进行踩点
     *
     * @param data  实验的因子数据
     * @param count 每个因子拆分的取值范围
     */
    public static List<Map<String, Double>> grid(List<ExperimentDesignFactorFullDto> data, int count) {
        if (data == null || data.size() == 0) {
            throw new ServiceException("因子不能为空");
        }
        if (count <= 0) {
            throw new ServiceException("样本数量不能小于1");
        }
        List<Map<String, Double>> result = new ArrayList<>();
        generateFullDataRandom(data, 0, new HashMap<>(), result, count);
        return result;
    }

    private static void generateFullDataRandom(List<ExperimentDesignFactorFullDto> data, int index, Map<Integer, Integer> indices, List<Map<String, Double>> result, int count) {
        for (int k = 0; k < count; k++) {
            indices.put(index, k);
            if (index + 1 >= data.size()) {
                Map<String, Double> map = new LinkedHashMap<>();
                indices.forEach((key, mIndex) -> {
                    ExperimentDesignFactorFullDto factor = data.get(key);
                    double max = MapUtil.getDouble(factor.getMethodParams(), "max");
                    double min = MapUtil.getDouble(factor.getMethodParams(), "min");
                    double percent = BigDecimal.valueOf(max - min).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP).doubleValue();
                    if (mIndex == count - 1) {
                        map.put(factor.getName(), RandomUtil.randomDouble(max - percent, max));
                    } else {
                        map.put(factor.getName(), RandomUtil.randomDouble(min + mIndex * percent, min + (mIndex + 1) * percent));
                    }
                });
                result.add(map);
            } else {
                generateFullDataRandom(data, index + 1, indices, result, count);
            }
        }
    }

    public static void main(String[] args) {
//        ExperimentDesignFactorFullDto dto = new ExperimentDesignFactorFullDto();
//        dto.setValues(new double[]{1, 2, 3});
//        dto.setName("aaa");
//        ExperimentDesignFactorFullDto dto2 = new ExperimentDesignFactorFullDto();
//        dto2.setValues(new double[]{4, 5});
//        dto2.setName("bbb");
//        ExperimentDesignFactorFullDto dto3 = new ExperimentDesignFactorFullDto();
//        dto3.setValues(new double[]{6, 7});
//        dto3.setName("ccc");
//        ArrayList<ExperimentDesignFactorFullDto> list = new ArrayList<>();
//        list.add(dto);
//        list.add(dto2);
//        list.add(dto3);
//        List<Map<String, Double>> full = full(list);
//        System.out.println(full);
//        HashMap<String, Object> para = new HashMap<>();
//        para.put("designMethod", "CENTRAL_COMPOSITE");
//        para.put("alpha", 1.0);
//        para.put("centerPoints", 4);
//
//        ExperimentDesignFactorFullDto dto = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map = new HashMap<>();
//        map.put("min", 1.0);
//        map.put("max", 3);
//        dto.setMethodParams(map);
//        dto.setName("aaa");
//        ExperimentDesignFactorFullDto dto2 = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map2 = new HashMap<>();
//        map2.put("min", 1.2);
//        map2.put("max", 3.2);
//        dto2.setMethodParams(map2);
//        dto2.setName("bbb");
//        ExperimentDesignFactorFullDto dto3 = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map3 = new HashMap<>();
//        map3.put("min", 1.3);
//        map3.put("max", 3.3);
//        dto3.setMethodParams(map3);
//        dto3.setName("ccc");
//        ArrayList<ExperimentDesignFactorFullDto> list = new ArrayList<>();
//        list.add(dto);
//        list.add(dto2);
//        list.add(dto3);
//        List<Map<String, Double>> maps = centralComposite(list, para);
//        System.out.println(maps);

//        HashMap<String, Object> para = new HashMap<>();
//        para.put("designMethod", ResponseSurfaceDesignType.BOX_BEHNKEN.name());
//        para.put("centerPoints", 4);
//
//        ExperimentDesignFactorFullDto dto = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map = new HashMap<>();
//        map.put("min", 1.0);
//        map.put("max", 3);
//        dto.setMethodParams(map);
//        dto.setName("aaa");
//        ExperimentDesignFactorFullDto dto2 = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map2 = new HashMap<>();
//        map2.put("min", 1.2);
//        map2.put("max", 3.2);
//        dto2.setMethodParams(map2);
//        dto2.setName("bbb");
//        ExperimentDesignFactorFullDto dto3 = new ExperimentDesignFactorFullDto();
//        HashMap<String, Object> map3 = new HashMap<>();
//        map3.put("min", 1.3);
//        map3.put("max", 3.3);
//        dto3.setMethodParams(map3);
//        dto3.setName("ccc");
//        ArrayList<ExperimentDesignFactorFullDto> list = new ArrayList<>();
//        list.add(dto);
//        list.add(dto2);
//        list.add(dto3);
//        List<Map<String, Double>> maps = centralComposite(list, para);
//        System.out.println(maps);
    }
}
