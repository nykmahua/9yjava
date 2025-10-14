package com.vire.code.evaluate.entity.dto;

import com.vire.code.evaluate.entity.model.IndicatorInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * <p>
 * 算子信息DTO
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:47
 */
@Data
public class OperatorInfoDto {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty("0基础类型、1自定义类型")
    private Integer type;


    private IndicatorInfo.DataBinding dataBinding;

    /**
     * 算子数据，暂定json
     */
    private Map<String, Object> data;

}
