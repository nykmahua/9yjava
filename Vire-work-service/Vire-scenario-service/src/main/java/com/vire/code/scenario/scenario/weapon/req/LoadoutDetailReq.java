package com.vire.code.scenario.scenario.weapon.req;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
@Data
@ApiModel(value = "挂载点请求参数")
public class LoadoutDetailReq {

    /**
     * 挂载点编号
     * 如：1,2,3... 表示第几个挂载点
     */
    @ApiModelProperty(value = "挂载点编号，必填")
    private Integer stationNo;

    /**
     * 武器类型
     */
    @ApiModelProperty(value = "武器类型，必填")
    private String weaponType;


    /**
     * 武器名称
     */
    @ApiModelProperty(value = "武器名称，必填")
    private String weaponName;

    /**
     * 弹药描述
     */
    @ApiModelProperty(value = "武器描述，选填")
    private String description;



}
