package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 数据转换器实体类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:21:06
 */
@Data
@TableName("EE_CONVERTER")
@ApiModel(value = "Converter", description = "数据转换器实体类")
public class Converter {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("NAME")
    private String name;

    /**
     * 转换脚本
     */
    @ApiModelProperty("转换脚本")
    @TableField("SCRIPT")
    private String script;

}
