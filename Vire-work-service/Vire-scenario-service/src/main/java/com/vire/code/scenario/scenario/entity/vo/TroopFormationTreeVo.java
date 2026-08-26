package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.enums.TroopFormationAssociateEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/5 11:33
 */
@Data
public class TroopFormationTreeVo {
    @ApiModelProperty("树形关系节点id")
    private Long relationId;
    @ApiModelProperty("树形关系父节点id")
    private Long parentRelationId;

    @ApiModelProperty("关联的节点id")
    private Long linkRelationId;

    @ApiModelProperty("编组排序")
    private Integer orderNum;

    @ApiModelProperty("关联方式")
    private TroopFormationAssociateEnum relationType;

    @ApiModelProperty("模型库ID")
    private Long libraryId;

    @ApiModelProperty("编组类型")
    private TroopFormationTypeEnum type;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("平台类型名称")
    private String platTypeName;

    @ApiModelProperty("数量")
    private Integer quantity;

    @ApiModelProperty("布局方式")
    private TroopFormationLayoutEnum layoutMethod;

    @ApiModelProperty("网格间距")
    private String gridSize;

    @ApiModelProperty("横向网格大小限制")
    private Integer gridXLimit;

    @ApiModelProperty("垂直网格大小限制")
    private Integer gridYLimit;

    private String engineClassificationType;


    private Integer rows;
    private Integer cols;

    private String jsonInfo;

}
