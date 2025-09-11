package com.vire.code.evaluate.entity.dto;

import com.vire.code.evaluate.entity.model.IndicatorInfo;
import lombok.Data;

import java.util.Map;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:55
 */
@Data
public class IndicatorInfoDto {

    private Integer id;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    private Integer indicatorType;

    /**
     * 指标自定义算子
     */
    private OperatorInfoDto indicatorOperatorDto;


    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    private Map<String, Object> dataProperties;

    /**
     * 数据绑定信息
     */
    private IndicatorInfo.DataBinding dataBinding;

}
