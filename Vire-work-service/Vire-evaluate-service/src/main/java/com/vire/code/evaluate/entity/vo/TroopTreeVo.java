package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/29 14:12
 */
@Data
@ApiModel("数据集兵力树")
public class TroopTreeVo {
    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty(value = "平台路径")
    private String modulePath;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "阵营")
    private String side;

    /**
     * 子集合
     */
    @ApiModelProperty("子节点")
    private List<TroopTreeVo> children = new ArrayList<>();

    public void addChild(TroopTreeVo tree) {
        children.add(tree);
    }

}
