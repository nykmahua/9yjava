package com.vire.code.evaluate.entity.dto;

import com.vire.code.evaluate.entity.vo.WeightAllocationVo;
import lombok.Data;

/**
 * <p>
 * 体系节点全数据DTO对象
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:38
 */
@Data
public class IndicatorSystemNodeFullDto {

    private Integer id;
    /**
     * 名称
     */
    private String name;

    /**
     * 父节点ID
     */
    private Integer parentId;

    /**
     * 指标体系ID
     */
    private Integer indicatorSystemId;

    /**
     * 指标信息
     */
    private IndicatorInfoDto indicatorInfoDto;

    /**
     * 基础算子
     */
    private OperatorInfoDto operatorInfoDto;

    /**
     * 权重配置ID
     */
    private WeightAllocationVo weightAllocationVo;

    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    private SystemNodePropertiesDto propertiesDto;

}
