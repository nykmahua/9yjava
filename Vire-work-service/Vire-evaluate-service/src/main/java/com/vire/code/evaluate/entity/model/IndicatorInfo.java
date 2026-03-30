package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 指标信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Data
@TableName(value = "ee_indicator_info", autoResultMap = true)
public class IndicatorInfo {

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 描述信息
     */
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    @TableField("LEVEL")
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    @TableField("TYPE")
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    @TableField("INDICATOR_TYPE")
    private Integer indicatorType;

    /**
     * 指标自定义算子ID
     */
    @TableField("INDICATOR_OPERATOR_ID")
    private Integer indicatorOperatorId;


    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    @TableField("DATA_PROPERTIES")
    private String dataProperties;

    /**
     * 元数据
     */
    @TableField(value = "DATA_BINDING", typeHandler = JacksonTypeHandler.class)
    private DataBinding dataBinding;

    @Data
    public static class DataBinding {

        private List<Binding> bindings;

        private String graph;

        @Data
        public static class Binding {
            private String name;
            private String argName;
            private int dataItemId;
        }
    }

}
