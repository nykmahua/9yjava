package com.vire.code.scenario.scenario.entity.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:12
 */
@Data
public class ReplayRecordDto {

    private Long sourceId;

    private String name;

    /**
     * 回放文件类型,
     * 1 仿真运行后的回放文件
     * 2 其他回放文件
     */
    private Integer type;

    /**
     * 回放文件路径
     */
    private List<ReplayFileInfoDto> fileList;

    /**
     * 描述信息
     */
    private String described;

    /**
     * 创建人
     */
    private Long createdBy;

    private Integer isCommon;

    private Long userId;

    private String uniqueId;

    private Long groupId;

    private String experimentBatchId;
}
