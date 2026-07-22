package com.vire.code.scenario.scenario.weapon.req;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;


@Data
@ApiModel(value = "挂载方案请求参数")
public class LoadoutSchemeReq {
    /**
     * 方案名称
     * 如：空战配置、对地攻击配置等
     */
    @ApiModelProperty(value = "方案名称，新建方案时必填")
    private String schemeName;

    /**
     * 方案描述
     */
    @ApiModelProperty(value = "方案描述，选填")
    private String description;


    /**
     * 最大挂载点数量
     */
    @ApiModelProperty(value = "最大挂载点数量，必填",required = true)
    private String maxLoadNum;

    /**
     * 主武器 填写挂载点
     */
    @ApiModelProperty(value = "主武器 填写武器类型,选填")
    private String mainWeapon;

    /**
     * 武器类型
     */
    @ApiModelProperty(value = "武器类型，不填")
    private String weaponType;

    @ApiModelProperty(value = "挂载点集合")
    private List<LoadoutDetailReq> loadoutDetails;
}
