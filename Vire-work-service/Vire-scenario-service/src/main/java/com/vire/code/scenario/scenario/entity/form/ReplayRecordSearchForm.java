package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:02
 */
@Data
@ApiModel(value = "回放文件搜索")
public class ReplayRecordSearchForm extends BaseQueryForm {
    /**
     * 如果存在则搜索当前用户在指定sourceId下的数据
     * 不存在则搜索公共的回放文件
     */
    @ApiModelProperty(value = "来源ID")
    private Long sourceId;

    @ApiModelProperty(value = "名称搜索")
    private String keyword;

    @ApiModelProperty(value = "clientId")
    private String clientId;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    private Long userId;

    @ApiModelProperty(value = "排序字段")
    private String orderBy;
    @ApiModelProperty(value = "排序规则")
    private boolean asc;

    @ApiModelProperty(value = "试验方案批次ID")
    private String experimentBatchId;

    @ApiModelProperty(value = "类型;1:普通仿真运行回放文件；3：蒙特卡洛仿真运行回放文件")
    private Integer type;
}
