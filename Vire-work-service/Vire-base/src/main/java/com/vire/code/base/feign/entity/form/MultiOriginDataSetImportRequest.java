package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 原始数据集批量导入请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "MultiOriginDataSetImportRequest", description = "原始数据集批量导入请求")
public class MultiOriginDataSetImportRequest {

    @ApiModelProperty(value = "文件ID")
    private List<Long> fileIds;

}
