package com.vire.code.scenario.scenario.entity.dto;

import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import lombok.Data;

@Data
public class TroopFormationAddDto {
    private Long libraryId;
    private Long parentRelationId;

    private TroopFormationTypeEnum type;
    private String name;
    private String platTypeName;
    /**
     * 数量
     */

    private Integer quantity;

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
     * 布局方式
     */
    private TroopFormationLayoutEnum layoutMethod;
    /**
     * 网格间距
     */
    private String gridSize;

    private String engineClassificationType;



    private Integer rows;
    private Integer cols;

}
