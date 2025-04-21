package com.vire.code.scenario.scenario.designgenerate;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.dto.ExperimentDesignFactorFullDto;

import java.util.*;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:56
 */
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

    public static void main(String[] args) {
        ExperimentDesignFactorFullDto dto = new ExperimentDesignFactorFullDto();
        dto.setValues(new double[]{1, 2, 3});
        dto.setName("aaa");
        ExperimentDesignFactorFullDto dto2 = new ExperimentDesignFactorFullDto();
        dto2.setValues(new double[]{4, 5});
        dto2.setName("bbb");
        ExperimentDesignFactorFullDto dto3 = new ExperimentDesignFactorFullDto();
        dto3.setValues(new double[]{6, 7});
        dto3.setName("ccc");
        ArrayList<ExperimentDesignFactorFullDto> list = new ArrayList<>();
        list.add(dto);
        list.add(dto2);
        list.add(dto3);
        List<Map<String, Double>> full = full(list);
        System.out.println(full);
    }
}
