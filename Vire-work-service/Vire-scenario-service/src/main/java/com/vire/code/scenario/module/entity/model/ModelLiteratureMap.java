package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型与文献的映射
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/6 9:09
 */
@TableName(value = "MODEL_LITERATURE_MAP")
@Data
public class ModelLiteratureMap {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "MODEL_ID")
    private Long modelId;

    @TableField(value = "LITERATURE_ID")
    private Long literatureId;

    @TableField(value = "START_COMMIT_ID")
    private Long startCommitId;
    @TableField(value = "END_COMMIT_ID")
    private Long endCommitId;
    @TableField(value = "MODEL_UNIQUE_ID")
    private String modelUniqueId;
    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;
    @TableField("IS_DELETED")
    private Integer isDeleted;
}
