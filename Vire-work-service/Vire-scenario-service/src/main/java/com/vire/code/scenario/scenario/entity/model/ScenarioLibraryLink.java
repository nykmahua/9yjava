package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/23 16:51
 */
@TableName("SXD_SCENARIO_LIBRARY_LINK")
@Data
public class ScenarioLibraryLink {
    @TableId(type = IdType.AUTO)
    private Long libraryLinkId;
    private Long scenarioId;
    private Long libraryId;
    private Long libraryVersionId;
    private String libraryPath;
}
