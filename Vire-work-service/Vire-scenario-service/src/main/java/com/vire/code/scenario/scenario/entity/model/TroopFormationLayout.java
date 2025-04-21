package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 兵力编组布局表
 *
 * @author limeijin@vire.cn
 * @since 2024/12/3 17:56
 */
@Data
@TableName("SXD_TROOP_FORMATION_LAYOUT")
public class TroopFormationLayout {

    /**
     * 布局id
     */
    @TableId(type = IdType.AUTO)
    private Long layoutId;

    /**
     * 关联关系id
     */
    private Long relationId;

    /**
     * 父级节点id
     */
    private Long parentRelationId;

    /**
     * 布局名称
     */
    private String layoutName;

    /**
     * 是否为原点
     */
    private Integer isOrigin;

    /**
     * 网格位置-水平方向，向右
     */
    private Integer x;

    /**
     * 网格位置-垂直方向，向下
     */
    private Integer y;

    /**
     * 网格位置-高度，上
     */
    private Integer z;

    /**
     * 布局排序
     */
    private Integer orderNum;

}
