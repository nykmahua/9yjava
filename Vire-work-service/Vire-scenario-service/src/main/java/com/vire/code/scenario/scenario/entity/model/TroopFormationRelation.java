package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.scenario.enums.TroopFormationAssociateEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import lombok.Data;


/**
 * 兵力编组关联表，多对多关联
 *
 * @author limeijin@vire.cn
 * @since 2024/12/3 17:56
 */
@Data
@TableName("SXD_TROOP_FORMATION_RELATION")
public class TroopFormationRelation {
    /**
     * 节点id
     */
    @TableId(type = IdType.AUTO)
    private Long relationId;
    /**
     * 父节点id
     */
    private Long parentRelationId;
    /**
     * 关联的节点id
     */
    private Long linkRelationId;

    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 编组排序
     */
    private Integer orderNum;
    /**
     * 关联方式
     */
    private TroopFormationAssociateEnum relationType;


    /**
     * 模型库ID
     */
    private Long libraryId;

    /**
     * 编组类型
     */
    private TroopFormationTypeEnum type;

    /**
     * 名称
     */
    private String name;

    /**
     * 平台类型名称
     */
    private String platTypeName;

    /**
     * 布局方式
     */
    private TroopFormationLayoutEnum layoutMethod;

    /**
     * 网格间距
     */
    private String gridSize;

    /**
     * 横向网格大小限制
     */
    private Integer gridXLimit;

    /**
     * 垂直网格大小限制
     */
    private Integer gridYLimit;

    private String engineClassificationType;

    @TableField("\"ROWS\"")
    private Integer rows;
    private Integer cols;

    private String jsonInfo;
}
